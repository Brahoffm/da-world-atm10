// Da World Inc. - Voidrend, the Hollow Merchant's sword enchantment (server only: kubejs/server_scripts/dw_voidrend.js)
//
// The enchantment (dwquests:voidrend, I-III) comes from datapacks/Voidrend.zip; this script gives it its power:
//   - each melee hit on a mob charges it: 10% / 12.5% / 16.7% by level (10, 8 or 6 hits), at most one charge every half second
//   - the charge shows as a void bar in the action bar, and pulses when full
//   - at 100%, the next hit or any swing (at the air or a block) unleashes a void crescent forward, so it works as a ranged opener: it widens from 1.5 to 5 blocks over the first 8 blocks and
//     flies 20 blocks in a second, hitting every mob it passes once for 150% / 200% / 250% of the player's attack damage
//   - it stops at solid blocks, never breaks them, and never hurts players, pets, villagers or armor stands
// The crescent is 24 block_display pieces (crying obsidian, amethyst edge) summoned at the release point; their
// transformations get two keyframes (widen, then fly) and clients smooth the motion, so it costs ~50 commands a slash.
// Written in plain ES5 (var / function): KubeJS's Rhino trips over const/let in some shapes.
// Design and previews: tools/slash_fx.py.

var dwVoidrend = (function () {
  var ID = 'dwquests:voidrend'
  var GAIN = [0, 10, 12.5, 100 / 6]           // charge per hit, by level
  var MULT = [0, 1.5, 2.0, 2.5]               // slash damage x attack damage, by level
  var HIT_GAP = 10                            // ticks between hits that charge
  var RANGE = 20, WIDEN = 8, W0 = 1.5, W1 = 5, NPTS = 13, ROLL = -18 * Math.PI / 180
  var DARK = [0.06, 0, 0.12], BLACK = [0, 0, 0], VIOLET = [0.62, 0.2, 0.95], HOT = [0.95, 0.75, 1.0]

  var J = {}
  try {
    J.DC = Java.loadClass('net.minecraft.core.component.DataComponents')
    J.Attr = Java.loadClass('net.minecraft.world.entity.ai.attributes.Attributes')
    J.Living = Java.loadClass('net.minecraft.world.entity.LivingEntity')
    J.Player = Java.loadClass('net.minecraft.world.entity.player.Player')
    J.Npc = Java.loadClass('net.minecraft.world.entity.npc.Npc')
    J.Stand = Java.loadClass('net.minecraft.world.entity.decoration.ArmorStand')
    J.Own = Java.loadClass('net.minecraft.world.entity.OwnableEntity')
    J.AABB = Java.loadClass('net.minecraft.world.phys.AABB')
    J.BlockPos = Java.loadClass('net.minecraft.core.BlockPos')
    J.Types = Java.loadClass('net.minecraft.world.damagesource.DamageTypes')
      } catch (e) { console.error('[dw_voidrend] class load failed: ' + e) }
  var XJ = null
  try {
    XJ = { Trans: Java.loadClass('net.minecraft.core.particles.DustColorTransitionOptions'),
      V: Java.loadClass('org.joml.Vector3f'), T: Java.loadClass('net.minecraft.core.particles.ParticleTypes') }
  } catch (e) { console.warn('[dw_voidrend] particle classes hidden, using commands') }

  var useJava = !!XJ, opts = {}, seen = {}, seq = 0
  var lastHit = {}          // player uuid -> game time of the last hit that charged
  var slashing = {}         // player uuid -> true while their slash deals damage (so it doesn't charge itself)
  var full = {}             // player uuid -> the player, while their charge is full (for the pulsing bar)
  var lastErr = {}

  function note(k, how) { if (!seen[k]) { seen[k] = 1; console.info('[dw_voidrend] ' + k + ' via ' + how) } }
  function guard(name, fn) {
    return function (a, b) {
      try { return fn(a, b) } catch (err) {
        var t = Date.now()
        if (!lastErr[name] || t - lastErr[name] > 60000) { lastErr[name] = t; console.error('[dw_voidrend] ' + name + ': ' + err) }
      }
    }
  }
  function r2(n) { return Math.round(n * 100) / 100 }
  function now(lvl) { return typeof lvl.getTime === 'function' ? lvl.getTime() : lvl.getGameTime() }
  function attackerOf(src) { return src ? (typeof src.getActual === 'function' ? src.getActual() : src.getEntity()) : null }
  function directOf(src) { return src ? (typeof src.getImmediate === 'function' ? src.getImmediate() : src.getDirectEntity()) : null }

  // ---- particles and sounds (same approach as dw_execute_fx.js) ----
  function dust(lvl, c0, c1, sc, x, y, z) {
    sc = Math.max(0.2, Math.min(4, Math.round(sc * 10) / 10))
    if (useJava) {
      try {
        var key = c0.join() + '|' + c1.join() + '|' + sc
        var o = opts[key]
        if (!o) o = opts[key] = new XJ.Trans(new XJ.V(c0[0], c0[1], c0[2]), new XJ.V(c1[0], c1[1], c1[2]), sc)
        lvl.sendParticles(o, x, y, z, 1, 0, 0, 0, 0); return
      } catch (e) { useJava = false; console.warn('[dw_voidrend] sendParticles failed, using commands: ' + e) }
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

  // ---- vectors ----
  function add(a, b, k) { if (k == null) k = 1; return [a[0] + b[0] * k, a[1] + b[1] * k, a[2] + b[2] * k] }
  function sub(a, b) { return [a[0] - b[0], a[1] - b[1], a[2] - b[2]] }
  function mul(a, k) { return [a[0] * k, a[1] * k, a[2] * k] }
  function dot(a, b) { return a[0] * b[0] + a[1] * b[1] + a[2] * b[2] }
  function cross(a, b) { return [a[1] * b[2] - a[2] * b[1], a[2] * b[0] - a[0] * b[2], a[0] * b[1] - a[1] * b[0]] }
  function len(a) { return Math.sqrt(dot(a, a)) }
  function unit(a) { var n = len(a) || 1; return [a[0] / n, a[1] / n, a[2] / n] }
  function rotAbout(v, ax, ang) {              // Rodrigues
    var c = Math.cos(ang), s = Math.sin(ang)
    return add(add(mul(v, c), cross(ax, v), s), ax, dot(ax, v) * (1 - c))
  }
  function quatFromBasis(x, y, z) {           // rotation whose columns are x, y, z -> [qx, qy, qz, qw]
    var m00 = x[0], m10 = x[1], m20 = x[2], m01 = y[0], m11 = y[1], m21 = y[2], m02 = z[0], m12 = z[1], m22 = z[2]
    var tr = m00 + m11 + m22, q
    if (tr > 0) { var s = Math.sqrt(tr + 1) * 2; q = [(m21 - m12) / s, (m02 - m20) / s, (m10 - m01) / s, 0.25 * s] }
    else if (m00 > m11 && m00 > m22) { var s1 = Math.sqrt(1 + m00 - m11 - m22) * 2; q = [0.25 * s1, (m01 + m10) / s1, (m02 + m20) / s1, (m21 - m12) / s1] }
    else if (m11 > m22) { var s2 = Math.sqrt(1 + m11 - m00 - m22) * 2; q = [(m01 + m10) / s2, 0.25 * s2, (m12 + m21) / s2, (m02 - m20) / s2] }
    else { var s3 = Math.sqrt(1 + m22 - m00 - m11) * 2; q = [(m02 + m20) / s3, (m12 + m21) / s3, 0.25 * s3, (m10 - m01) / s3] }
    var n = Math.sqrt(q[0] * q[0] + q[1] * q[1] + q[2] * q[2] + q[3] * q[3])
    return [q[0] / n, q[1] / n, q[2] / n, q[3] / n]
  }
  function qrot(q, v) {
    var x = q[0], y = q[1], z = q[2], w = q[3]
    var tx = 2 * (y * v[2] - z * v[1]), ty = 2 * (z * v[0] - x * v[2]), tz = 2 * (x * v[1] - y * v[0])
    return [v[0] + w * tx + (y * tz - z * ty), v[1] + w * ty + (z * tx - x * tz), v[2] + w * tz + (x * ty - y * tx)]
  }
  function f3(a) { return '[' + r2(a[0]) + 'f,' + r2(a[1]) + 'f,' + r2(a[2]) + 'f]' }
  function f4(q) { var o = []; for (var i = 0; i < 4; i++) o.push(Math.round(q[i] * 10000) / 10000 + 'f'); return '[' + o.join(',') + ']' }

  // ---- the enchantment on a stack ----
  function levelOf(stack) {
    if (!stack || stack.isEmpty()) return 0
    var en = null
    try { en = stack.get(J.DC.ENCHANTMENTS) } catch (e) { en = stack.getEnchantments() }
    if (!en || en.isEmpty()) return 0
    var it = en.keySet().iterator()
    while (it.hasNext()) {
      var h = it.next()
      var k = h.unwrapKey()
      if (k.isPresent() && String(k.get().location()) == ID) return en.getLevel(h)
    }
    return 0
  }

  // ---- the charge bar ----
  function bar(p, charge, pulse) {
    var cells = 10, on = Math.round(charge / 10), msg
    if (charge >= 100) {
      var a = Text.literal('\u2726 VOIDREND \u2726 '), b = Text.literal('swing to unleash')
      msg = (pulse ? a.lightPurple() : a.darkPurple()).bold(true).append(pulse ? b.darkPurple() : b.lightPurple())
    } else {
      msg = Text.literal('Voidrend ').darkPurple()
        .append(Text.literal(repeat('\u258C', on)).lightPurple())
        .append(Text.literal(repeat('\u258C', cells - on)).darkGray())
        .append(Text.literal(' ' + Math.floor(charge) + '%').gray())
    }
    if (typeof p.setStatusMessage === 'function') { p.setStatusMessage(msg); note('bar', 'setStatusMessage') }
    else { p.displayClientMessage(msg, true); note('bar', 'displayClientMessage') }
  }
  function repeat(s, n) { var o = ''; for (var i = 0; i < n; i++) o += s; return o }

  // ---- who the slash may hit ----
  function canHit(p, e) {
    if (!(e instanceof J.Living) || e == p || !e.isAlive() || e.isRemoved()) return false
    if (e instanceof J.Player || e instanceof J.Npc || e instanceof J.Stand) return false
    if (e instanceof J.Own) { try { if (e.getOwnerUUID() != null) return false } catch (x) {} }
    if (e.isInvulnerable()) return false
    var tags = e.getTags()
    if (tags && (tags.contains('dw_hollow') || tags.contains('dw_npc'))) return false
    return true
  }

  // ---- the slash ----
  function slash(p, level) {
    var lvl = p.level, server = lvl.getServer(), dim = String(lvl.dimension)
    var tag = 'dw_vr_' + (++seq), pid = String(p.uuid)
    var look = p.getLookAngle(), lk = unit([look.x(), look.y(), look.z()])
    var pitch = Math.max(-25, Math.min(25, Math.asin(lk[1]) * 180 / Math.PI)) * Math.PI / 180
    var h = unit([lk[0], 0, lk[2]])
    if (len([lk[0], 0, lk[2]]) < 1e-3) h = [0, 0, 1]
    var fwd = unit([h[0] * Math.cos(pitch), Math.sin(pitch), h[2] * Math.cos(pitch)])
    var right = unit(cross(fwd, [0, 1, 0])), up = cross(right, fwd)
    var rax = rotAbout(right, fwd, ROLL), uax = rotAbout(up, fwd, ROLL)
    var eye = [p.getX(), p.getEyeY(), p.getZ()]
    var start = add(add(eye, fwd, 1.0), up, -0.45)
    var damage = p.getAttributeValue(J.Attr.ATTACK_DAMAGE) * MULT[level]

    // the crescent at width 1, centred on the origin; every piece's frame scales with the width
    var th70 = Math.sin(70 * Math.PI / 180), pts = []
    for (var i = 0; i < NPTS; i++) {
      var s = i / (NPTS - 1) * 2 - 1, th = s * 70 * Math.PI / 180
      var x = Math.sin(th) / th70 * 0.5, back = (1 - Math.cos(th)) * 0.45, lift = -0.12 * (1 - Math.cos(th))
      pts.push({ p: add(add(mul(rax, x), fwd, -back), uax, lift), r: 0.012 + 0.084 * Math.pow(1 - Math.abs(s), 0.8) })
    }
    var pieces = []
    for (var j = 0; j < NPTS - 1; j++) {
      var a = pts[j].p, b = pts[j + 1].p, r = (pts[j].r + pts[j + 1].r) / 2
      var f = unit(sub(b, a)), L = len(sub(b, a)) * 1.08
      var depth = unit(sub(fwd, mul(f, dot(fwd, f)))), upv = cross(depth, f)
      var q = quatFromBasis(f, upv, depth), c = mul(add(a, b), 0.5)
      pieces.push({ c: c, q: q, s: [L, 2 * r, 0.024], block: 'minecraft:crying_obsidian' })
      pieces.push({ c: add(c, fwd, 0.02), q: q, s: [L, 0.9 * r, 0.024], block: 'minecraft:amethyst_block' })
    }
    function width(t) { return W0 + (W1 - W0) * Math.min(1, t / WIDEN) }
    function dist(t) { return Math.min(RANGE, t) }
    function frame(pc, t, shrink) {           // the piece's transformation at time t, relative to the release point
      var w = width(t) * (shrink ? 0.01 : 1), sc = mul(pc.s, w)
      var centre = add(mul(fwd, dist(t)), pc.c, width(t))
      var tr = sub(centre, qrot(pc.q, mul(sc, 0.5)))
      return '{left_rotation:' + f4(pc.q) + ',right_rotation:[0f,0f,0f,1f],translation:' + f3(tr) + ',scale:' + f3(sc) + '}'
    }
    function run(c) { server.runCommandSilent('execute in ' + dim + ' run ' + c) }
    function piece(i) { return '@e[type=block_display,tag=' + tag + '_' + i + ',limit=1]' }
    function keyframe(t, dur, shrink) {
      for (var i = 0; i < pieces.length; i++)
        run('data merge entity ' + piece(i) + ' {start_interpolation:0,interpolation_duration:' + dur + ',transformation:' + frame(pieces[i], t, shrink) + '}')
    }
    function at(t, fn) { server.scheduleInTicks(t, guard('tick', fn)) }

    // release: burst at the sword, the pieces appear small at the release point
    for (var k = 0; k < 18; k++) dust(lvl, HOT, VIOLET, 1.2, start[0] + (Math.random() - 0.5), start[1] + (Math.random() - 0.5) * 0.8, start[2] + (Math.random() - 0.5))
    motes(lvl, start[0], start[1], start[2], 10, 0.8)
    sound(lvl, 'minecraft:entity.player.attack.sweep', start, 1.0, 0.5)
    sound(lvl, 'minecraft:block.respawn_anchor.deplete', start, 0.8, 1.4)
    sound(lvl, 'minecraft:entity.warden.sonic_boom', start, 0.35, 1.6)
    for (var pi = 0; pi < pieces.length; pi++) {
      run('summon block_display ' + r2(start[0]) + ' ' + r2(start[1]) + ' ' + r2(start[2]) +
        ' {Tags:["dw_vrfx","' + tag + '","' + tag + '_' + pi + '"],block_state:{Name:"' + pieces[pi].block + '"},brightness:{sky:15,block:15},' +
        'view_range:2f,transformation:' + frame(pieces[pi], 0) + '}')
    }

    var hit = {}, ended = false, endT = RANGE + 1
    function finish(t) {
      if (ended) return
      ended = true
      keyframe(Math.max(0, t), 3, true)
      at(4, function () { run('kill @e[type=block_display,tag=' + tag + ']') })
    }
    // clients smooth it between two keyframes: widen while flying 8 blocks, then fly the rest at full width
    at(1, function () { if (!ended) keyframe(WIDEN, WIDEN, false) })
    at(1 + WIDEN, function () { if (!ended) keyframe(RANGE, RANGE - WIDEN, false) })

    // the server follows the same path one tick behind the release, hitting mobs and stopping at walls
    function step(t) {
      return function () {
        if (ended) return
        var st = t - 1, d0 = dist(Math.max(0, st - 1)), d1 = dist(Math.max(0, st)), w = width(st)
        var c1 = add(start, fwd, d1)
        // a wall in the way ends it where it hits
        for (var sdist = d0; sdist <= d1 + 1e-6; sdist += 0.5) {
          var cp = add(start, fwd, sdist)
          var bp = J.BlockPos.containing(cp[0], cp[1], cp[2])
          var bs = lvl.getBlockState(bp)
          if (!bs.getCollisionShape(lvl, bp).isEmpty()) {
            for (var n = 0; n < 16; n++) dust(lvl, HOT, VIOLET, 1.0, cp[0] + (Math.random() - 0.5) * w * 0.6, cp[1] + (Math.random() - 0.5) * 1.2, cp[2] + (Math.random() - 0.5) * w * 0.6)
            motes(lvl, cp[0], cp[1], cp[2], 14, 1.0)
            sound(lvl, 'minecraft:block.amethyst_block.break', cp, 1.0, 0.6)
            finish(st)
            return
          }
        }
        // mobs it passes
        var lo = add(start, fwd, d0), mid = add(lo, sub(c1, lo), 0.5), half = w / 2 + 2.5 + (d1 - d0) / 2
        var box = new J.AABB(mid[0] - half, mid[1] - 3, mid[2] - half, mid[0] + half, mid[1] + 3, mid[2] + half)
        var list = lvl.getEntitiesOfClass(J.Living, box)
        for (var e = 0; e < list.size(); e++) {
          var m = list.get(e), id = String(m.uuid)
          if (hit[id] || !canHit(p, m)) continue
          var mc = [m.getX(), m.getY() + m.getBbHeight() / 2, m.getZ()], rel = sub(mc, start)
          var along = dot(rel, fwd), side = Math.abs(dot(rel, right)), vert = dot(rel, up)
          if (along < d0 - 0.8 || along > d1 + 0.8) continue
          if (side > w / 2 + m.getBbWidth() / 2 + 0.2) continue
          if (vert > 1.4 + m.getBbHeight() / 2 || vert < -1.8 - m.getBbHeight() / 2) continue
          hit[id] = 1
          strike(p, m, damage)
        }
        // sparks on the leading edge and a dark wake
        for (var pt = 0; pt < NPTS; pt += 1) {
          var wp = add(c1, pts[pt].p, w)
          if (Math.random() < 0.6) dust(lvl, HOT, VIOLET, 0.6, wp[0] + fwd[0] * 0.15, wp[1] + fwd[1] * 0.15 + (Math.random() - 0.5) * pts[pt].r * w, wp[2] + fwd[2] * 0.15)
          if (st >= 2 && pt % 2 == 0) { var bk = 0.3 + Math.random() * 0.7; dust(lvl, DARK, BLACK, 0.9, wp[0] - fwd[0] * bk, wp[1] - fwd[1] * bk, wp[2] - fwd[2] * bk) }
        }
        if (t >= endT) finish(RANGE)
      }
    }
    for (var t = 1; t <= endT; t++) at(t, step(t))

    function strike(p, m, amount) {
      var mc = [m.getX(), m.getY() + m.getBbHeight() * 0.55, m.getZ()]
      for (var n = 0; n < 14; n++) dust(lvl, HOT, VIOLET, 0.8 + Math.random() * 0.6, mc[0] + (Math.random() - 0.5) * 0.8, mc[1] + (Math.random() - 0.5), mc[2] + (Math.random() - 0.5) * 0.8)
      motes(lvl, mc[0], mc[1], mc[2], 8, 1.0)
      sound(lvl, 'minecraft:entity.evoker_fangs.attack', mc, 0.7, 0.8)
      slashing[pid] = true
      try {
        try { m.invulnerableTime = 0 } catch (x) {}
        var src = p.damageSources().playerAttack(p)
        if (typeof m.attack === 'function') { m.attack(src, amount); note('hit', 'attack') }
        else { m.hurt(src, amount); note('hit', 'hurt') }
      } finally { delete slashing[pid] }
    }
  }

  // ---- charging, from melee hits ----
  var onHit = guard('damage', function (event) {
    var victim = event.getEntity(), src = event.getSource()
    var p = attackerOf(src)
    if (!p || !(p instanceof J.Player) || victim instanceof J.Player) return
    var pid = String(p.uuid)
    if (slashing[pid] || directOf(src) != p || !src.is(J.Types.PLAYER_ATTACK)) return
    if (!canHit(p, victim)) return
    var level = levelOf(p.getMainHandItem())
    if (!level) return
    try { trail(p) } catch (e) { note('trail-error', String(e)) }
    var t = now(p.level)
    if (lastHit[pid] && t - lastHit[pid] < HIT_GAP) return
    lastHit[pid] = t
    var pd = p.persistentData, charge = pd.getFloat('dw_voidrend')
    if (charge >= 100) { release(p, level); return }
    charge = Math.min(100, charge + GAIN[Math.min(3, level)])
    if (charge > 99.5) charge = 100
    pd.putFloat('dw_voidrend', charge)
    if (charge >= 100) {
      full[pid] = p
      fullSince[pid] = t
      p.level.getServer().runCommandSilent('execute at ' + p.username + ' run playsound minecraft:block.respawn_anchor.charge player ' + p.username + ' ~ ~ ~ 0.7 0.6')
    }
    bar(p, charge, false)
  })
  NativeEvents.onEvent('net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent', function (event) { onHit(event) })

  // a full charge goes out on the next hit, or on any left-click with the sword: at the air, or at a block
  var released = {}        // player uuid -> game time of the last release (one per swing)
  var fullSince = {}       // player uuid -> game time the charge filled; the click that filled it must not also release it
  function release(p, level) {
    var pid = String(p.uuid), t = now(p.level)
    if (released[pid] && t - released[pid] < 5) return false
    if (p.persistentData.getFloat('dw_voidrend') < 100) return false
    if (fullSince[pid] != null && t - fullSince[pid] < 4) return false
    released[pid] = t
    p.persistentData.putFloat('dw_voidrend', 0)
    delete full[pid]
    bar(p, 0, false)
    p.server.scheduleInTicks(1, guard('slash', function () { slash(p, Math.min(3, level)) }))
    return true
  }
  function swing(p) {
    if (!p || p.level.isClientSide() || p.isSpectator()) return
    var level = levelOf(p.getMainHandItem())
    if (!level) return
    try { trail(p) } catch (e) { note('trail-error', String(e)) }
    if (release(p, level)) note('release', 'left-click')
  }
  // left-click at the air: KubeJS forwards it from the player's game (every ATM10 player has KubeJS)
  try { ItemEvents.firstLeftClicked(guard('click', function (event) { swing(event.player) })) }
  catch (e) { console.warn('[dw_voidrend] no left-click-air event: ' + e) }
  // left-click at a block
  NativeEvents.onEvent('net.neoforged.neoforge.event.entity.player.PlayerInteractEvent$LeftClickBlock', guard('clickBlock', function (event) {
    if (String(event.getAction()) != 'START') return
    swing(event.getEntity())
  }))

  // ---- the look of the sword (everyone nearby sees it) ----
  function bladeFrame(p) {                     // a rough spot for the blade of a sword held in the right hand
    var lk = p.getLookAngle(), fwd = unit([lk.x(), 0, lk.z()])     // KubeJS hides getYRot, so the facing comes from the look
    if (Math.abs(lk.x()) + Math.abs(lk.z()) < 1e-3) fwd = [0, 0, 1]
    var right = [-fwd[2], 0, fwd[0]]
    var crouch = p.isCrouching() ? -0.3 : 0
    var hand = add(add(add([p.getX(), p.getY(), p.getZ()], [0, 0.78 + crouch, 0]), right, 0.38), fwd, 0.15)
    return { hand: hand, tip: add(add(hand, fwd, 0.95), [0, 0.3, 0]), fwd: fwd, right: right }
  }
  // dark motes drifting off the blade while it's held; denser with bright sparks when the charge is full
  function heldMotes(p, isFull) {
    var lvl = p.level, b = bladeFrame(p), n = isFull ? 3 : 1
    for (var i = 0; i < n; i++) {
      var f = Math.random(), q = add(b.hand, sub(b.tip, b.hand), f)
      dust(lvl, DARK, BLACK, 0.45 + Math.random() * 0.3, q[0] + (Math.random() - 0.5) * 0.12, q[1] + (Math.random() - 0.5) * 0.12, q[2] + (Math.random() - 0.5) * 0.12)
    }
    if (isFull || Math.random() < 0.35) {
      var g = Math.random(), e = add(b.hand, sub(b.tip, b.hand), g)
      dust(lvl, HOT, VIOLET, isFull ? 0.45 : 0.3, e[0], e[1] + 0.05, e[2])
    }
    if (isFull && Math.random() < 0.3) motes(lvl, b.tip[0], b.tip[1], b.tip[2], 1, 0.4)
  }
  var lastTrail = {}
  // a short dark arc in front of the player on each swing
  function trail(p) {
    var pid = String(p.uuid), t = now(p.level)
    if (lastTrail[pid] && t - lastTrail[pid] < 6) return
    lastTrail[pid] = t
    var lvl = p.level, b = bladeFrame(p), c = [p.getX(), p.getEyeY() - 0.5, p.getZ()]
    var pitch = Math.max(-40, Math.min(40, -Math.asin(Math.max(-1, Math.min(1, p.getLookAngle().y()))) * 180 / Math.PI)) * Math.PI / 180
    for (var i = 0; i <= 12; i++) {
      var a = (-60 + i * 10) * Math.PI / 180, r = 1.7
      var dir = add(mul(b.fwd, Math.cos(a)), b.right, -Math.sin(a))
      var q = add(add(c, dir, r * Math.cos(pitch)), [0, -Math.sin(pitch) * r + (6 - i) * 0.05, 0])
      dust(lvl, DARK, BLACK, 0.9, q[0], q[1], q[2])
      if (i % 2 == 0) dust(lvl, HOT, VIOLET, 0.5, q[0], q[1] + 0.05, q[2])
    }
  }
  // a mob killed with the sword (or by its slash) collapses into a small violet implosion
  function implode(lvl, m) {
    var c = [m.getX(), m.getY() + m.getBbHeight() * 0.5, m.getZ()], k = Math.max(0.8, m.getBbWidth() * 1.4)
    var server = lvl.getServer()
    function ring(rad, sc) {
      return guard('implode', function () {
        for (var i = 0; i < 12; i++) {
          var a = i / 12 * Math.PI * 2
          dust(lvl, VIOLET, DARK, sc, c[0] + Math.cos(a) * rad, c[1] + Math.sin(a * 2) * rad * 0.3, c[2] + Math.sin(a) * rad)
        }
      })
    }
    ring(1.3 * k, 1.0)()
    server.scheduleInTicks(1, ring(0.85 * k, 0.9))
    server.scheduleInTicks(2, ring(0.45 * k, 0.8))
    server.scheduleInTicks(3, guard('implode', function () {
      for (var i = 0; i < 14; i++) dust(lvl, HOT, VIOLET, 0.6 + Math.random() * 0.6, c[0] + (Math.random() - 0.5) * 0.5, c[1] + (Math.random() - 0.5) * 0.5, c[2] + (Math.random() - 0.5) * 0.5)
      dust(lvl, DARK, BLACK, 2.5, c[0], c[1], c[2])
      motes(lvl, c[0], c[1], c[2], 10, 1.2)
      sound(lvl, 'minecraft:entity.enderman.teleport', c, 0.5, 0.6)
    }))
  }
  NativeEvents.onEvent('net.neoforged.neoforge.event.entity.living.LivingDeathEvent', guard('death', function (event) {
    var m = event.getEntity()
    if (m instanceof J.Player) return
    var p = attackerOf(event.getSource())
    if (!p || !(p instanceof J.Player) || !levelOf(p.getMainHandItem())) return
    implode(m.level, m)
  }))

  // the full bar pulses while the sword is in hand
  var pulse = false
  ServerEvents.tick(guard('tick', function (event) {
    var server = event.server, tc = server.getTickCount()
    if (tc % 2 == 0) {
      var ps = server.getPlayerList().getPlayers()
      for (var i = 0; i < ps.size(); i++) {
        var h = ps.get(i)
        if (h.isSpectator() || h.isInvisible()) continue
        if (levelOf(h.getMainHandItem())) { try { heldMotes(h, h.persistentData.getFloat('dw_voidrend') >= 100) } catch (e) { note('motes-error', String(e)) } }
      }
    }
    if (tc % 20 != 0) return
    pulse = !pulse
    for (var pid in full) {
      var p = full[pid]
      if (!p || p.isRemoved()) { delete full[pid]; continue }
      if (p.persistentData.getFloat('dw_voidrend') < 100) { delete full[pid]; continue }
      if (levelOf(p.getMainHandItem())) bar(p, 100, pulse)
    }
  }))
  PlayerEvents.loggedIn(guard('login', function (event) {
    var p = event.player
    if (p.persistentData.getFloat('dw_voidrend') >= 100) full[String(p.uuid)] = p
  }))

  // left behind if the server stopped mid-slash
  ServerEvents.loaded(function (event) { try { event.server.runCommandSilent('kill @e[type=block_display,tag=dw_vrfx]') } catch (e) {} })

  return { levelOf: levelOf, slash: slash }
})()
