// Event Horizon - the Void Mantle (server only: kubejs/server_scripts/dw_void_mantle.js)
//
// The Hollow Merchant's top ware (100 sigils, dw_hollow_merchant.js). Six void tendrils grow from the wearer's back and a
// black hole crown floats over their head: a black core, a white-hot inner band, a violet outer band, seven spikes and
// a jet that flickers out of it. Energy pulses run along the tendrils; sprinting streams them back, sneaking folds them in.
// It unfurls over 1.5 s when switched on (or on joining).
//
// It is all server particles, so everyone within 32 blocks sees it with nothing installed.
// Player data: dw_mantle (owned), dw_mantle_on (showing). Toggle with /hollow mantle or the Event Horizon Menu.
// It hides while the wearer is invisible, a spectator, gliding, swimming, asleep or dead.

;(function () {

  var seen = {}
  function note(k, how) { if (!seen[k]) { seen[k] = 1; console.info('[dw_mantle] ' + k + ' via ' + how) } }
  var lastError = 0
  function guard(name, fn) {
    return function (a, b) {
      try { return fn(a, b) } catch (err) {
        var now = Date.now()
        if (now - lastError > 30000) { lastError = now; console.error('[dw_mantle] ' + name + ': ' + err) }
      }
    }
  }

  // ---------- the shapes (same maths as tools/mantle_fx.py, which renders the preview) ----------
  var BLACK = [0.02, 0.0, 0.04], DEEP = [0.10, 0.02, 0.20], VIOLET = [0.62, 0.22, 0.95], HOT = [1.0, 0.85, 1.0], RIM = [0.80, 0.40, 1.0]
  var KIND = { dust: [BLACK, BLACK], deep: [DEEP, BLACK], core: [BLACK, BLACK], glow: [VIOLET, DEEP], tip: [HOT, VIOLET],
    hot: [HOT, RIM], rim: [RIM, DEEP], pulse: [HOT, VIOLET], wisp: [DEEP, BLACK] }
  // side, root x, root y, rise, droop, reach (out), back, phase
  var TENDRILS = [[1, 0.07, 1.46, 1.00, 0.90, 1.20, 0.80, 0.0], [-1, 0.07, 1.46, 1.00, 0.90, 1.20, 0.80, 2.1],
    [1, 0.11, 1.30, 0.45, 0.85, 1.00, 1.10, 4.0], [-1, 0.11, 1.30, 0.45, 0.85, 1.00, 1.10, 0.9],
    [1, 0.13, 1.12, 0.05, 1.00, 0.70, 0.95, 3.0], [-1, 0.13, 1.12, 0.05, 1.00, 0.70, 0.95, 5.2]]
  var SEG = 16, CY = 2.45, TILT = 0.35, TAU = Math.PI * 2

  function tpoint(k, u, t, run, sneak) {
    var T = TENDRILS[k], side = T[0], rx = T[1], ry = T[2], rise = T[3], droop = T[4], reach = T[5], back = T[6], ph = T[7]
    reach *= 1 - 0.55 * run; back *= 1 + 1.1 * run; rise *= 1 - 0.7 * run; droop *= 1 - 0.5 * run
    if (sneak) { reach *= 0.75; rise *= 0.6 }
    var w = Math.sin((0.15 + 0.12 * run) * t - 3.4 * u + ph) * (0.20 + 0.10 * run) * u
    var curl = Math.max(0, u - 0.7) / 0.3 * (1 - run)
    var x = side * (rx + reach * u - 0.25 * curl * curl) + side * 0.30 * w * u
    var y = ry + rise * u - droop * u * u + w + 0.22 * curl * curl
    var z = -(0.17 + back * u) + 0.10 * Math.cos(0.10 * t + ph + 2.2 * u) * u
    if (sneak) { y -= 0.3; z -= 0.12 }
    return [x, y, z]
  }
  function tendril(out, k, t, grow, run, sneak) {
    var n = Math.max(1, Math.round(SEG * grow))
    for (var i = 1; i <= n; i++) {
      var u = i / SEG, p = tpoint(k, u, t, run, sneak), s = 1.5 - 1.0 * u
      out.push([p[0], p[1], p[2], i == n ? 'tip' : (i >= n - 2 ? 'glow' : 'dust'), s])
      if (u < 0.45) out.push([p[0] + TENDRILS[k][0] * 0.06, p[1] - 0.07, p[2] + 0.04, 'deep', s * 0.9])
    }
    var pu = (t / 50 + k * 0.29) % 1.6                       // an energy pulse runs out along it every 2.5 s
    if (pu <= grow) [[0, 'pulse', 1.1], [-0.05, 'glow', 0.9], [-0.10, 'glow', 0.6]].forEach(function (d) {
      if (pu + d[0] > 0 && pu + d[0] <= 1) { var q = tpoint(k, pu + d[0], t, run, sneak); out.push([q[0], q[1], q[2], d[1], d[2]]) }
    })
  }
  function crown(out, t, grow, sneak) {
    var cy = CY - (sneak ? 0.3 : 0), big = 1 + 2.5 * (1 - grow) * (1 - grow), g = Math.max(0.2, grow)
    out.push([0, cy + 0.04, 0, 'core', 3.6 * g])
    for (var j = 0; j < 6; j++) { var a = TAU * j / 6 + 0.3 * t; out.push([0.11 * Math.cos(a), cy + 0.066 * Math.sin(a), 0.11 * Math.sin(a), 'core', 1.8 * g]) }
    function disc(n, r, spin, kind, s) {
      for (var j = 0; j < n; j++) {
        var a = TAU * j / n + spin * t, x = r * big * Math.cos(a), z = r * big * Math.sin(a)
        out.push([x, cy + z * Math.sin(TILT) * 0.5, z * Math.cos(TILT), kind, s])
      }
    }
    disc(16, 0.25, 0.30, 'hot', 0.70)
    disc(22, 0.40, 0.14, 'rim', 0.80)
    if (grow < 1) return
    for (var m = 0; m < 7; m++) {
      var b = TAU * m / 7 - 0.04 * t
      out.push([0.42 * Math.cos(b), cy + 0.09, 0.42 * Math.sin(b), 'deep', 1.0])
      out.push([0.43 * Math.cos(b), cy + 0.19, 0.43 * Math.sin(b), 'deep', 0.8])
      out.push([0.44 * Math.cos(b), cy + 0.29, 0.44 * Math.sin(b), 'glow', 0.6])
    }
    var ph = t % 60                                          // the jet
    if (ph < 14) for (var h = 1; h < 7; h++) out.push([0, cy + 0.08 + 0.09 * h + 0.02 * ph, 0, h < 3 ? 'hot' : 'pulse', 0.55 - 0.05 * h])
  }
  function points(t, grow, run, sneak) {
    var out = []
    for (var k = 0; k < TENDRILS.length; k++) if (run > 0.2 || (k + t) % 2 == 0) tendril(out, k, t, grow, run, sneak)   // moving: every tick
    if (run > 0.2 || t % 2 == 0) crown(out, t, grow, sneak)
    return out
  }

  // ---------- sending particles: straight to the level (cheap), or by command if that is blocked ----------
  var J = null
  try {
    J = { Dust: Java.loadClass('net.minecraft.core.particles.DustParticleOptions'), Trans: Java.loadClass('net.minecraft.core.particles.DustColorTransitionOptions'),
      V: Java.loadClass('org.joml.Vector3f'), T: Java.loadClass('net.minecraft.core.particles.ParticleTypes') }
  } catch (e) { console.warn('[dw_mantle] particle classes hidden, using commands: ' + e) }
  var OPT = {}, useJava = !!J
  function opt(kind, s) {
    var key = kind + ':' + s
    if (OPT[key]) return OPT[key]
    var c = KIND[kind], o
    if (c[0] == c[1]) o = new J.Dust(new J.V(c[0][0], c[0][1], c[0][2]), s)
    else o = new J.Trans(new J.V(c[0][0], c[0][1], c[0][2]), new J.V(c[1][0], c[1][1], c[1][2]), s)
    return (OPT[key] = o)
  }
  function f3(n) { return (Math.round(n * 1000) / 1000).toString() }
  function cmdFor(kind, s, x, y, z) {
    var c = KIND[kind]
    var p = c[0] == c[1] ? 'minecraft:dust{color:[' + c[0].join(',') + '],scale:' + s + '}'
      : 'minecraft:dust_color_transition{from_color:[' + c[0].join(',') + '],to_color:[' + c[1].join(',') + '],scale:' + s + '}'
    return 'particle ' + p + ' ' + f3(x) + ' ' + f3(y) + ' ' + f3(z) + ' 0 0 0 0 1 normal'
  }
  function puff(level, server, dim, kind, s, x, y, z) {
    s = Math.max(0.2, Math.min(4, Math.round(s * 10) / 10))
    if (useJava) {
      try { level.sendParticles(opt(kind, s), x, y, z, 1, 0, 0, 0, 0); note('particles', 'level.sendParticles'); return }
      catch (e) { useJava = false; console.warn('[dw_mantle] sendParticles failed, using commands: ' + e) }
    }
    note('particles', 'commands')
    server.runCommandSilent('execute in ' + dim + ' run ' + cmdFor(kind, s, x, y, z))
  }
  function motes(level, server, dim, x, y, z) {
    if (useJava) { try { level.sendParticles(J.T.PORTAL, x, y, z, 3, 0, 0, 0, 0.6); return } catch (e) {} }
    server.runCommandSilent('execute in ' + dim + ' run particle minecraft:portal ' + f3(x) + ' ' + f3(y) + ' ' + f3(z) + ' 0 0 0 0.6 3 normal')
  }

  // ---------- every tick, for everyone wearing it ----------
  function hidden(p) {
    try { if (p.isSpectator() || p.isInvisible() || p.isFallFlying() || p.isSwimming() || p.isSleeping() || !p.isAlive()) return true } catch (e) {}
    return false
  }
  function yawOf(p) {
    try { var b = p.yBodyRot; if (b !== undefined && b !== null && !isNaN(b)) { note('yaw', 'yBodyRot'); return Number(b) } } catch (e) {}
    try { note('yaw', 'getYRot()'); return Number(p.getYRot()) } catch (e) {}
    note('yaw', 'p.yaw'); return Number(p.yaw)
  }
  function playersOf(server) {
    try { var l = server.players; if (l && l.size) return l } catch (e) {}
    return server.getPlayerList().getPlayers()
  }
  var STATE = {}, tick = 0
  ServerEvents.tick(guard('tick', function (event) {
    var server = event.server, list = playersOf(server)
    tick++
    var live = {}
    for (var i = 0; i < list.size(); i++) {
      var p = list.get(i), name = String(p.username), pd = p.persistentData
      if (!pd.getBoolean('dw_mantle') || !pd.getBoolean('dw_mantle_on')) continue
      live[name] = 1
      var st = STATE[name]
      var x0 = Number(p.x), y0 = Number(p.y), z0 = Number(p.z)
      if (!st) st = STATE[name] = { grow: 0, run: 0, lx: x0, lz: z0 }
      var vx = x0 - st.lx, vz = z0 - st.lz; st.lx = x0; st.lz = z0
      var sp = Math.sqrt(vx * vx + vz * vz)
      if (sp > 1.5) { vx = vz = sp = 0 }                    // teleported
      if (hidden(p)) { st.grow = 0; continue }               // unfurls again when it comes back
      st.grow = Math.min(1, st.grow + 1 / 30)
      st.run += (Math.max(0, Math.min(1, (sp - 0.08) / 0.17)) - st.run) * 0.25
      var sneak = false
      try { sneak = p.isCrouching() } catch (e) {}

      var r = yawOf(p) * Math.PI / 180, Fx = -Math.sin(r), Fz = Math.cos(r), Lx = Math.cos(r), Lz = Math.sin(r)
      var lead = st.run > 0.2 ? 1.5 : 0                       // spawn where they will be, so it keeps up when they run
      var bx = x0 + vx * lead, bz = z0 + vz * lead
      var level = p.level, dim = String(level.dimension)
      var pts = points(tick, st.grow, st.run, sneak)
      if (st.grow >= 1) for (var w = 0; w < 2; w++) {        // wisps peeling off the tendrils
        var q = tpoint(Math.floor(Math.random() * 6), 0.35 + Math.random() * 0.65, tick, st.run, sneak)
        pts.push([q[0], q[1], q[2], 'wisp', 0.5])
      }
      for (var j = 0; j < pts.length; j++) {
        var P = pts[j]
        puff(level, server, dim, P[3], P[4], bx + P[0] * Lx + P[2] * Fx, y0 + P[1], bz + P[0] * Lz + P[2] * Fz)
      }
      if (st.grow >= 1 && tick % 3 == 0) motes(level, server, dim, bx, y0 + CY - (sneak ? 0.3 : 0) + 0.04, bz)
    }
    for (var n in STATE) if (!live[n]) delete STATE[n]        // switched off or left: unfurls fresh next time
  }))
})()
