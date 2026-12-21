// Da World Inc. - the Void Scythe's skills (server only: kubejs/server_scripts/dw_voidscythe.js)
//
// The item (dwquests:void_scythe, 75 attack damage, 4.0 attack speed, 16,000 durability, repaired with netherite ingots) is registered by
// startup_scripts/dw_villagers.js version 5; this script gives it its power:
//   - Reap (passive): a melee hit also cleaves every other mob in a 160 degree arc within 4.5 blocks for 60% of the hit
//   - Void Harvest (right-click, 20 s cooldown): 14 void spikes erupt in a ring (radius 5.5) and rise, dragging mobs
//     within 9 blocks inward; then a giant scythe built of blocks sweeps a full circle around the player, hitting every
//     mob it passes (radius 6.5) once for 300% of the player's attack damage; the spikes crumble to dust
//   - Rift Step (sneak + right-click, 10 s cooldown): a dash of about 8 blocks that leaves a trail of void blocks;
//     the trail collapses after half a second, hitting mobs near it once for 200% of the player's attack damage
//   - a kill with the scythe pulls the mob's soul into a floating void block that implodes
//   - while held, void motes spiral into the black hole at the base of the blade and purple pixels stream off the blade
// Skills never hurt players, pets, villagers, armor stands or the Hollow Rift's own entities, and never break blocks.
// The moving blocks are block_display entities: the server sets keyframes and every player's game smooths them,
// so nobody needs anything extra to see them. Damage scales with the player's attack damage, buffs included.
// Written in plain ES5 (var / function): KubeJS's Rhino trips over const/let in some shapes.
// Design and previews: tools/voidscythe_mock.py.

var dwVoidScythe = (function () {
  var ITEM = 'dwquests:void_scythe'
  var HARVEST_CD = 400, RIFT_CD = 200                       // ticks
  var REAP_MULT = 0.6, REAP_RANGE = 4.5, REAP_ARC = 80       // half-angle in degrees
  var HARVEST_MULT = 3.0, RING_R = 5.5, NSPIKES = 14, PULL_R = 9, SWEEP_R = 6.5
  var RIFT_MULT = 2.0, RIFT_SPEED = 2.4, RIFT_HIT_R = 1.9
  var DARK = [0.06, 0, 0.12], BLACK = [0, 0, 0], VIOLET = [0.62, 0.2, 0.95], HOT = [0.95, 0.75, 1.0]
  var FX = 'dw_vsfx'

  var J = {}
  try {
    J.Reg = Java.loadClass('net.minecraft.core.registries.BuiltInRegistries')
    J.Attr = Java.loadClass('net.minecraft.world.entity.ai.attributes.Attributes')
    J.Living = Java.loadClass('net.minecraft.world.entity.LivingEntity')
    J.Player = Java.loadClass('net.minecraft.world.entity.player.Player')
    J.Npc = Java.loadClass('net.minecraft.world.entity.npc.Npc')
    J.Stand = Java.loadClass('net.minecraft.world.entity.decoration.ArmorStand')
    J.Own = Java.loadClass('net.minecraft.world.entity.OwnableEntity')
    J.AABB = Java.loadClass('net.minecraft.world.phys.AABB')
    J.Types = Java.loadClass('net.minecraft.world.damagesource.DamageTypes')
    J.Vec3 = Java.loadClass('net.minecraft.world.phys.Vec3')
  } catch (e) { console.error('[dw_voidscythe] class load failed: ' + e) }
  var XJ = null
  try {
    XJ = { Trans: Java.loadClass('net.minecraft.core.particles.DustColorTransitionOptions'),
      V: Java.loadClass('org.joml.Vector3f'), T: Java.loadClass('net.minecraft.core.particles.ParticleTypes') }
  } catch (e) { console.warn('[dw_voidscythe] particle classes hidden, using commands') }

  var useJava = !!XJ, opts = {}, seen = {}, seq = 0, lastErr = {}
  var busy = {}            // player uuid -> true while a skill or Reap deals damage (so it doesn't set off Reap)
  var readyAt = {}         // player uuid + skill -> game time it's ready again
  var told = {}            // player uuid + skill -> true once "ready" was announced

  function note(k, how) { if (!seen[k]) { seen[k] = 1; console.info('[dw_voidscythe] ' + k + ' via ' + how) } }
  function guard(name, fn) {
    return function (a, b) {
      try { return fn(a, b) } catch (err) {
        var t = Date.now()
        if (!lastErr[name] || t - lastErr[name] > 60000) { lastErr[name] = t; console.error('[dw_voidscythe] ' + name + ': ' + err) }
      }
    }
  }
  function r2(n) { return Math.round(n * 100) / 100 }
  function now(lvl) { return typeof lvl.getTime === 'function' ? lvl.getTime() : lvl.getGameTime() }
  function attackerOf(src) { return src ? (typeof src.getActual === 'function' ? src.getActual() : src.getEntity()) : null }
  function directOf(src) { return src ? (typeof src.getImmediate === 'function' ? src.getImmediate() : src.getDirectEntity()) : null }
  function isScythe(stack) {
    if (!stack || stack.isEmpty()) return false
    return String(J.Reg.ITEM.getKey(stack.getItem())) == ITEM
  }

  // ---- particles and sounds ----
  function dust(lvl, c0, c1, sc, x, y, z) {
    sc = Math.max(0.2, Math.min(4, Math.round(sc * 10) / 10))
    if (useJava) {
      try {
        var key = c0.join() + '|' + c1.join() + '|' + sc
        var o = opts[key]
        if (!o) o = opts[key] = new XJ.Trans(new XJ.V(c0[0], c0[1], c0[2]), new XJ.V(c1[0], c1[1], c1[2]), sc)
        lvl.sendParticles(o, x, y, z, 1, 0, 0, 0, 0); return
      } catch (e) { useJava = false; console.warn('[dw_voidscythe] sendParticles failed, using commands: ' + e) }
    }
    lvl.getServer().runCommandSilent('execute in ' + lvl.dimension + ' run particle minecraft:dust_color_transition{from_color:[' + c0.join(',') +
      '],to_color:[' + c1.join(',') + '],scale:' + sc + '} ' + r2(x) + ' ' + r2(y) + ' ' + r2(z) + ' 0 0 0 0 1 normal')
  }
  function motes(lvl, x, y, z, n, speed) {
    if (useJava) { try { lvl.sendParticles(XJ.T.PORTAL, x, y, z, n, 0, 0, 0, speed); return } catch (e) {} }
    lvl.getServer().runCommandSilent('execute in ' + lvl.dimension + ' run particle minecraft:portal ' + r2(x) + ' ' + r2(y) + ' ' + r2(z) + ' 0 0 0 ' + speed + ' ' + n + ' normal')
  }
  function sound(lvl, id, p, vol, pitch) {
    lvl.getServer().runCommandSilent('execute in ' + lvl.dimension + ' run playsound ' + id + ' player @a ' + r2(p[0]) + ' ' + r2(p[1]) + ' ' + r2(p[2]) + ' ' + vol + ' ' + pitch)
  }

  // ---- vectors and display transformations ----
  function add(a, b, k) { if (k == null) k = 1; return [a[0] + b[0] * k, a[1] + b[1] * k, a[2] + b[2] * k] }
  function sub(a, b) { return [a[0] - b[0], a[1] - b[1], a[2] - b[2]] }
  function mul(a, k) { return [a[0] * k, a[1] * k, a[2] * k] }
  function dot(a, b) { return a[0] * b[0] + a[1] * b[1] + a[2] * b[2] }
  function len(a) { return Math.sqrt(dot(a, a)) }
  function unit(a) { var n = len(a) || 1; return [a[0] / n, a[1] / n, a[2] / n] }
  function qy(a) { return [0, Math.sin(a / 2), 0, Math.cos(a / 2)] }                     // rotation about the vertical
  function qx(a) { return [Math.sin(a / 2), 0, 0, Math.cos(a / 2)] }
  function qmul(a, b) {
    return [a[3] * b[0] + a[0] * b[3] + a[1] * b[2] - a[2] * b[1],
      a[3] * b[1] - a[0] * b[2] + a[1] * b[3] + a[2] * b[0],
      a[3] * b[2] + a[0] * b[1] - a[1] * b[0] + a[2] * b[3],
      a[3] * b[3] - a[0] * b[0] - a[1] * b[1] - a[2] * b[2]]
  }
  function qrot(q, v) {
    var x = q[0], y = q[1], z = q[2], w = q[3]
    var tx = 2 * (y * v[2] - z * v[1]), ty = 2 * (z * v[0] - x * v[2]), tz = 2 * (x * v[1] - y * v[0])
    return [v[0] + w * tx + (y * tz - z * ty), v[1] + w * ty + (z * tx - x * tz), v[2] + w * tz + (x * ty - y * tx)]
  }
  function f3(a) { return '[' + r2(a[0]) + 'f,' + r2(a[1]) + 'f,' + r2(a[2]) + 'f]' }
  function f4(q) { var o = []; for (var i = 0; i < 4; i++) o.push(Math.round(q[i] * 10000) / 10000 + 'f'); return '[' + o.join(',') + ']' }
  // a box of size `scale`, centred on `centre` (relative to the entity) and turned by q
  function tf(centre, q, scale) {
    var tr = sub(centre, qrot(q, mul(scale, 0.5)))
    return '{left_rotation:' + f4(q) + ',right_rotation:[0f,0f,0f,1f],translation:' + f3(tr) + ',scale:' + f3(scale) + '}'
  }
  // KubeJS hides Entity.setDeltaMovement(x, y, z): use its own setMotion, or the Vec3 form
  function setVel(e, x, y, z) {
    if (typeof e.setMotion === 'function') { e.setMotion(x, y, z); note('motion', 'setMotion') }
    else { e.setDeltaMovement(new J.Vec3(x, y, z)); note('motion', 'setDeltaMovement(Vec3)') }
    try { e.hurtMarked = true } catch (err) {}
  }
  function velY(e) { var v = e.getDeltaMovement(); return typeof v.y === 'function' ? v.y() : v.y }
  function horiz(p) {
    var lk = p.getLookAngle(), h = [lk.x(), 0, lk.z()]
    return len(h) < 1e-3 ? [0, 0, 1] : unit(h)
  }

  // a set of block displays animated together
  function Fx(lvl, origin) {
    this.lvl = lvl; this.server = lvl.getServer(); this.dim = String(lvl.dimension)
    this.tag = 'dw_vs_' + (++seq); this.o = origin; this.n = 0
  }
  Fx.prototype.run = function (c) { this.server.runCommandSilent('execute in ' + this.dim + ' run ' + c) }
  Fx.prototype.spawn = function (block, frame, at) {           // returns the piece's index
    var i = this.n++, p = at || this.o
    this.run('summon block_display ' + r2(p[0]) + ' ' + r2(p[1]) + ' ' + r2(p[2]) +
      ' {Tags:["' + FX + '","' + this.tag + '","' + this.tag + '_' + i + '"],block_state:{Name:"' + block + '"},' +
      'brightness:{sky:15,block:15},view_range:3f,transformation:' + frame + '}')
    return i
  }
  Fx.prototype.move = function (i, frame, dur) {
    this.run('data merge entity @e[type=block_display,tag=' + this.tag + '_' + i + ',limit=1] {start_interpolation:0,interpolation_duration:' +
      dur + ',transformation:' + frame + '}')
  }
  Fx.prototype.killAll = function () { this.run('kill @e[type=block_display,tag=' + this.tag + ']') }
  function later(server, t, name, fn) { server.scheduleInTicks(t, guard(name, fn)) }

  // ---- who the scythe may hit ----
  function canHit(p, e) {
    if (!(e instanceof J.Living) || e == p || !e.isAlive() || e.isRemoved()) return false
    if (e instanceof J.Player || e instanceof J.Npc || e instanceof J.Stand) return false
    if (e instanceof J.Own) { try { if (e.getOwnerUUID() != null) return false } catch (x) {} }
    if (e.isInvulnerable()) return false
    var tags = e.getTags()
    if (tags && (tags.contains('dw_hollow') || tags.contains('dw_npc'))) return false
    return true
  }
  function mobsNear(p, c, r) {
    var box = new J.AABB(c[0] - r, c[1] - 3, c[2] - r, c[0] + r, c[1] + 4, c[2] + r)
    var list = p.level.getEntitiesOfClass(J.Living, box), out = []
    for (var i = 0; i < list.size(); i++) { var m = list.get(i); if (canHit(p, m)) out.push(m) }
    return out
  }
  function strike(p, m, amount, big) {
    var lvl = p.level, pid = String(p.uuid)
    var mc = [m.getX(), m.getY() + m.getBbHeight() * 0.55, m.getZ()]
    for (var n = 0; n < (big ? 14 : 6); n++) dust(lvl, HOT, VIOLET, 0.7 + Math.random() * 0.6, mc[0] + (Math.random() - 0.5) * 0.8, mc[1] + (Math.random() - 0.5), mc[2] + (Math.random() - 0.5) * 0.8)
    if (big) { motes(lvl, mc[0], mc[1], mc[2], 8, 1.0); sound(lvl, 'minecraft:entity.evoker_fangs.attack', mc, 0.7, 0.7) }
    busy[pid] = true
    try {
      try { m.invulnerableTime = 0 } catch (x) {}
      var src = p.damageSources().playerAttack(p)
      if (typeof m.attack === 'function') { m.attack(src, amount); note('hit', 'attack') }
      else { m.hurt(src, amount); note('hit', 'hurt') }
    } finally { delete busy[pid] }
  }
  function attackOf(p) { return p.getAttributeValue(J.Attr.ATTACK_DAMAGE) }

  // ---- cooldowns, shown in the action bar ----
  function say(p, txt, ready) {
    var msg = ready ? Text.literal('\u2726 ' + txt).lightPurple() : Text.literal(txt).darkPurple()
    if (typeof p.setStatusMessage === 'function') p.setStatusMessage(msg); else p.displayClientMessage(msg, true)
  }
  function tryUse(p, skill, cd, name) {
    var key = String(p.uuid) + skill, t = now(p.level)
    if (readyAt[key] && t < readyAt[key]) {
      say(p, name + ' ready in ' + Math.ceil((readyAt[key] - t) / 20) + 's', false)
      return false
    }
    readyAt[key] = t + cd; told[key] = false
    return true
  }

  // ---- Reap: melee hits cleave the arc in front ----
  var lastArc = {}
  NativeEvents.onEvent('net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent', guard('reap', function (event) {
    var victim = event.getEntity(), src = event.getSource(), p = attackerOf(src)
    if (!p || !(p instanceof J.Player) || victim instanceof J.Player) return
    var pid = String(p.uuid)
    if (busy[pid] || directOf(src) != p || !src.is(J.Types.PLAYER_ATTACK)) return
    if (!isScythe(p.getMainHandItem())) return
    var amount = event.getAmount() * REAP_MULT, h = horiz(p), c = [p.getX(), p.getY(), p.getZ()]
    var cosArc = Math.cos(REAP_ARC * Math.PI / 180), lvl = p.level, t = now(lvl)
    if (!lastArc[pid] || t - lastArc[pid] >= 6) { lastArc[pid] = t; arc(p, h) }
    var list = mobsNear(p, c, REAP_RANGE + 1)
    for (var i = 0; i < list.length; i++) {
      var m = list[i]
      if (m == victim) continue
      var rel = [m.getX() - c[0], 0, m.getZ() - c[2]], d = len(rel)
      if (d > REAP_RANGE + m.getBbWidth() / 2 || (d > 0.5 && dot(unit(rel), h) < cosArc)) continue
      strike(p, m, amount, false)
    }
  }))
  function arc(p, h) {                        // a wide dark sweep in front of the player
    var lvl = p.level, c = [p.getX(), p.getY() + 1.0, p.getZ()], right = [-h[2], 0, h[0]]
    for (var i = 0; i <= 16; i++) {
      var a = (-REAP_ARC + i * REAP_ARC / 8) * Math.PI / 180, r = 2.6
      var dir = add(mul(h, Math.cos(a)), right, Math.sin(a))
      var q = add(c, dir, r)
      dust(lvl, DARK, BLACK, 1.0, q[0], q[1] + (8 - i) * 0.03, q[2])
      if (i % 2 == 0) dust(lvl, HOT, VIOLET, 0.6, q[0], q[1] + 0.08, q[2])
    }
    sound(lvl, 'minecraft:entity.player.attack.sweep', c, 0.8, 0.6)
  }

  // ---- Void Harvest ----
  function harvest(p) {
    var lvl = p.level, server = lvl.getServer(), pid = String(p.uuid)
    var c = [p.getX(), Math.floor(p.getY() + 0.01), p.getZ()]
    var fx = new Fx(lvl, c), dmg = attackOf(p) * HARVEST_MULT
    var spikes = []
    for (var i = 0; i < NSPIKES; i++) {
      var a = i / NSPIKES * Math.PI * 2, at = [c[0] + Math.cos(a) * RING_R, c[1], c[2] + Math.sin(a) * RING_R]
      var tw = qmul(qy(Math.random() * Math.PI), qx((Math.random() - 0.5) * 0.25))
      spikes.push({ at: at, q: tw, base: fx.spawn('minecraft:crying_obsidian', spikeFrame(tw, 0, 0), at),
        top: fx.spawn('cataclysm:void_stone', spikeFrame(tw, 0, 1), at), h: 1.1 + Math.random() * 0.5 })
    }
    function spikeFrame(q, h, part) {        // part 0: the wide base, part 1: the narrow tip on top of it
      if (part == 0) return tf([0, h * 0.5 * 0.55, 0], q, [0.9, Math.max(0.01, h * 0.55), 0.9])
      return tf([0, h * 0.55 + h * 0.45 * 0.5, 0], q, [0.55, Math.max(0.01, h * 0.45), 0.55])
    }
    function grow(h, dur, k) {
      for (var j = 0; j < spikes.length; j++) {
        var s = spikes[j], hh = h * (k ? s.h : 1)
        fx.move(s.base, spikeFrame(s.q, hh, 0), dur); fx.move(s.top, spikeFrame(s.q, hh, 1), dur)
      }
    }
    sound(lvl, 'minecraft:block.respawn_anchor.deplete', c, 1.0, 0.6)
    sound(lvl, 'minecraft:entity.warden.emerge', c, 0.5, 1.4)
    for (var d = 0; d < 30; d++) { var ra = Math.random() * Math.PI * 2; dust(lvl, HOT, VIOLET, 1.0, c[0] + Math.cos(ra) * RING_R, c[1] + 0.2, c[2] + Math.sin(ra) * RING_R) }
    later(server, 1, 'harvest', function () { grow(1.0, 3, false) })
    later(server, 4, 'harvest', function () { grow(2.4, 6, true); sound(lvl, 'minecraft:block.amethyst_block.resonate', c, 1.0, 0.5) })
    // the pull
    for (var t = 4; t <= 13; t++) later(server, t, 'pull', function () {
      var list = mobsNear(p, c, PULL_R)
      for (var j = 0; j < list.length; j++) {
        var m = list[j], rel = [c[0] - m.getX(), 0, c[2] - m.getZ()], d = len(rel)
        if (d < 1.6 || d > PULL_R) continue
        var v = mul(unit(rel), Math.min(0.55, 0.18 + d * 0.05))
        setVel(m, v[0], Math.max(0.05, velY(m)), v[2])
        if (Math.random() < 0.5) dust(lvl, DARK, BLACK, 0.8, m.getX(), m.getY() + 0.3, m.getZ())
      }
      for (var k = 0; k < spikes.length; k += 2) { var s = spikes[k].at; dust(lvl, HOT, VIOLET, 0.5, s[0], s[1] + 2.2 + Math.random() * 0.5, s[2]) }
    })
    // the sweep: a scythe of blocks around the player, turning a full circle in 12 ticks
    var y = 1.1, a0 = Math.atan2(horiz(p)[2], horiz(p)[0])
    var parts = [{ c: [3.0, y, 0], s: [4.4, 0.22, 0.22], b: 'cataclysm:void_stone', q: [0, 0, 0, 1] },
      { c: [5.2, y, 0], s: [0.85, 0.85, 0.85], b: 'minecraft:black_concrete', q: qmul(qy(Math.PI / 4), qx(Math.PI / 4)) }]
    var prev = [5.2, 0]
    for (var k = 1; k <= 5; k++) {           // the blade curves from the snath's tip toward the leading side
      var ph = k / 5 * Math.PI * 0.5, pt = [5.2 - 1.9 * (1 - Math.cos(ph)), 3.0 * Math.sin(ph)]
      var mid = [(pt[0] + prev[0]) / 2, (pt[1] + prev[1]) / 2], dv = [pt[0] - prev[0], pt[1] - prev[1]]
      var L = Math.sqrt(dv[0] * dv[0] + dv[1] * dv[1]) * 1.12, ang = -Math.atan2(dv[1], dv[0]), wdt = 0.75 * (1 - k / 7)
      parts.push({ c: [mid[0], y, mid[1]], s: [L, 0.18, wdt], b: 'minecraft:crying_obsidian', q: qy(ang) })
      var out = [Math.cos(-ang + Math.PI / 2), Math.sin(-ang + Math.PI / 2)]
      parts.push({ c: [mid[0] + out[0] * wdt * 0.55, y, mid[1] + out[1] * wdt * 0.55], s: [L, 0.2, 0.12], b: 'minecraft:amethyst_block', q: qy(ang) })
      prev = pt
    }
    function bladeFrame(pt, th, k) {           // turned by th about the player; the blade's leading side is +th
      var q = qy(-th), cc = qrot(q, pt.c)
      return tf(cc, qmul(q, pt.q), mul(pt.s, k))
    }
    var ids = [], STEPS = 12, hit = {}
    later(server, 14, 'sweep', function () {
      for (var j = 0; j < parts.length; j++) ids.push(fx.spawn(parts[j].b, bladeFrame(parts[j], a0, 1)))
      sound(lvl, 'minecraft:entity.warden.sonic_boom', c, 0.5, 1.2)
      sound(lvl, 'minecraft:entity.player.attack.sweep', c, 1.0, 0.4)
    })
    for (var st = 1; st <= STEPS; st++) (function (st) {
      later(server, 14 + st, 'sweep', function () {
        var th = a0 + st / STEPS * Math.PI * 2, thPrev = a0 + (st - 1) / STEPS * Math.PI * 2
        for (var j = 0; j < parts.length; j++) fx.move(ids[j], bladeFrame(parts[j], th, 1), 1)
        // hits: every mob in the slice the blade just passed
        var list = mobsNear(p, c, SWEEP_R + 1)
        for (var m = 0; m < list.length; m++) {
          var mob = list[m], id = String(mob.uuid)
          if (hit[id]) continue
          var rx = mob.getX() - c[0], rz = mob.getZ() - c[2], d = Math.sqrt(rx * rx + rz * rz)
          if (d > SWEEP_R + mob.getBbWidth() / 2) continue
          var am = Math.atan2(rz, rx), rel = am - thPrev
          while (rel < 0) rel += Math.PI * 2
          while (rel >= Math.PI * 2) rel -= Math.PI * 2
          if (rel <= Math.PI * 2 / STEPS + 0.05 || d < 1.2) { hit[id] = 1; strike(p, mob, dmg, true) }
        }
        for (var e = 0; e < 6; e++) {        // the edge's wake
          var rr = 2 + Math.random() * 4.5, aa = th - Math.random() * 0.4
          dust(lvl, HOT, VIOLET, 0.8, c[0] + Math.cos(aa) * rr, c[1] + y + (Math.random() - 0.5) * 0.4, c[2] + Math.sin(aa) * rr)
          dust(lvl, DARK, BLACK, 1.1, c[0] + Math.cos(aa - 0.3) * rr, c[1] + y, c[2] + Math.sin(aa - 0.3) * rr)
        }
      })
    })(st)
    // the blade fades, the spikes crumble
    later(server, 15 + STEPS, 'end', function () {
      for (var j = 0; j < parts.length; j++) fx.move(ids[j], bladeFrame(parts[j], a0 + Math.PI * 2 + 0.3, 0.01), 3)
      grow(0, 5, false)
      for (var k = 0; k < spikes.length; k++) {
        var s = spikes[k].at
        for (var n = 0; n < 5; n++) dust(lvl, Math.random() < 0.5 ? VIOLET : DARK, BLACK, 0.9, s[0] + (Math.random() - 0.5) * 0.9, s[1] + Math.random() * 2.2, s[2] + (Math.random() - 0.5) * 0.9)
      }
      sound(lvl, 'minecraft:block.amethyst_block.break', c, 1.0, 0.5)
    })
    later(server, 22 + STEPS, 'end', function () { fx.killAll() })
  }

  // ---- Rift Step ----
  function rift(p) {
    var lvl = p.level, server = lvl.getServer(), h = horiz(p)
    var fx = new Fx(lvl, [p.getX(), p.getY(), p.getZ()]), dmg = attackOf(p) * RIFT_MULT
    setVel(p, h[0] * RIFT_SPEED, 0.22, h[2] * RIFT_SPEED)
    try { p.fallDistance = 0 } catch (e) {}
    sound(lvl, 'minecraft:entity.enderman.teleport', [p.getX(), p.getY(), p.getZ()], 0.8, 0.6)
    sound(lvl, 'minecraft:entity.breeze.wind_burst', [p.getX(), p.getY(), p.getZ()], 0.7, 0.7)
    var trail = [], last = null
    for (var t = 0; t <= 6; t++) later(server, t, 'rift', function () {
      var at = [p.getX(), Math.floor(p.getY() + 0.01), p.getZ()]
      if (last && len(sub(at, last)) < 0.7) return
      last = at
      var q = qmul(qy(Math.random() * Math.PI), qx((Math.random() - 0.5) * 0.6))
      var sz = 0.7 + Math.random() * 0.3
      trail.push({ at: at, q: q, s: sz, i: fx.spawn(trail.length % 2 ? 'minecraft:crying_obsidian' : 'cataclysm:void_stone', tf([0, 0.45, 0], q, [sz, sz, sz]), at) })
      for (var n = 0; n < 5; n++) dust(lvl, HOT, VIOLET, 0.7, at[0] + (Math.random() - 0.5), at[1] + 0.4 + Math.random(), at[2] + (Math.random() - 0.5))
      try { p.fallDistance = 0 } catch (e) {}
    })
    later(server, 14, 'collapse', function () {
      var hit = {}
      for (var k = 0; k < trail.length; k++) {
        var s = trail[k]
        fx.move(s.i, tf([0, 0.45, 0], qmul(qy(1.2), s.q), [0.01, 0.01, 0.01]), 4)
        for (var n = 0; n < 6; n++) {
          var off = [(Math.random() - 0.5) * 2.4, Math.random() * 1.6, (Math.random() - 0.5) * 2.4]
          dust(lvl, VIOLET, DARK, 0.8, s.at[0] + off[0], s.at[1] + off[1], s.at[2] + off[2])
        }
        var list = mobsNear(p, s.at, RIFT_HIT_R + 1)
        for (var m = 0; m < list.length; m++) {
          var mob = list[m], id = String(mob.uuid)
          if (hit[id]) continue
          var rx = mob.getX() - s.at[0], rz = mob.getZ() - s.at[2]
          if (Math.sqrt(rx * rx + rz * rz) > RIFT_HIT_R + mob.getBbWidth() / 2) continue
          hit[id] = 1; strike(p, mob, dmg, true)
        }
      }
      if (trail.length) sound(lvl, 'minecraft:block.respawn_anchor.deplete', trail[Math.floor(trail.length / 2)].at, 1.0, 1.2)
    })
    later(server, 19, 'collapse', function () {
      for (var k = 0; k < trail.length; k++) { var s = trail[k]; motes(lvl, s.at[0], s.at[1] + 0.45, s.at[2], 6, 0.8) }
      fx.killAll()
    })
  }

  // ---- the skills, on right-click ----
  ItemEvents.rightClicked(ITEM, guard('use', function (event) {
    var p = event.player
    if (!p || p.level.isClientSide() || p.isSpectator()) return
    if (String(event.hand) != 'MAIN_HAND') return
    if (p.isCrouching()) { if (tryUse(p, 'rift', RIFT_CD, 'Rift Step')) { rift(p); note('rift', 'right-click') } }
    else if (tryUse(p, 'harvest', HARVEST_CD, 'Void Harvest')) { harvest(p); note('harvest', 'right-click') }
  }))

  // ---- a kill: the soul goes into a void block that implodes ----
  NativeEvents.onEvent('net.neoforged.neoforge.event.entity.living.LivingDeathEvent', guard('death', function (event) {
    var m = event.getEntity()
    if (m instanceof J.Player) return
    var p = attackerOf(event.getSource())
    if (!p || !(p instanceof J.Player) || !isScythe(p.getMainHandItem())) return
    var lvl = m.level, server = lvl.getServer()
    var from = [m.getX(), m.getY() + m.getBbHeight() * 0.5, m.getZ()], to = [m.getX(), m.getY() + m.getBbHeight() + 1.2, m.getZ()]
    var fx = new Fx(lvl, to), q = qmul(qy(Math.PI / 4), qx(Math.PI / 5))
    for (var t = 0; t < 4; t++) (function (t) {
      later(server, t, 'soul', function () {
        for (var n = 0; n < 4; n++) {
          var f = (t + n / 4) / 4, pt = add(from, sub(to, from), f)
          dust(lvl, [0.6, 0.9, 1.0], VIOLET, 0.7, pt[0] + Math.sin(f * 9) * 0.25, pt[1], pt[2] + Math.cos(f * 9) * 0.25)
        }
      })
    })(t)
    var b = fx.spawn('cataclysm:void_stone', tf([0, 0, 0], q, [0.6, 0.6, 0.6]))
    later(server, 4, 'soul', function () { fx.move(b, tf([0, 0, 0], qmul(qy(2.4), q), [0.02, 0.02, 0.02]), 5) })
    later(server, 9, 'soul', function () {
      for (var i = 0; i < 16; i++) dust(lvl, HOT, VIOLET, 0.7 + Math.random() * 0.5, to[0] + (Math.random() - 0.5) * 0.6, to[1] + (Math.random() - 0.5) * 0.6, to[2] + (Math.random() - 0.5) * 0.6)
      dust(lvl, DARK, BLACK, 2.5, to[0], to[1], to[2])
      motes(lvl, to[0], to[1], to[2], 12, 1.2)
      sound(lvl, 'minecraft:entity.enderman.teleport', to, 0.6, 0.5)
      fx.killAll()
    })
  }))

  // ---- while held: motes spiral into the black hole; skills announce when they're ready ----
  function holeOf(p) {                        // roughly where the blade meets the snath of a scythe held in the right hand
    var h = horiz(p), right = [-h[2], 0, h[0]], crouch = p.isCrouching() ? -0.3 : 0
    return add(add(add([p.getX(), p.getY(), p.getZ()], [0, 1.85 + crouch, 0]), right, 0.45), h, 0.35)
  }
  // purple pixels rising off the blade (it arcs back and up from the hole), drifting up and away
  var STREAM = [[0.85, 0.55, 1.0], [0.6, 0.27, 0.95], [0.45, 0.15, 0.8], [0.93, 0.82, 1.0]]
  function streamFrom(p, lvl, hc) {
    var h = horiz(p)
    for (var k = 0; k < 3; k++) {
      var t = Math.random(), a = t * Math.PI * 0.75
      var q = add(add(hc, h, -Math.sin(a) * 0.8), [0, (1 - Math.cos(a)) * 0.35 + 0.1, 0])
      var c = STREAM[Math.floor(Math.random() * STREAM.length)]
      dust(lvl, c, DARK, 0.45 + Math.random() * 0.45, q[0] + (Math.random() - 0.5) * 0.15, q[1] + Math.random() * 0.35, q[2] + (Math.random() - 0.5) * 0.15)
    }
    if (Math.random() < 0.35) motes(lvl, hc[0], hc[1] + 0.3, hc[2], 1, 0.15)
  }
  ServerEvents.tick(guard('tick', function (event) {
    var server = event.server, tc = server.getTickCount()
    if (tc % 2 != 0) return
    var ps = server.getPlayerList().getPlayers()
    for (var i = 0; i < ps.size(); i++) {
      var p = ps.get(i)
      if (p.isSpectator() || p.isInvisible() || !isScythe(p.getMainHandItem())) continue
      var lvl = p.level, hc = holeOf(p), a = tc * 0.35
      for (var k = 0; k < 2; k++) {
        var aa = a + k * Math.PI, r = 0.55 - ((tc / 2) % 6) * 0.08
        dust(lvl, k ? HOT : VIOLET, DARK, 0.35, hc[0] + Math.cos(aa) * r, hc[1] + Math.sin(aa * 0.5) * 0.08, hc[2] + Math.sin(aa) * r)
      }
      if (tc % 6 == 0) dust(lvl, DARK, BLACK, 0.6, hc[0], hc[1], hc[2])
      streamFrom(p, lvl, hc)
      if (tc % 20 == 0) {
        var pid = String(p.uuid), t = now(lvl), sk = [['harvest', 'Void Harvest'], ['rift', 'Rift Step']]
        for (var s = 0; s < sk.length; s++) {
          var key = pid + sk[s][0]
          if (readyAt[key] && t >= readyAt[key] && !told[key]) { told[key] = true; say(p, sk[s][1] + ' ready', true) }
        }
      }
    }
  }))

  // left behind if the server stopped mid-skill
  ServerEvents.loaded(function (event) { try { event.server.runCommandSilent('kill @e[type=block_display,tag=' + FX + ']') } catch (e) {} })

  return { harvest: harvest, rift: rift }
})()
