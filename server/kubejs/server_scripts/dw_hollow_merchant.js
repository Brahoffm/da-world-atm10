// Da World Inc. - The Hollow Merchant (server only: kubejs/server_scripts/dw_hollow_merchant.js)
//
// Every other day (server's local date) he appears at one of four hidden spots on the spawn island
// and asks for one mid-to-end game item. Each player can deliver once per visit and is paid in
// Hollow Sigils (kept on the player, so they can't be traded or lost), skill points and a Hollow Mark.
//
// Players:  right-click him         -> hear the request / hand it over (hold the item)
//           sneak + right-click him -> the sigil shop
//           /hollow                 -> your sigils, and whether he is here today
// Admins:   /hollow admin respawn   (puts him back during a visit; permission level 2)
//
// Needs: startup script dw_villagers.js v2, the HollowMerchant datapack (Hollow Gate fight),
//        and the FTB Ranks ranks dw_room_1..3 and hollow_touched (see ranks.snbt).

;(function () {
  var TAG = 'dw_hollow'
  var SPOTS = [[-2, -41], [40, 1], [1, 41], [-34, -3]]   // x/z from world spawn: Frost, Mushroom, End and Nether hubs (SpawnHub v2)
  var SHOP_RANGE = 10

  // ---------- requests: [count, item id, display name] ----------
  var TIERS = [
    { name: 'Offering', sigils: 1, weight: 55, items: [
      [8, 'mysticalagriculture:supremium_ingot', 'Supremium Ingot'],
      [4, 'mekanism:ultimate_control_circuit', 'Ultimate Control Circuit'],
      [1, 'ae2:cell_component_256k', '256k ME Storage Component'],
      [4, 'allthemodium:vibranium_allthemodium_alloy_ingot', 'Vibranium-Allthemodium Alloy Ingot'],
      [8, 'powah:crystal_nitro', 'Nitro Crystal'],
      [1, 'draconicevolution:awakened_core', 'Draconic Core'],
      [16, 'mekanism:pellet_polonium', 'Polonium Pellet'],
      [2, 'mekanism:supercharged_coil', 'Supercharged Coil'],
      [8, 'justdirethings:eclipsealloy_ingot', 'Eclipse Alloy Ingot'],
      [1, 'irons_spellbooks:legendary_ink', 'Legendary Ink']] },
    { name: 'Tribute', sigils: 2, weight: 30, items: [
      [4, 'mysticalagriculture:awakened_supremium_ingot', 'Awakened Supremium Ingot'],
      [4, 'mysticalagradditions:insanium_ingot', 'Insanium Ingot'],
      [1, 'powah:energy_cell_nitro', 'Nitro Energy Cell'],
      [4, 'mekanism:sps_casing', 'SPS Casing'],
      [4, 'allthemodium:unobtainium_ingot', 'Unobtainium Ingot'],
      [1, 'modern_industrialization:quantum_helmet', 'Quantum Helmet'],
      [1, 'mekanism:qio_drive_supermassive', 'Supermassive QIO Drive']] },
    { name: 'Rare tribute', sigils: 3, weight: 15, items: [
      [1, 'draconicevolution:chaotic_core', 'Chaotic Core'],
      [1, 'mekanism:pellet_antimatter', 'Antimatter Pellet'],
      [1, 'megacells:cell_component_256m', '256M MEGA Storage Component']] }
  ]

  // ---------- shop ----------
  var SHOP = [
    { id: 'veil', cost: 2, name: 'Veil of the Hollow', desc: 'Cosmetic hood' },
    { id: 'room', cost: 5, name: 'Room in the dark', desc: '+1 home, +25 claimable chunks (up to 3 times)' },
    { id: 'pearl', cost: 8, name: 'Rift Pearl', desc: 'Opens the Hollow Gate fight' },
    { id: 'title', cost: 15, name: 'Hollow-Touched', desc: 'Title in chat' },
    { id: 'blade', cost: 22, name: 'Emptiness, the Hollow Blade', desc: '10 attack damage, unbreakable' },
    { id: 'hourglass', cost: 36, name: 'Hourglass of the Unmade', desc: 'A Time in a Bottle' }
  ]
  var TREES = ['combat', 'mining', 'movement', 'energy', 'farming']
  var LINES = ['You built this? With hands? ...Remarkable.', 'The dark remembers your gift.',
    'A little less empty. Thank you.', 'Hold on to what you make. I never could.']

  // ---------- helpers ----------
  function today() {
    var d = new Date()
    return Math.floor((d.getTime() - d.getTimezoneOffset() * 60000) / 86400000)
  }
  function isVisitDay(day) { return day % 2 == 0 }
  function rng(seed) {
    var s = (seed * 2654435761) % 4294967296
    return function () { s = (s * 1664525 + 1013904223) % 4294967296; return s / 4294967296 }
  }
  function requestFor(day) {
    var r = rng(day), roll = r() * 100, acc = 0
    for (var i = 0; i < TIERS.length; i++) {
      acc += TIERS[i].weight
      if (roll < acc || i == TIERS.length - 1) {
        var it = TIERS[i].items[Math.floor(r() * TIERS[i].items.length)]
        return { tier: i, count: it[0], id: it[1], name: it[2] }
      }
    }
  }
  function json(s) { return JSON.stringify(String(s)) }
  function tell(server, name, parts) { server.runCommandSilent('tellraw ' + name + ' ' + JSON.stringify(parts)) }
  function say(server, name, text) {
    tell(server, name, [{ text: '[The Hollow Merchant] ', color: 'dark_purple' }, { text: text, color: 'light_purple', italic: true }])
  }
  function announce(server, text) {
    server.runCommandSilent('tellraw @a ' + JSON.stringify([{ text: '[The Hollow Merchant] ', color: 'dark_purple' }, { text: text, color: 'light_purple' }]))
  }
  var $UUID = Java.loadClass('java.util.UUID')
  function merchant(server) {          // the live merchant entity, or null if he isn't loaded
    var id = server.persistentData.getString('dw_hollow_uuid')
    if (!id) return null
    var e = server.getEntityByUUID($UUID.fromString(id))
    return (e && e.isAlive()) ? e : null
  }
  function removeMerchants(server) {
    var m = merchant(server)
    if (m) m.discard()
    server.runCommandSilent('execute in minecraft:overworld run kill @e[type=minecraft:villager,tag=' + TAG + ']')
    server.persistentData.putString('dw_hollow_uuid', '')
  }
  function getSigils(p) { return p.persistentData.getInt('dw_sigils') }
  function addSigils(p, n) { p.persistentData.putInt('dw_sigils', getSigils(p) + n) }

  var lastError = 0
  function guard(name, fn) {
    return function (e, a) {
      try { return fn(e, a) } catch (err) {
        var now = Date.now()
        if (now - lastError > 60000) { lastError = now; console.error('[dw_hollow] ' + name + ': ' + err) }
      }
    }
  }

  // ---------- spawning ----------
  function findStand(level, x, y, z) {
    for (var r = 0; r <= 2; r++) for (var dx = -r; dx <= r; dx++) for (var dz = -r; dz <= r; dz++) {
      for (var dy = 3; dy >= -2; dy--) {
        var gy = y + dy
        var ground = level.getBlock(x + dx, gy - 1, z + dz), feet = level.getBlock(x + dx, gy, z + dz), head = level.getBlock(x + dx, gy + 1, z + dz)
        if (ground.id != 'minecraft:air' && ground.blockState.isSolid() && feet.id == 'minecraft:air' && head.id == 'minecraft:air')
          return [x + dx, gy, z + dz]
      }
    }
    return [x, y, z]
  }

  function summon(server, day) {
    removeMerchants(server)
    var level = server.getOverworld()
    var sp = level.getSharedSpawnPos()
    var spot = SPOTS[Math.floor(rng(day + 7)() * SPOTS.length)]
    var pos = findStand(level, sp.x + spot[0], sp.y, sp.z + spot[1])
    var e = level.createEntity('minecraft:villager')
    e.setPosition(pos[0] + 0.5, pos[1], pos[2] + 0.5)
    e.mergeNbt({ NoAI: true, Invulnerable: true, PersistenceRequired: true, Silent: true, CanPickUpLoot: false, Tags: [TAG],
      CustomName: '{"text":"The Hollow Merchant","color":"dark_purple"}', CustomNameVisible: true, Xp: 1,
      VillagerData: { profession: 'dwquests:hollow_merchant', level: 5, type: 'minecraft:swamp' } })
    e.spawn()
    server.persistentData.putString('dw_hollow_uuid', String(e.uuid))
    server.runCommandSilent('execute in minecraft:overworld run particle minecraft:reverse_portal ' + pos[0] + ' ' + (pos[1] + 1) + ' ' + pos[2] + ' 0.4 1 0.4 0.05 120')
    return pos
  }

  function startVisit(server, day) {
    var data = server.persistentData
    data.putInt('dw_hollow_visit', day)
    data.putBoolean('dw_hollow_here', true)
    summon(server, day)
    var req = requestFor(day)
    announce(server, 'The Hollow Merchant has arrived in one of the spawn hubs. He seeks: ' + req.count + ' ' + req.name + ' (' + TIERS[req.tier].name + ').')
  }

  function endVisit(server) {
    server.persistentData.putBoolean('dw_hollow_here', false)
    removeMerchants(server)
    announce(server, 'The Hollow Merchant has faded back into the dark.')
  }

  var tickCount = 0
  ServerEvents.tick(guard('tick', function (event) {
    if (++tickCount % 600 != 0) return          // check every 30 seconds
    var server = event.server, data = server.persistentData, day = today()
    var here = data.getBoolean('dw_hollow_here')
    if (isVisitDay(day)) {
      if (!here || data.getInt('dw_hollow_visit') != day) startVisit(server, day)
      else if (!merchant(server)) summon(server, day)   // came back after a restart, chunk unload or /kill
    } else if (here) endVisit(server)
  }))

  // ---------- talking to him ----------
  function showShop(server, p) {
    tell(server, p.username, [{ text: '--- The Hollow Merchant\'s wares --- ', color: 'dark_purple' }, { text: 'You hold ' + getSigils(p) + ' sigils', color: 'gold' }])
    SHOP.forEach(function (s) {
      var extra = s.id == 'room' ? ' (owned ' + p.persistentData.getInt('dw_room') + '/3)' : ''
      tell(server, p.username, [
        { text: '[Buy] ', color: 'green', clickEvent: { action: 'run_command', value: '/hollow buy ' + s.id }, hoverEvent: { action: 'show_text', contents: 'Spend ' + s.cost + ' sigils' } },
        { text: s.cost + ' ', color: 'gold' }, { text: s.name, color: 'light_purple' }, { text: ' - ' + s.desc + extra, color: 'gray' }])
    })
  }

  function offerPoint(server, p) {
    var parts = [{ text: 'Choose a tree for your skill point: ', color: 'gray' }]
    TREES.forEach(function (t) {
      parts.push({ text: '[' + t.charAt(0).toUpperCase() + t.slice(1) + '] ', color: 'aqua', clickEvent: { action: 'run_command', value: '/hollow point ' + t } })
    })
    tell(server, p.username, parts)
  }

  // KubeJS ends a handler by throwing from event.cancel(), so the work runs inside the guard and the cancel happens after it.
  var talk = guard('interact', function (event, target) {
    var p = event.player, server = p.server, data = server.persistentData
    if (String(target.uuid) != data.getString('dw_hollow_uuid') || !data.getBoolean('dw_hollow_here')) { target.discard(); return }   // stray copy
    if (String(event.hand) != 'MAIN_HAND') return
    if (p.isShiftKeyDown()) { showShop(server, p); return }
    var day = data.getInt('dw_hollow_visit'), req = requestFor(day), tier = TIERS[req.tier]
    if (p.persistentData.getInt('dw_hollow_done') == day + 1) {
      say(server, p.username, 'You have already given me something this visit. Return when I do.')
      return
    }
    var held = p.mainHandItem
    if (String(held.id) == req.id && held.count >= req.count) {
      held.shrink(req.count)
      p.persistentData.putInt('dw_hollow_done', day + 1)
      addSigils(p, tier.sigils)
      p.persistentData.putInt('dw_hollow_points', p.persistentData.getInt('dw_hollow_points') + 1)
      var date = new Date().toDateString()
      server.runCommandSilent('give ' + p.username + ' dwquests:hollow_mark[minecraft:lore=[' +
        json(JSON.stringify({ text: 'Visit of ' + date, color: 'gray', italic: false })) + ',' +
        json(JSON.stringify({ text: 'Gave: ' + req.count + ' ' + req.name, color: 'dark_purple', italic: false })) + ']]')
      server.runCommandSilent('execute at ' + p.username + ' run playsound minecraft:block.respawn_anchor.charge player ' + p.username)
      say(server, p.username, LINES[Math.floor(Math.random() * LINES.length)])
      tell(server, p.username, [{ text: '+' + tier.sigils + ' Hollow Sigil' + (tier.sigils > 1 ? 's' : '') + ' (' + getSigils(p) + ' total), a Hollow Mark and a skill point.', color: 'gold' }])
      offerPoint(server, p)
    } else {
      say(server, p.username, 'Bring me ' + req.count + ' ' + req.name + '. Hold it out to me.')
      tell(server, p.username, [{ text: tier.name + ' - worth ' + tier.sigils + ' sigil' + (tier.sigils > 1 ? 's' : '') + '. You hold ' + getSigils(p) + '. Sneak and right-click to see his wares.', color: 'gray' }])
    }
  })
  ItemEvents.entityInteracted(function (event) {
    var target = event.target
    if (!target || !target.tags || !target.tags.contains(TAG)) return
    talk(event, target)
    event.cancel()                                             // never open a trade screen
  })

  // ---------- buying ----------
  function nearMerchant(server, p) {
    var m = merchant(server)
    return !!m && String(p.level.dimension) == 'minecraft:overworld' && p.distanceTo(m) <= SHOP_RANGE
  }

  function buy(server, p, id) {
    var item = null
    SHOP.forEach(function (s) { if (s.id == id) item = s })
    if (!item) return 'He has no such thing.'
    if (!server.persistentData.getBoolean('dw_hollow_here') || !nearMerchant(server, p)) return 'You must stand near the Hollow Merchant to trade.'
    if (getSigils(p) < item.cost) return 'You need ' + item.cost + ' sigils. You hold ' + getSigils(p) + '.'
    var n = p.username, give = function (s) { server.runCommandSilent('give ' + n + ' ' + s) }
    var lore = function (line) { return 'minecraft:lore=[' + json(JSON.stringify({ text: line, color: 'dark_purple', italic: true })) + ']' }
    if (id == 'room') {
      var have = p.persistentData.getInt('dw_room')
      if (have >= 3) return 'You already have all the room the dark can give.'
      if (have > 0) server.runCommandSilent('ftbranks remove ' + n + ' dw_room_' + have)
      server.runCommandSilent('ftbranks add ' + n + ' dw_room_' + (have + 1))
      p.persistentData.putInt('dw_room', have + 1)
    } else if (id == 'title') {
      if (p.persistentData.getBoolean('dw_title')) return 'You are already Hollow-Touched.'
      server.runCommandSilent('ftbranks add ' + n + ' hollow_touched')
      p.persistentData.putBoolean('dw_title', true)
    } else if (id == 'veil') {
      give('minecraft:leather_helmet[minecraft:dyed_color={rgb:1446436,show_in_tooltip:false},minecraft:unbreakable={show_in_tooltip:false},' +
        'minecraft:custom_name=' + json(JSON.stringify({ text: 'Veil of the Hollow', color: 'dark_purple', italic: false })) + ',' + lore('Wear his face. Wear nothing.') + ']')
    } else if (id == 'pearl') {
      give('gateways:gate_pearl[gateways:gateway="dwquests:hollow_gate"]')
    } else if (id == 'blade') {
      give('dwquests:emptiness[minecraft:unbreakable={},' + lore('The edge isn\'t sharp. It just isn\'t there.') + ']')
    } else if (id == 'hourglass') {
      give('tiab:time_in_a_bottle[minecraft:custom_name=' + json(JSON.stringify({ text: 'Hourglass of the Unmade', color: 'gold', italic: false })) + ',' +
        lore('Time runs differently where nothing was ever made.') + ']')
    }
    addSigils(p, -item.cost)
    return null
  }

  // ---------- /hollow ----------
  ServerEvents.commandRegistry(function (event) {
    var Commands = event.commands, Arguments = event.arguments
    function run(fn) { return function (ctx) { try { return fn(ctx) || 1 } catch (err) { console.error('[dw_hollow] command: ' + err); return 0 } } }
    event.register(Commands.literal('hollow')
      .executes(run(function (ctx) {
        var p = ctx.source.player, server = ctx.source.server
        if (!p) return 1
        var here = server.persistentData.getBoolean('dw_hollow_here')
        var msg = 'You hold ' + getSigils(p) + ' Hollow Sigils. '
        if (here) { var req = requestFor(server.persistentData.getInt('dw_hollow_visit')); msg += 'He is on the spawn island today, seeking ' + req.count + ' ' + req.name + '.' }
        else msg += 'He is not here today. He returns tomorrow.'
        tell(server, p.username, [{ text: msg, color: 'light_purple' }])
        if (p.persistentData.getInt('dw_hollow_points') > 0) offerPoint(server, p)
      }))
      .then(Commands.literal('buy').then(Commands.argument('item', Arguments.WORD.create(event)).executes(run(function (ctx) {
        var p = ctx.source.player, server = ctx.source.server
        var err = buy(server, p, String(Arguments.WORD.getResult(ctx, 'item')))
        if (err) say(server, p.username, err)
        else { say(server, p.username, 'A fair exchange.'); tell(server, p.username, [{ text: getSigils(p) + ' sigils left.', color: 'gold' }]) }
      }))))
      .then(Commands.literal('point').then(Commands.argument('tree', Arguments.WORD.create(event)).executes(run(function (ctx) {
        var p = ctx.source.player, server = ctx.source.server, t = String(Arguments.WORD.getResult(ctx, 'tree'))
        var left = p.persistentData.getInt('dw_hollow_points')
        if (left <= 0 || TREES.indexOf(t) < 0) return 1
        server.runCommandSilent('puffish_skills points add ' + p.username + ' skilltrees:' + t + ' 1')
        p.persistentData.putInt('dw_hollow_points', left - 1)
        tell(server, p.username, [{ text: 'Skill point added to ' + t + '.', color: 'aqua' }])
      }))))
      .then(Commands.literal('admin').requires(function (src) { return src.hasPermission(2) })
        .then(Commands.literal('respawn').executes(run(function (ctx) {   // put him back if something went wrong during a visit
          var s = ctx.source.server
          if (s.persistentData.getBoolean('dw_hollow_here')) summon(s, s.persistentData.getInt('dw_hollow_visit'))
        })))))
  })
})()
