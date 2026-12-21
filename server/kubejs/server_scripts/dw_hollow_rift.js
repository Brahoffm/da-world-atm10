// Da World Inc. - the Hollow Rift (server only: kubejs/server_scripts/dw_hollow_rift.js)
//
// A void gate on a ledge past the spawn island's west edge leads to the Hollow (dimension dwquests:the_hollow, from the
// HollowRift datapack), where the Unmade - Cataclysm's Ender Guardian, re-themed - waits on a floating arena.
//
//   Walk into either gate's swirl to cross.          Fall off the arena: you land back on the arrival platform.
//   Step onto the arena: the Unmade wakes after 10 s; its health grows with every player in the arena.
//   Kill it: everyone who fought gets 6 Hollow Sigils. 10 s later everyone is sent home and the arena rebuilds itself.
//   Each player claims the sigils once a week (resets Monday 00:00, server time). You can still help others after that.
//
// Admins (permission 2): /hollowrift status | reset | unclaim [player]
// Builds: /function dwrift:build_ledge (island) and /function dwrift:build_arena (the Hollow) - see make_rift_pack.py.

;(function () {

  var seen = {}
  function note(k, how) { if (!seen[k]) { seen[k] = 1; console.info('[dw_rift] ' + k + ' via ' + how) } }
  var lastError = 0
  function guard(name, fn) {
    return function (a, b) {
      try { return fn(a, b) } catch (err) {
        var now = Date.now()
        if (now - lastError > 30000) { lastError = now; console.error('[dw_rift] ' + name + ': ' + err) }
      }
    }
  }
  function tell(server, name, parts) { server.runCommandSilent('tellraw ' + name + ' ' + JSON.stringify(parts)) }
  function title(server, name, kind, text, color) { server.runCommandSilent('title ' + name + ' ' + kind + ' ' + JSON.stringify({ text: text, color: color })) }
  function sound(server, name, id, pitch) { server.runCommandSilent('execute at ' + name + ' run playsound ' + id + ' player ' + name + ' ~ ~ ~ 1 ' + (pitch || 1)) }

  // ---------- where things are (from make_rift_pack.py, rift_coords.json) ----------
  var DIM = 'dwquests:the_hollow'
  var ISLAND = { plane: -82, front: -81, rows: { 187: [37, 37], 188: [35, 39], 189: [34, 40], 190: [34, 40], 191: [34, 40], 192: [34, 40], 193: [34, 40], 194: [35, 39] },
    centre: [-81.5, 191.41, 37.5], back: [-74.5, 186, 37.5, -90] }
  var HOLLOW = { plane: -41, front: -40, rows: { 66: [0, 0], 67: [-1, 1], 68: [-2, 2], 69: [-1, 1], 70: [-1, 1] },
    centre: [0.5, 68.77, -40.5], arrive: [0.5, 65, -34.5, 0] }
  var ARENA_Y = 64, ARENA_R = 20.5, REWARD = 6, HOME_AFTER = 200

  // ---------- particles (straight to the level; commands if that is blocked) ----------
  var J = null
  try {
    J = { Dust: Java.loadClass('net.minecraft.core.particles.DustParticleOptions'), Trans: Java.loadClass('net.minecraft.core.particles.DustColorTransitionOptions'),
      V: Java.loadClass('org.joml.Vector3f'), T: Java.loadClass('net.minecraft.core.particles.ParticleTypes') }
  } catch (e) { console.warn('[dw_rift] particle classes hidden, using commands: ' + e) }
  var OPT = {}, useJava = !!J
  function q(n) { return Math.round(n * 100) / 100 }
  function dust(level, server, dim, c0, c1, s, x, y, z) {
    s = Math.max(0.2, Math.min(4, Math.round(s * 10) / 10))
    c0 = [q(c0[0]), q(c0[1]), q(c0[2])]; c1 = [q(c1[0]), q(c1[1]), q(c1[2])]
    if (useJava) {
      try {
        var key = c0.join() + '|' + c1.join() + '|' + s, o = OPT[key]
        if (!o) o = OPT[key] = c0.join() == c1.join() ? new J.Dust(new J.V(c0[0], c0[1], c0[2]), s)
          : new J.Trans(new J.V(c0[0], c0[1], c0[2]), new J.V(c1[0], c1[1], c1[2]), s)
        level.sendParticles(o, x, y, z, 1, 0, 0, 0, 0); note('particles', 'level.sendParticles'); return
      } catch (e) { useJava = false; console.warn('[dw_rift] sendParticles failed, using commands: ' + e) }
    }
    var p = c0.join() == c1.join() ? 'minecraft:dust{color:[' + c0.join(',') + '],scale:' + s + '}'
      : 'minecraft:dust_color_transition{from_color:[' + c0.join(',') + '],to_color:[' + c1.join(',') + '],scale:' + s + '}'
    server.runCommandSilent('execute in ' + dim + ' run particle ' + p + ' ' + q(x) + ' ' + q(y) + ' ' + q(z) + ' 0 0 0 0 1 normal')
  }
  function motes(level, server, dim, x, y, z, n, speed) {
    if (useJava) { try { level.sendParticles(J.T.PORTAL, x, y, z, n, 0, 0, 0, speed); return } catch (e) {} }
    server.runCommandSilent('execute in ' + dim + ' run particle minecraft:portal ' + q(x) + ' ' + q(y) + ' ' + q(z) + ' 0 0 0 ' + speed + ' ' + n + ' normal')
  }

  // the swirl in a gate (same design as tools/rift_fx.py): across = the gate's facing axis, (u, v) its plane
  var TAU = Math.PI * 2
  function swirl(level, server, dim, g, t, axis, R) {
    var side = t % 2 == 0 ? 0.18 : -0.18, c = g.centre
    function at(across, u, v) {                                   // u = up, v = sideways along the ring
      return axis == 'x' ? [c[0] + across, c[1] + u, c[2] + v] : [c[0] + v, c[1] + u, c[2] + across]
    }
    function put(across, u, v, c0, c1, s) { var p = at(across, u, v); dust(level, server, dim, c0, c1, s, p[0], p[1], p[2]) }
    var k = R / 3.8
    for (var arm = 0; arm < 3; arm++) for (var i = 0; i < 14; i++) {
      var s = (i + 1) / 14, r = (0.35 + 3.45 * s) * k, a = arm * TAU / 3 + 2.6 * s - 0.09 * t
      var col = [1.0 - 0.38 * s, 0.80 - 0.60 * s, 1.0 - 0.05 * s]
      put(side, r * Math.sin(a), r * Math.cos(a), col, [0.30, 0.05, 0.55], (1.7 - 0.8 * s) * Math.max(0.7, k))
    }
    for (var h = 0; h < 6; h++) {
      var ha = Math.random() * TAU, hr = R * Math.sqrt(Math.random())
      put(side * 1.3, hr * Math.sin(ha), hr * Math.cos(ha), [0.32, 0.08, 0.55], [0.10, 0.0, 0.20], 2.6 * Math.max(0.7, k))
    }
    for (var j = 0; j < 8; j++) {
      var ra = j * TAU / 8 + 0.2 * t
      put(side, 0.6 * k * Math.sin(ra), 0.6 * k * Math.cos(ra), [1.0, 0.9, 1.0], [0.7, 0.3, 1.0], 1.2)
    }
    if (t % 2 == 0) motes(level, server, dim, c[0], c[1], c[2], 5, 1.3 * k)
    if (t % 3 == 0) for (var m = 0; m < 6; m++) {
      var sa = Math.random() * TAU
      put(side, (R + 0.25) * Math.sin(sa), (R + 0.25) * Math.cos(sa), [0.85, 0.45, 1.0], [0.35, 0.05, 0.60], 1.0)
    }
  }

  // ---------- helpers ----------
  function playersOf(server) {
    try { var l = server.players; if (l && l.size) return l } catch (e) {}
    return server.getPlayerList().getPlayers()
  }
  function dimOf(p) { return String(p.level.dimension) }
  function weekNow() {
    var d = new Date(), day = Math.floor((d.getTime() - d.getTimezoneOffset() * 60000) / 86400000)
    return Math.floor((day + 3) / 7)                      // 1 Jan 1970 was a Thursday: +3 starts each week on Monday
  }
  function claimed(p) { return p.persistentData.getInt('dw_rift_week') == weekNow() }
  function inArena(p) {
    var x = Number(p.x) - 0.5, z = Number(p.z) - 0.5, y = Number(p.y)
    return dimOf(p) == DIM && Math.sqrt(x * x + z * z) <= ARENA_R && y >= ARENA_Y && y < ARENA_Y + 30
  }
  function inGate(g, bx, by, bz, axis) {
    var plane = axis == 'x' ? bx : bz, along = axis == 'x' ? bz : bx
    if (plane != g.plane && plane != g.front) return false
    for (var dy = 0; dy < 3; dy++) {
      var r = g.rows[by + dy]
      if (r && along >= r[0] && along <= r[1]) return true
    }
    return false
  }
  function bossCount(server) {                               // NaN when the server won't say: treated as "still there"
    return Number(server.runCommandSilent('execute in ' + DIM + ' if entity @e[tag=dw_rift_boss]'))
  }

  // ---------- crossing ----------
  var COOL = {}, tick = 0
  function toHollow(server, p) {
    var n = p.username, a = HOLLOW.arrive
    server.runCommandSilent('execute in ' + DIM + ' run tp ' + n + ' ' + a[0] + ' ' + a[1] + ' ' + a[2] + ' ' + a[3] + ' 0')
    server.runCommandSilent('effect give ' + n + ' darkness 2 0 true')
    server.runCommandSilent('effect give ' + n + ' slow_falling 3 0 true')
    title(server, n, 'title', 'The Hollow', 'dark_purple')
    title(server, n, 'subtitle', claimed(p) ? 'You have taken its sigils this week' : 'Something unmade waits ahead', 'light_purple')
    sound(server, n, 'minecraft:block.portal.travel', 0.6)
  }
  function toIsland(server, name) {
    var b = ISLAND.back
    server.runCommandSilent('execute in minecraft:overworld run tp ' + name + ' ' + b[0] + ' ' + b[1] + ' ' + b[2] + ' ' + b[3] + ' 0')
    server.runCommandSilent('effect give ' + name + ' slow_falling 3 0 true')
    sound(server, name, 'minecraft:entity.enderman.teleport', 0.7)
  }

  // ---------- the fight ----------
  var S = { state: 'idle', wakeAt: 0, lootUntil: 0, empty: 0, fighters: {} }
  var BOSS_NAME = '{"text":"The Unmade","color":"dark_purple","bold":true}'

  function hollowPlayers(server) {
    var out = [], l = playersOf(server)
    for (var i = 0; i < l.size(); i++) { var p = l.get(i); if (dimOf(p) == DIM) out.push(p) }
    return out
  }
  function wake(server, ps) {
    S.state = 'waking'; S.wakeAt = tick + 200; S.fighters = {}
    ps.forEach(function (p) {
      title(server, p.username, 'title', 'The Unmade stirs', 'dark_purple')
      title(server, p.username, 'subtitle', 'It wakes in 10 seconds', 'light_purple')
      sound(server, p.username, 'minecraft:entity.warden.emerge', 0.6)
    })
  }
  function summonBoss(server, ps) {
    var n = 0; ps.forEach(function (p) { if (inArena(p)) n++ })
    n = Math.max(1, n)
    var B = 'execute in ' + DIM + ' as @e[tag=dw_rift_boss,limit=1] run '
    server.runCommandSilent('execute in ' + DIM + ' run kill @e[tag=dw_rift_boss]')
    server.runCommandSilent('execute in ' + DIM + ' run summon cataclysm:ender_guardian 0.5 ' + (ARENA_Y + 1) + ' 0.5 {Tags:["dw_rift_boss"],PersistenceRequired:1b,' +
      'DeathLootTable:"minecraft:empty",CustomName:\'' + BOSS_NAME + '\',CustomNameVisible:1b,Rotation:[180f,0f]}')
    if (n > 1) {                                              // +50% health for each extra player in the arena
      server.runCommandSilent(B + 'attribute @s minecraft:generic.max_health modifier add dwrift:party ' + (0.5 * (n - 1)) + ' add_multiplied_base')
      server.runCommandSilent(B + 'data merge entity @s {Health:100000f}')
    }
    console.info('[dw_rift] the Unmade woke for ' + n + ' player(s), present: ' + bossCount(server))
    S.state = 'fight'; S.empty = 0; S.since = tick
    ps.forEach(function (p) {
      title(server, p.username, 'title', 'THE UNMADE', 'dark_purple')
      title(server, p.username, 'subtitle', n > 1 ? 'Stronger for each of you (' + n + ')' : 'Alone, then', 'light_purple')
      sound(server, p.username, 'minecraft:entity.wither.spawn', 0.5)
    })
  }

  function bossDied(server) {
    S.state = 'loot'; S.lootUntil = tick + HOME_AFTER
    var week = weekNow(), paid = []
    hollowPlayers(server).forEach(function (p) { if (inArena(p)) S.fighters[p.username] = 1 })
    var l = playersOf(server)
    for (var i = 0; i < l.size(); i++) {
      var p = l.get(i), n = p.username
      if (!S.fighters[n]) continue
      if (claimed(p)) { tell(server, n, [{ text: 'You have already taken the Hollow\'s sigils this week. They return on Monday.', color: 'gray' }]); continue }
      p.persistentData.putInt('dw_rift_week', week)
      p.persistentData.putInt('dw_sigils', p.persistentData.getInt('dw_sigils') + REWARD)
      paid.push(n)
      tell(server, n, [{ text: 'The Unmade is undone. ', color: 'dark_purple' }, { text: '+' + REWARD + ' Hollow Sigils', color: 'gold' },
        { text: ' (' + p.persistentData.getInt('dw_sigils') + ' now).', color: 'gray' }])
    }
    hollowPlayers(server).forEach(function (p) {
      title(server, p.username, 'title', 'UNMADE', 'dark_purple')
      title(server, p.username, 'subtitle', paid.indexOf(p.username) >= 0 ? '+' + REWARD + ' Hollow Sigils' : 'The Hollow is quiet again', 'gold')
      sound(server, p.username, 'minecraft:ui.toast.challenge_complete', 1)
    })
    console.info('[dw_rift] the Unmade was killed; sigils for: ' + paid.join(', '))
  }
  function closeHollow(server) {
    hollowPlayers(server).forEach(function (p) {
      toIsland(server, p.username)
      title(server, p.username, 'title', 'The Hollow lets you go', 'light_purple')
    })
    resetArena(server)
  }
  function resetArena(server) {
    server.runCommandSilent('execute in ' + DIM + ' run kill @e[tag=dw_rift_boss]')
    server.runCommandSilent('function dwrift:reset_arena')
    S.state = 'idle'; S.fighters = {}; S.empty = 0
  }

  EntityEvents.death(function (event) {
    guard('death', function () {
      var e = event.entity
      if (e && e.tags && e.tags.contains('dw_rift_boss') && S.state == 'fight') bossDied(e.server)
    })()
  })

  // ---------- every tick ----------
  ServerEvents.tick(guard('tick', function (event) {
    var server = event.server
    tick++
    var l = playersOf(server), islandLv = null, hollowLv = null
    for (var i = 0; i < l.size(); i++) {
      var p = l.get(i), name = String(p.username), d = dimOf(p)
      var x = Number(p.x), y = Number(p.y), z = Number(p.z), bx = Math.floor(x), by = Math.floor(y), bz = Math.floor(z)
      if (d == 'minecraft:overworld') {
        var dx = x - ISLAND.centre[0], dz = z - ISLAND.centre[2]
        if (dx * dx + dz * dz < 48 * 48 && Math.abs(y - ISLAND.centre[1]) < 40) islandLv = p.level
        if ((COOL[name] || 0) < tick && !p.isSpectator() && inGate(ISLAND, bx, by, bz, 'x')) { COOL[name] = tick + 60; toHollow(server, p) }
      } else if (d == DIM) {
        hollowLv = p.level
        if ((COOL[name] || 0) < tick && !p.isSpectator() && inGate(HOLLOW, bx, by, bz, 'z')) { COOL[name] = tick + 60; toIsland(server, name); continue }
        if (y < ARENA_Y - 30) {                                 // fell into the void: back to the arrival platform
          var a = HOLLOW.arrive
          server.runCommandSilent('tp ' + name + ' ' + a[0] + ' ' + a[1] + ' ' + a[2] + ' ' + a[3] + ' 0')
          server.runCommandSilent('effect give ' + name + ' slow_falling 3 0 true')
          title(server, name, 'actionbar', 'The void spits you back out.', 'light_purple')
        }
      }
    }
    if (islandLv) swirl(islandLv, server, 'minecraft:overworld', ISLAND, tick, 'x', 3.8)
    if (hollowLv) swirl(hollowLv, server, DIM, HOLLOW, tick, 'z', 2.3)

    if (tick % 10 != 0) return
    var ps = hollowPlayers(server)
    if (S.state == 'idle') {
      var eligible = ps.filter(function (p) { return inArena(p) && !p.isSpectator() && !p.isCreative() && !claimed(p) })
      if (eligible.length) wake(server, ps)
      else ps.forEach(function (p) {
        if (inArena(p) && claimed(p)) title(server, p.username, 'actionbar', 'The Unmade sleeps. Your sigils return on Monday.', 'gray')
      })
    } else if (S.state == 'waking') {
      var left = Math.ceil((S.wakeAt - tick) / 20)
      ps.forEach(function (p) { title(server, p.username, 'actionbar', 'The Unmade wakes in ' + left + '...', 'dark_purple') })
      if (hollowLv) motes(hollowLv, server, DIM, 0.5, ARENA_Y + 2, 0.5, 20, 2.5)
      if (!ps.length) S.state = 'idle'
      else if (tick >= S.wakeAt) summonBoss(server, ps)
    } else if (S.state == 'fight') {
      ps.forEach(function (p) { if (inArena(p)) S.fighters[p.username] = 1 })
      // knocked off the arena: back to its heart
      server.runCommandSilent('execute in ' + DIM + ' as @e[tag=dw_rift_boss] at @s unless entity @s[y=' + (ARENA_Y - 10) + ',dy=300] run tp @s 0.5 ' + (ARENA_Y + 1) + ' 0.5')
      if (!ps.length) { if (++S.empty >= 120) { console.info('[dw_rift] arena empty for a minute: the Unmade sleeps again'); resetArena(server) } }
      else S.empty = 0
      if (tick % 100 == 0 && tick - S.since > 100 && bossCount(server) === 0 && S.state == 'fight') {
        console.warn('[dw_rift] the Unmade is gone without dying: back to sleep')
        server.runCommandSilent('execute in ' + DIM + ' run tp @a[x=-40,y=0,z=-60,dx=80,dy=200,dz=100] ' + HOLLOW.arrive.join(' ') + ' 0')
        resetArena(server)
      }
    } else if (S.state == 'loot') {
      var secs = Math.ceil((S.lootUntil - tick) / 20)
      ps.forEach(function (p) { title(server, p.username, 'actionbar', 'The Hollow closes in ' + secs + 's', 'light_purple') })
      if (tick >= S.lootUntil) closeHollow(server)
    }
  }))

  // the Hollow can't be broken or built on (admins in creative can)
  function protect(event) {
    var p = null
    try { p = event.player } catch (e) {}
    if (!p) try { p = event.entity; if (!p || !p.isPlayer()) return } catch (e) { return }
    if (!p || String(event.level.dimension) != DIM) return
    if (p.isCreative() && p.hasPermissions(2)) return
    event.cancel()
  }
  BlockEvents.broken(protect)
  BlockEvents.placed(protect)
  // ---------- /hollowrift (admins) ----------
  ServerEvents.commandRegistry(function (event) {
    var Commands = event.commands, Arguments = event.arguments
    function run(fn) { return function (ctx) { try { return fn(ctx) || 1 } catch (err) { console.error('[dw_rift] command: ' + err); return 0 } } }
    event.register(Commands.literal('hollowrift').requires(function (src) { return src.hasPermission(2) })
      .then(Commands.literal('status').executes(run(function (ctx) {
        var s = ctx.source.server, p = ctx.source.player
        var msg = 'Hollow Rift: ' + S.state + ', ' + hollowPlayers(s).length + ' player(s) in the Hollow, week ' + weekNow() + '.'
        if (p) msg += ' You ' + (claimed(p) ? 'have' : 'have not') + ' claimed this week.'
        if (p) tell(s, p.username, [{ text: msg, color: 'light_purple' }]); else console.info(msg)
      })))
      .then(Commands.literal('reset').executes(run(function (ctx) {
        var s = ctx.source.server; resetArena(s)
        if (ctx.source.player) tell(s, ctx.source.player.username, [{ text: 'The Hollow is reset and the Unmade sleeps.', color: 'light_purple' }])
      })))
      .then(Commands.literal('unclaim').executes(run(function (ctx) {          // let yourself claim again (testing)
        var p = ctx.source.player; if (!p) return 1
        p.persistentData.putInt('dw_rift_week', 0)
        tell(ctx.source.server, p.username, [{ text: 'You can claim the Hollow\'s sigils again this week.', color: 'light_purple' }])
      }))))
  })
})()
