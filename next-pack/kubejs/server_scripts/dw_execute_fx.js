// Event Horizon - the Execute perk's void beam and tendril (server only: kubejs/server_scripts/dw_execute_fx.js)
//
// skilltrees_perks.js calls dwExecuteFx(player, mob) when Execute procs (server scripts share one scope). This plays:
//   tick 0     a void beam from the player's weapon hand to the mob, sparks where it lands
//   tick 2     the ground cracks beside the mob (a little behind it, from the player's side)
//   tick 3-7   a crying-obsidian tendril (block_display segments) grows out and curves through its chest
//   tick 7     the stab: the kill lands here (the mob is held in place until then)
//   tick 13-20 the tendril sinks back, tip first, and is removed
// At most once a second per player; it returns false then (and on any problem), and the perk kills on the hit as before.
// Written in plain ES5 (var / function): KubeJS's Rhino trips over const/let in some of these shapes.
// Design and previews: tools/execute_fx.py.

var dwExecuteFx = (function () {
  var $Effect = Java.loadClass('net.minecraft.world.effect.MobEffectInstance')
  var $MobEffects = Java.loadClass('net.minecraft.world.effect.MobEffects')
  var XJ = null
  try {
    XJ = { Trans: Java.loadClass('net.minecraft.core.particles.DustColorTransitionOptions'),
      V: Java.loadClass('org.joml.Vector3f'), T: Java.loadClass('net.minecraft.core.particles.ParticleTypes') }
  } catch (e) { console.warn('[dw_execute] particle classes hidden, using commands') }

  var BEAM = 0, CRACK = 2, GROW = 3, STAB = 7, HOLD = 13, SINK = 20, NSEG = 10
  var DARK = [0.06, 0, 0.12], BLACK = [0, 0, 0], VIOLET = [0.62, 0.2, 0.95], HOT = [0.95, 0.75, 1.0]
  var opts = {}, useJava = !!XJ, seq = 0, seen = {}
  var executing = {}        // mob uuid -> true while its tendril is on the way
  var nextFx = {}           // player uuid -> game time the next animation may play

  function note(k, how) { if (!seen[k]) { seen[k] = 1; console.info('[dw_execute] ' + k + ' via ' + how) } }
  function r2(n) { return Math.round(n * 100) / 100 }
  function dust(lvl, c0, c1, sc, x, y, z) {
    sc = Math.max(0.2, Math.min(4, Math.round(sc * 10) / 10))
    if (useJava) {
      try {
        var key = c0.join() + '|' + c1.join() + '|' + sc
        var o = opts[key]
        if (!o) o = opts[key] = new XJ.Trans(new XJ.V(c0[0], c0[1], c0[2]), new XJ.V(c1[0], c1[1], c1[2]), sc)
        lvl.sendParticles(o, x, y, z, 1, 0, 0, 0, 0); note('particles', 'sendParticles'); return
      } catch (e) { useJava = false; console.warn('[dw_execute] sendParticles failed, using commands: ' + e) }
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

  // ---- little vector helpers ----
  function add(a, b, k) { if (k == null) k = 1; return [a[0] + b[0] * k, a[1] + b[1] * k, a[2] + b[2] * k] }
  function sub(a, b) { return [a[0] - b[0], a[1] - b[1], a[2] - b[2]] }
  function len(a) { return Math.sqrt(a[0] * a[0] + a[1] * a[1] + a[2] * a[2]) }
  function unit(a) { var n = len(a) || 1; return [a[0] / n, a[1] / n, a[2] / n] }
  function bez(p0, p1, p2, p3, s) {
    var u = 1 - s, out = []
    for (var i = 0; i < 3; i++) out.push(u * u * u * p0[i] + 3 * u * u * s * p1[i] + 3 * u * s * s * p2[i] + s * s * s * p3[i])
    return out
  }
  function quatY(d) {                       // rotation taking +Y onto d, [x, y, z, w]
    var q = [d[2], 0, -d[0], 1 + d[1]]
    if (q[3] < 1e-4) q = [1, 0, 0, 0]
    var n = Math.sqrt(q[0] * q[0] + q[1] * q[1] + q[2] * q[2] + q[3] * q[3])
    return [q[0] / n, q[1] / n, q[2] / n, q[3] / n]
  }
  function qrot(q, v) {
    var x = q[0], y = q[1], z = q[2], w = q[3]
    var tx = 2 * (y * v[2] - z * v[1]), ty = 2 * (z * v[0] - x * v[2]), tz = 2 * (x * v[1] - y * v[0])
    return [v[0] + w * tx + (y * tz - z * ty), v[1] + w * ty + (z * tx - x * tz), v[2] + w * tz + (x * ty - y * tx)]
  }
  function f3(a) { return '[' + r2(a[0]) + 'f,' + r2(a[1]) + 'f,' + r2(a[2]) + 'f]' }
  function xform(q, r, l) {
    var tr = qrot(q, [-r, 0, -r])            // centre the block's x/z on the tendril's axis
    var qs = []
    for (var i = 0; i < 4; i++) qs.push(Math.round(q[i] * 10000) / 10000 + 'f')
    return '{left_rotation:[' + qs.join(',') + '],right_rotation:[0f,0f,0f,1f],translation:' + f3(tr) + ',scale:' + f3([2 * r, Math.max(0.001, l), 2 * r]) + '}'
  }

  function lethal(p, victim) {
    if (!victim.isAlive() || victim.isRemoved()) return
    try { victim.invulnerableTime = 0 } catch (e) {}
    var src = p.damageSources().playerAttack(p), amt = victim.getHealth() + victim.getAbsorptionAmount() + 1000
    // KubeJS exposes LivingEntity.hurt as attack(source, amount)
    if (typeof victim.attack === 'function') { victim.attack(src, amt); note('kill', 'attack') }
    else if (typeof victim.hurt === 'function') { victim.hurt(src, amt); note('kill', 'hurt') }
    else { victim.kill(); note('kill', 'kill()') }
  }

  function play(p, victim) {
    var lvl = victim.level, server = lvl.getServer(), dim = String(lvl.dimension)
    var tag = 'dw_xfx_' + (++seq), vid = String(victim.uuid)
    var xk = Math.max(1, Math.min(2.5, victim.getBbWidth() / 0.6))
    var feet = [victim.getX(), victim.getY(), victim.getZ()]
    var torso = [feet[0], feet[1] + victim.getBbHeight() * 0.62, feet[2]]
    var eye = [p.getX(), p.getEyeY(), p.getZ()]
    var look = unit(sub(torso, eye))
    var right = unit([-look[2], 0, look[0]])
    var hand = add(add(add(eye, look, 1.1), right, 0.35), [0, -0.35, 0])
    var fwd = unit([look[0], 0, look[2]])
    var base = add(add(feet, right, 1.35 * xk), fwd, 0.55 * xk)
    var d = unit(sub(torso, add(base, [0, 0.5 * xk, 0])))
    var P0 = base, P1 = add(base, [0, 1.4 * xk, 0]), P2 = add(torso, d, -0.55 * xk), P3 = add(add(torso, d, 1.05 * xk), [0, 0.35 * xk, 0])
    function path(s) { return bez(P0, P1, P2, P3, s) }
    var segs = []
    for (var i = 0; i < NSEG; i++) {
      var a = path(i / NSEG), b = path(Math.min(1, (i + 1.15) / NSEG))
      segs.push({ a: a, len: len(sub(b, a)), r: (0.05 + 0.24 * Math.pow(1 - i / NSEG, 0.9)) * xk, q: quatY(unit(sub(b, a))) })
    }
    function run(c) { server.runCommandSilent('execute in ' + dim + ' run ' + c) }
    function seg(i) { return '@e[type=block_display,tag=' + tag + '_' + i + ',limit=1]' }
    function at(t, fn) {
      server.scheduleInTicks(t, function () { try { fn() } catch (err) { console.error('[dw_execute] tick ' + t + ': ' + err) } })
    }
    function rnd(c) { return (Math.random() - 0.5) * c }

    try { victim.addEffect(new $Effect($MobEffects.MOVEMENT_SLOWDOWN, STAB + 2, 10)) } catch (e) {}

    // the beam (this tick and the next)
    function beam(first) {
      var dd = sub(torso, hand), n = Math.max(4, Math.floor(len(dd) / 0.15))
      for (var i = 0; i <= n; i++) {
        var f = i / n, q = add(hand, dd, f)
        dust(lvl, DARK, BLACK, 0.5 + 0.9 * f, q[0], q[1], q[2])
        if (i % 2 == 0) dust(lvl, HOT, VIOLET, 0.3 + 0.5 * f, q[0], q[1], q[2])
      }
      if (first) {
        for (var j = 0; j < 14; j++) dust(lvl, HOT, VIOLET, 1.1, torso[0] + rnd(0.7), torso[1] + rnd(0.8), torso[2] + rnd(0.7))
        sound(lvl, 'minecraft:block.respawn_anchor.deplete', torso, 0.8, 1.6)
        sound(lvl, 'minecraft:entity.enderman.teleport', torso, 0.6, 0.5)
      }
    }
    beam(true)
    at(1, function () { beam(false) })

    // the ground breaks; segments are summoned flat, then grow out one after another (clients smooth it)
    at(CRACK, function () {
      sound(lvl, 'minecraft:block.deepslate.break', base, 1.0, 0.5)
      for (var i = 0; i < segs.length; i++) {
        var g = segs[i]
        run('summon block_display ' + r2(g.a[0]) + ' ' + r2(g.a[1]) + ' ' + r2(g.a[2]) +
          ' {Tags:["dw_xfx","' + tag + '","' + tag + '_' + i + '"],block_state:{Name:"minecraft:crying_obsidian"},brightness:{sky:15,block:15},' +
          'view_range:0.6f,transformation:' + xform(g.q, g.r, 0) + '}')
      }
    })
    for (var t = CRACK; t <= STAB; t++) at(t, function () {
      for (var j = 0; j < 10; j++) {
        var an = Math.random() * Math.PI * 2, rr = (0.2 + Math.random() * 0.7) * xk
        dust(lvl, DARK, BLACK, 1.8, base[0] + rr * Math.cos(an), base[1] + 0.05, base[2] + rr * Math.sin(an))
      }
      motes(lvl, base[0], base[1] + 0.2, base[2], 4, 0.9)
    })
    function growSeg(i, l) {
      return function () { run('data merge entity ' + seg(i) + ' {start_interpolation:0,interpolation_duration:2,transformation:' + xform(segs[i].q, segs[i].r, l) + '}') }
    }
    for (var gi = 0; gi < NSEG; gi++) at(GROW + Math.floor(gi * (STAB - GROW) / NSEG), growSeg(gi, segs[gi].len))
    // violet glints running along it while it's out
    function glints(t) {
      return function () {
        var out = t < STAB ? (t - GROW + 1) / (STAB - GROW) : 1
        for (var j = 0; j < 5; j++) {
          var q = path(Math.random() * out)
          dust(lvl, VIOLET, DARK, 0.8, q[0] + rnd(0.24), q[1] + rnd(0.24), q[2] + rnd(0.24))
        }
      }
    }
    for (var tg = GROW; tg < SINK; tg++) at(tg, glints(tg))
    // the stab, and the kill
    at(STAB, function () {
      for (var j = 0; j < 16; j++) dust(lvl, HOT, VIOLET, 0.7 + Math.random() * 0.6, torso[0] + rnd(0.9), torso[1] + rnd(1), torso[2] + rnd(0.9))
      motes(lvl, torso[0], torso[1], torso[2], 16, 1.2)
      sound(lvl, 'minecraft:item.trident.hit', torso, 1.0, 0.5)
      sound(lvl, 'minecraft:entity.evoker_fangs.attack', torso, 0.9, 0.6)
      try { lethal(p, victim) } finally { delete executing[vid] }
    })
    for (var td = STAB + 1; td < HOLD; td++) at(td, function () {
      dust(lvl, DARK, BLACK, 1.4, torso[0] + rnd(0.4), torso[1] - Math.random() * 0.4, torso[2] + rnd(0.4))
    })
    // it sinks back, tip first, then it's gone
    for (var si = 0; si < NSEG; si++) at(HOLD + Math.floor((NSEG - 1 - si) * (SINK - HOLD - 2) / NSEG), growSeg(si, 0))
    at(SINK + 1, function () { run('kill @e[type=block_display,tag=' + tag + ']'); delete executing[vid] })
  }

  // true = handled (animation started, or this mob's tendril is already on the way); false = kill on the hit as usual
  var start = function (p, victim) {
    try {
      var vid = String(victim.uuid)
      if (executing[vid]) return true
      var lv = victim.level, pid = String(p.uuid), now = typeof lv.getTime === 'function' ? lv.getTime() : lv.getGameTime()
      if (nextFx[pid] && now < nextFx[pid]) return false
      nextFx[pid] = now + 20
      executing[vid] = true
      // start next tick, outside the damage event
      p.server.scheduleInTicks(1, function () {
        try { play(p, victim) } catch (err) {
          console.error('[dw_execute] animation failed, killing on the spot: ' + err)
          delete executing[vid]
          try { lethal(p, victim) } catch (e2) {}
        }
      })
      return true
    } catch (err) {
      console.error('[dw_execute] ' + err)
      return false
    }
  }

  // left behind if the server stopped mid-animation
  ServerEvents.loaded(function (event) { try { event.server.runCommandSilent('kill @e[type=block_display,tag=dw_xfx]') } catch (e) {} })
  return start
})()
