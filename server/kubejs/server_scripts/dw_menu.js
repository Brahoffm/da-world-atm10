// Da World Inc. - the Da World Menu (server only: kubejs/server_scripts/dw_menu.js)
//
// Players open it with  /dw , the ; key, or the gold "Da World Menu" button in the Esc menu
// (the key and the button come with the player pack, v1.3 or later). It works for everyone through /dw.
//
//   Travel  - spawn, the four hubs, the Vault, your home and a random spot in the wild (3 second warm-up, 30 second cooldown)
//   Server  - rules, what's new, where the Hollow Merchant is today, the quest villagers
//   You     - Hollow skill points waiting to be placed, Hollow Sigils
//
// The themed background is the glyph \uE103 in the font dwquests:hollow_gui (player pack). Without the pack
// the window keeps the plain chest look. Edit RULES and NEWS below to change what players read.

;(function () {

  // KubeJS on this server hides some of Minecraft's own player methods (getUUID, closeContainer), so every player call goes
  // through these: the KubeJS form first, then the Minecraft one. The first working form is logged once.
  var dwSeen = {}
  function dwNote(k, how) { if (!dwSeen[k]) { dwSeen[k] = 1; console.info('[dw_menu] ' + k + ' via ' + how) } }
  function uuidOf(p) {
    try { var u = p.uuid; if (u) { dwNote('uuid', 'p.uuid'); return u } } catch (e) {}
    dwNote('uuid', 'p.getUUID()'); return p.getUUID()
  }
  function invOf(p) {
    try { var i = p.inventory; if (i && i.getContainerSize) { dwNote('inventory', 'p.inventory'); return i } } catch (e) {}
    dwNote('inventory', 'p.getInventory()'); return p.getInventory()
  }
  function closeGui(p) {
    try { p.closeMenu(); dwNote('close', 'p.closeMenu()'); return } catch (e) {}
    try { p.closeContainer(); dwNote('close', 'p.closeContainer()'); return } catch (e) {}
    try { p.doCloseContainer(); dwNote('close', 'p.doCloseContainer()') } catch (e) { console.warn('[dw_menu] no way to close a window: ' + e) }
  }
  var RULES = [
    'Be kind. Everyone is here to have fun.',
    'No griefing, stealing or killing other players\' pets.',
    'No lag machines. Keep big farms chunk-friendly.',
    'Claim your base with the map (M) so it stays safe.',
    'Ask before building right next to someone.'
  ]
  var NEWS = [
    'The Da World Menu: press ; or type /dw.',
    'The Hollow Merchant has his own window now.',
    'Spawn has four new hubs: Frost, Mushroom, End, Nether.',
    'Player pack v1.3: new title and loading screens.',
    'The Vault: personal banks and faction vaults, north-east of spawn.'
  ]
  var PACK_URL = 'https://github.com/Brahoffm/da-world-atm10/releases/latest'
  var WARMUP_TICKS = 60, COOLDOWN_MS = 30000

  var $RL = Java.loadClass('net.minecraft.resources.ResourceLocation')
  var GUI_FONT = $RL.parse('dwquests:hollow_gui')
  var BG = '\uE103'

  // [name, icon, colour, x, z from world spawn, yaw, lines]; hubs match SPOTS order in dw_hollow_merchant.js
  var PLACES = [
    ['Spawn', 'minecraft:compass', 'gold', 0, 0, 180, ['The main dome, with the portal to the wild.']],
    ['Frost Hub', 'minecraft:snowball', 'aqua', 0, -29, 180, ['The north dome. Ice and snow.']],
    ['Mushroom Hub', 'minecraft:red_mushroom', 'red', 29, 0, -90, ['The east dome. Giant mushrooms.']],
    ['End Hub', 'minecraft:chorus_fruit', 'lightPurple', 0, 29, 0, ['The south dome. End stone and chorus.']],
    ['Nether Hub', 'minecraft:blaze_powder', 'gold', -29, 0, 90, ['The west dome. Nylium and a lava pool.']]
  ]
  var HUBS = ['Frost', 'Mushroom', 'End', 'Nether']
  var VAULT = ['The Vault', 'minecraft:gold_ingot', 'gold', 26, -26, -135, ['The bank, north-east of spawn.', 'Your personal bank and your faction\'s vault.']]

  var lastError = 0
  function guard(name, fn) {
    return function (a, b) {
      try { return fn(a, b) } catch (err) {
        var now = Date.now()
        if (now - lastError > 60000) { lastError = now; console.error('[dw_menu] ' + name + ': ' + err) }
      }
    }
  }
  function tell(server, name, parts) { server.runCommandSilent('tellraw ' + name + ' ' + JSON.stringify(parts)) }
  function line(text, color) { var c = Text.literal(String(text)); if (color) c = c[color](); return c.italic(false) }
  function icon(id, count, name, color, lore) {
    var s = Item.of(id, Math.max(1, Math.min(64, count || 1)))
    s = s.withCustomName(line(name, color || 'aqua'))
    if (lore && lore.length) s = s.withLore(lore.map(function (l) { return typeof l == 'string' ? line(l, 'gray') : line(l[0], l[1]) }))
    return s
  }
  function button(gui, x, y, stack, onClick) {
    gui.slot(x, y, function (slot) {
      slot.item = stack
      if (onClick) {
        var cb = guard('click', function () { onClick() })
        slot.leftClicked = cb; slot.rightClicked = cb; slot.shiftLeftClicked = cb
      }
    })
  }
  function later(server, ticks, fn) { server.scheduleInTicks(ticks, guard('later', function () { fn() })) }
  function sound(server, p, id) { server.runCommandSilent('execute at ' + p.username + ' run playsound ' + id + ' player ' + p.username) }

  // ---------- the Hollow Merchant's whereabouts (same maths as dw_hollow_merchant.js) ----------
  function rng(seed) {
    var s = (seed * 2654435761) % 4294967296
    return function () { s = (s * 1664525 + 1013904223) % 4294967296; return s / 4294967296 }
  }
  function merchantHub(server) {
    var d = server.persistentData
    if (!d.getBoolean('dw_hollow_here')) return -1
    return Math.floor(rng(d.getInt('dw_hollow_visit') + 7)() * HUBS.length)
  }

  // ---------- teleports ----------
  function findStand(level, x, y, z) {
    for (var r = 0; r <= 2; r++) for (var dx = -r; dx <= r; dx++) for (var dz = -r; dz <= r; dz++) {
      for (var dy = 3; dy >= -3; dy--) {
        var gy = y + dy
        var ground = level.getBlock(x + dx, gy - 1, z + dz), feet = level.getBlock(x + dx, gy, z + dz), head = level.getBlock(x + dx, gy + 1, z + dz)
        if (ground.id != 'minecraft:air' && ground.blockState.isSolid() && feet.id == 'minecraft:air' && head.id == 'minecraft:air')
          return [x + dx, gy, z + dz]
      }
    }
    return [x, y, z]
  }
  function cooldownLeft(p) { return Math.max(0, p.persistentData.getLong('dw_tp_ready') - Date.now()) }
  // warm up for 3 seconds standing still, then run go(); cancelled if the player moves or logs out
  function warmup(p, label, go) {
    var server = p.server, left = cooldownLeft(p)
    if (left > 0) { tell(server, p.username, [{ text: 'You can travel again in ' + Math.ceil(left / 1000) + 's.', color: 'red' }]); return }
    closeGui(p)
    var x0 = p.x, y0 = p.y, z0 = p.z, name = p.username
    server.runCommandSilent('title ' + name + ' actionbar ' + JSON.stringify({ text: 'Travelling to ' + label + '... hold still', color: 'aqua' }))
    sound(server, p, 'minecraft:block.portal.trigger')
    later(server, WARMUP_TICKS, function () {
      var q = p                                          // the same player object; server.getPlayer(name) finds nobody here
      try { if (q.isRemoved() || q.hasDisconnected()) return } catch (e) {}
      if (Math.abs(q.x - x0) > 1 || Math.abs(q.y - y0) > 1 || Math.abs(q.z - z0) > 1) {
        server.runCommandSilent('title ' + name + ' actionbar ' + JSON.stringify({ text: 'Travel cancelled: you moved.', color: 'red' }))
        return
      }
      q.persistentData.putLong('dw_tp_ready', Date.now() + COOLDOWN_MS)
      dwNote('travel', 'warm-up finished')
      go(q)
    })
  }
  function travelTo(p, place) {
    warmup(p, place[0], function (q) {
      var server = q.server, level = server.getOverworld(), sp = level.getSharedSpawnPos()
      var pos = findStand(level, sp.x + place[3], sp.y, sp.z + place[4])
      server.runCommandSilent('execute in minecraft:overworld run tp ' + q.username + ' ' + (pos[0] + 0.5) + ' ' + pos[1] + ' ' + (pos[2] + 0.5) + ' ' + place[5] + ' 0')
      sound(server, q, 'minecraft:entity.enderman.teleport')
    })
  }

  // ---------- the window ----------
  function title() {
    return Text.join(Text.literal('\uF801' + BG + '\uF802').font(GUI_FONT).white(), Text.literal('Da World Menu').aqua())
  }

  function openMenu(p) {
    var server = p.server, cd = cooldownLeft(p), mh = merchantHub(server)
    var travelNote = cd > 0 ? ['Ready again in ' + Math.ceil(cd / 1000) + 's.', 'red'] : ['Click to travel (hold still 3s).', 'green']

    p.openChestGUI(title(), 6, function (gui) {
      gui.playerSlots = false

      PLACES.forEach(function (pl, i) {
        var lore = pl[6].slice()
        if (i > 0 && mh == i - 1) lore.push(['The Hollow Merchant waits here today.', 'darkPurple'])
        lore.push(''); lore.push(travelNote)
        button(gui, 1 + i, 1, icon(pl[1], 1, pl[0], pl[2], lore), function () { travelTo(p, pl) })
      })
      button(gui, 6, 1, icon('minecraft:oak_door', 1, 'Home', 'yellow', ['Your /home spot.', '', ['Click to go home.', 'green']]), function () {
        closeGui(p); p.runCommand('home')
      })
      button(gui, 7, 1, icon('minecraft:ender_pearl', 1, 'The Wild', 'green', ['A random spot within 500 blocks of spawn,', 'same as the portal in the main dome.', '', travelNote]), function () {
        warmup(p, 'the wild', function (q) { server.runCommandSilent('execute as ' + q.username + ' at ' + q.username + ' run function spawnhub:enter') })
      })

      button(gui, 8, 1, icon(VAULT[1], 1, VAULT[0], VAULT[2], VAULT[6].concat(['', travelNote])), function () { travelTo(p, VAULT) })

      button(gui, 1, 3, icon('minecraft:writable_book', 1, 'Server Rules', 'gold', RULES.map(function (r, i) { return (i + 1) + '. ' + r })))
      button(gui, 2, 3, icon('minecraft:paper', 1, 'What\'s New', 'yellow', NEWS.map(function (n) { return '- ' + n })))
      var merchLore = mh >= 0
        ? ['He waits in the ' + HUBS[mh] + ' hub today.', 'Right-click him to trade.', '', ['Click to travel there.', 'green']]
        : ['He is not here today.', 'He visits every other day.', ['Type /hollow for your sigils.', 'darkGray']]
      button(gui, 3, 3, icon('minecraft:ender_eye', 1, 'The Hollow Merchant', 'lightPurple', merchLore), mh >= 0 ? function () { travelTo(p, PLACES[mh + 1]) } : null)
      button(gui, 4, 3, icon('minecraft:emerald', 1, 'Quest Villagers', 'green', [
        'Give an unemployed villager a workstation:', ['  Engineer - Create Depot', 'gray'], ['  Network Tech - AE2 Inscriber', 'gray'],
        ['  Technician - Mekanism Metallurgic Infuser', 'gray'], '', 'Each offers new quests every day:', '5 easy, 5 medium, 5 hard, 1 legendary.']))

      var pts = p.persistentData.getInt('dw_hollow_points'), sig = p.persistentData.getInt('dw_sigils')
      button(gui, 6, 3, icon('minecraft:experience_bottle', Math.max(1, pts), 'Skill Trees', 'green', [
        'Press K to open your skill trees.', pts > 0 ? [pts + ' Hollow skill point' + (pts > 1 ? 's' : '') + ' waiting.', 'gold'] : ['No Hollow skill points waiting.', 'darkGray'],
        pts > 0 ? ['Right-click the Hollow Merchant to place them.', 'aqua'] : '']))
      button(gui, 7, 3, icon('dwquests:hollow_mark', Math.max(1, sig), 'Hollow Sigils: ' + sig, 'gold', ['Earned from the Hollow Merchant.', 'Spend them on his wares.']))
      var hasMantle = p.persistentData.getBoolean('dw_mantle'), mantleOn = p.persistentData.getBoolean('dw_mantle_on')
      button(gui, 5, 3, icon('minecraft:echo_shard', 1, 'The Void Mantle', 'lightPurple', hasMantle
        ? ['Void tendrils and a black hole crown.', mantleOn ? ['Showing.', 'green'] : ['Hidden.', 'gray'], '', ['Click to ' + (mantleOn ? 'hide' : 'show') + ' it.', 'aqua']]
        : ['Void tendrils and a black hole crown.', ['The Hollow Merchant\'s rarest ware: 100 sigils.', 'gold']]),
        hasMantle ? function () {
          p.persistentData.putBoolean('dw_mantle_on', !mantleOn)
          tell(server, p.username, [{ text: mantleOn ? 'The void settles back into you.' : 'The void unfurls.', color: 'light_purple' }])
          later(server, 1, function () { openMenu(p) })
        } : null)

      button(gui, 0, 5, icon('minecraft:filled_map', 1, 'Player Pack', 'aqua', ['The mods, menus and this window\'s look.', '', ['Click for the download link.', 'green']]), function () {
        closeGui(p)
        tell(server, p.username, [{ text: 'Da World player pack: ', color: 'aqua' },
          { text: '[Download]', color: 'gold', underlined: true, clickEvent: { action: 'open_url', value: PACK_URL } }])
      })
      button(gui, 8, 5, icon('minecraft:barrier', 1, 'Close', 'red', []), function () { closeGui(p) })
    })
  }

  ServerEvents.commandRegistry(function (event) {
    var Commands = event.commands
    event.register(Commands.literal('dw').executes(function (ctx) {
      try { var p = ctx.source.player; if (p) openMenu(p) } catch (err) { console.error('[dw_menu] /dw: ' + err) }
      return 1
    }))
  })
})()
