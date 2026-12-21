// Da World Inc. - The Hollow Merchant (server only: kubejs/server_scripts/dw_hollow_merchant.js)
//
// Every other day (server's local date) he appears at one of four hidden spots on the spawn island
// and asks for one mid-to-end game item. Each player can deliver once per visit and is paid in
// Hollow Sigils (kept on the player, so they can't be traded or lost), skill points and a Hollow Mark.
//
// Players:  right-click him -> his window: hand over what he seeks, pick a skill tree, buy his wares
//           /hollow         -> your sigils, and whether he is here today
// The window's themed background comes from the player pack (kubejs/assets/dwquests/font/hollow_gui.json, v1.2).
// Admins:   /hollow admin respawn   (puts him back during a visit; permission level 2)
//
// Needs: startup script dw_villagers.js v2, the HollowMerchant datapack (Hollow Gate fight),
//        and the FTB Ranks ranks dw_room_1..3 and hollow_touched (see ranks.snbt).

;(function () {

  // KubeJS on this server hides some of Minecraft's own player methods (getUUID, closeContainer), so every player call goes
  // through these: the KubeJS form first, then the Minecraft one. The first working form is logged once.
  var dwSeen = {}
  function dwNote(k, how) { if (!dwSeen[k]) { dwSeen[k] = 1; console.info('[dw_hollow_merchant] ' + k + ' via ' + how) } }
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
    try { p.doCloseContainer(); dwNote('close', 'p.doCloseContainer()') } catch (e) { console.warn('[dw_hollow_merchant] no way to close a window: ' + e) }
  }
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
    { id: 'hourglass', cost: 36, name: 'Hourglass of the Unmade', desc: 'A Time in a Bottle' },
    { id: 'mantle', cost: 100, name: 'The Void Mantle', desc: 'Void tendrils and a black hole crown. Cosmetic.' },
    { id: 'voidrend', cost: 20, name: 'Voidrend I', desc: 'Sword enchant: hits charge a void slash' }      // cost and name per player: voidrendOffer
  ]
  // Voidrend books: each player buys I, then II, then III; after that III stays on sale for more swords
  var VR_COST = [20, 35, 50], VR_NUM = ['I', 'II', 'III']
  var VR_DESC = ['Hits charge it 10% each; at full, the next hit', 'unleashes a void slash 20 blocks forward,', 'up to 5 blocks wide.']
  var VR_DMG = ['150%', '200%', '250%']
  function voidrendLevel(p) { return Math.min(3, p.persistentData.getInt('dw_voidrend_bought') + 1) }
  function voidrendOffer(p, s) {
    if (s.id != 'voidrend') return s
    var n = voidrendLevel(p)
    return { id: 'voidrend', cost: VR_COST[n - 1], name: 'Voidrend ' + VR_NUM[n - 1], level: n,
      desc: 'Sword enchant book. The slash deals ' + VR_DMG[n - 1] + ' of your attack damage.' }
  }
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

  // ---------- his window ----------
  // A KubeJS chest window. The themed background is a glyph in the font dwquests:hollow_gui (player pack v1.2):
  // \uF801 steps back 8px, \uE100-\uE102 are the backgrounds, \uF802 steps back so the title text lands in its usual spot.
  // Players without the pack still get a working window, just the plain chest look.
  var $RL = Java.loadClass('net.minecraft.resources.ResourceLocation')
  var GUI_FONT = $RL.parse('dwquests:hollow_gui')
  var BG_MAIN = '\uE100', BG_TREE = '\uE101', BG_CONFIRM = '\uE102'
  var HUBS = ['Frost', 'Mushroom', 'End', 'Nether']          // same order as SPOTS
  var WARE_SLOTS = [1, 2, 3, 5, 6, 7, 4, 0]                   // columns on row 4; the Void Mantle takes the middle, Voidrend the left end
  var WARE_ITEM = {
    veil: ['minecraft:leather_helmet[minecraft:dyed_color={rgb:1446436}]', 'minecraft:leather_helmet', 'Wear his face. Wear nothing.'],
    room: ['minecraft:paper', 'minecraft:paper', 'The dark is roomier than it looks.'],
    pearl: ['gateways:gate_pearl[gateways:gateway="dwquests:hollow_gate"]', 'minecraft:ender_pearl', 'Something waits on the other side. It is not me.'],
    title: ['minecraft:name_tag', 'minecraft:name_tag', 'Let them see where you have been.'],
    blade: ['dwquests:emptiness', 'minecraft:netherite_sword', 'The edge isn\'t sharp. It just isn\'t there.'],
    hourglass: ['tiab:time_in_a_bottle', 'minecraft:clock', 'Time runs differently where nothing was ever made.'],
    mantle: ['minecraft:echo_shard[minecraft:enchantment_glint_override=true]', 'minecraft:echo_shard', 'I have never worn anything. The dark has always wanted to be worn.'],
    voidrend: ['minecraft:enchanted_book[minecraft:stored_enchantments={levels:{"dwquests:voidrend":1}}]', 'minecraft:enchanted_book', 'Cut, and the nothing follows the cut.']
  }
  function wareFor(s) {
    var w = WARE_ITEM[s.id]
    if (s.id != 'voidrend') return w
    return ['minecraft:enchanted_book[minecraft:stored_enchantments={levels:{"dwquests:voidrend":' + s.level + '}}]', w[1], w[2]]
  }
  var TREE_ITEM = { combat: 'minecraft:iron_sword', mining: 'minecraft:iron_pickaxe', movement: 'minecraft:feather', energy: 'minecraft:redstone', farming: 'minecraft:wheat' }
  var TREE_LINE = { combat: 'Then let it settle in your hands.', mining: 'Dig. Something is always buried.', movement: 'Go further than I ever could.',
    energy: 'Power, at least, you can make.', farming: 'Grow something. It helps.' }

  function cap(s) { return s.charAt(0).toUpperCase() + s.slice(1) }
  function line(text, color) {                                // one line of item name or lore, never italic
    var c = Text.literal(String(text))
    if (color) c = c[color]()
    return c.italic(false)
  }
  function title(bg, text) {
    return Text.join(Text.literal('\uF801' + bg + '\uF802').font(GUI_FONT).white(), Text.literal(text).lightPurple())
  }
  function icon(spec, fallback, count, name, nameColor, lore) {
    var s
    try { s = Item.of(spec, count || 1) } catch (e) { s = null }
    if (!s || s.isEmpty()) s = Item.of(fallback || 'minecraft:barrier', count || 1)
    s = s.withCustomName(line(name, nameColor || 'lightPurple'))
    if (lore && lore.length) s = s.withLore(lore.map(function (l) { return line(l[0], l[1]) }))
    return s
  }
  function sound(server, p, id) {
    server.runCommandSilent('execute at ' + p.username + ' run playsound ' + id + ' player ' + p.username)
  }
  function later(server, fn) { server.scheduleInTicks(1, guard('window', function () { fn() })) }
  function countHeld(p, id) {
    var inv = invOf(p), n = 0
    for (var i = 0; i < inv.getContainerSize(); i++) { var s = inv.getItem(i); if (!s.isEmpty() && String(s.id) == id) n += s.count }
    return n
  }
  function takeHeld(p, id, n) {
    var inv = invOf(p)
    for (var i = 0; i < inv.getContainerSize() && n > 0; i++) {
      var s = inv.getItem(i)
      if (!s.isEmpty() && String(s.id) == id) { var k = Math.min(n, s.count); s.shrink(k); n -= k }
    }
  }
  function button(gui, x, y, stack, onClick) {
    gui.slot(x, y, function (slot) {
      slot.item = stack
      if (onClick) {
        var cb = guard('click', function () { onClick() })
        slot.leftClicked = cb
        slot.rightClicked = cb
        slot.shiftLeftClicked = cb
      }
    })
  }

  function openMerchant(p) {
    var server = p.server, data = server.persistentData
    if (!data.getBoolean('dw_hollow_here')) { say(server, p.username, 'I am not here. Not today.'); return }
    if (p.persistentData.getInt('dw_hollow_points') > 0) { openTree(p); return }
    var day = data.getInt('dw_hollow_visit'), req = requestFor(day), tier = TIERS[req.tier]
    var sig = getSigils(p), done = p.persistentData.getInt('dw_hollow_done') == day + 1, held = countHeld(p, req.id)
    var hub = HUBS[Math.floor(rng(day + 7)() * SPOTS.length)]

    p.openChestGUI(title(BG_MAIN, 'The Hollow Merchant'), 6, function (gui) {
      gui.playerSlots = false
      button(gui, 4, 0, icon('dwquests:hollow_mark', 'minecraft:amethyst_shard', Math.max(1, Math.min(64, sig)), 'Hollow Sigils: ' + sig, 'gold',
        [['Spend them on his wares below.', 'gray'], ['Earned by bringing him what he seeks.', 'darkGray']]))

      var reqLore = [['He seeks this today. (' + tier.name + ')', 'gray'], ['', 'gray'],
        ['Reward: ' + tier.sigils + ' Hollow Sigil' + (tier.sigils > 1 ? 's' : ''), 'gold'], ['        + 1 skill point', 'gold'], ['', 'gray']]
      if (done) reqLore.push(['You have already given him something this visit.', 'darkPurple'])
      else if (held >= req.count) { reqLore.push(['You carry ' + held + ' of them.', 'green']); reqLore.push(['Click to hand them over.', 'aqua']) }
      else reqLore.push(['You carry ' + held + ' - bring ' + (req.count - held) + ' more.', 'red'])
      button(gui, 4, 2, icon(req.id, 'minecraft:barrier', req.count, req.name + ' x' + req.count, 'lightPurple', reqLore), done ? null : function () { handIn(p) })

      button(gui, 1, 2, icon('minecraft:written_book', null, 1, 'Whispers of the Hollow', 'darkPurple', [
        ['Before the first block was placed,', 'gray'], ['there was only the Hollow.', 'gray'], ['', 'gray'],
        ['He trades for what others make,', 'gray'], ['because he has never made anything.', 'gray'], ['', 'gray'],
        ['"' + LINES[Math.floor(Math.random() * LINES.length)] + '"', 'darkPurple']]))
      var nextVisit = isVisitDay(day + 1) ? 'tomorrow' : 'in 2 days'
      button(gui, 7, 2, icon('minecraft:ender_eye', null, 1, 'His visits', 'aqua', [
        ['Today he waits in the ' + hub + ' hub.', 'gray'], ['He leaves at midnight.', 'gray'], ['He returns ' + nextVisit + ', somewhere new.', 'gray']]))

      SHOP.forEach(function (s0, i) {
        var s = voidrendOffer(p, s0), w = wareFor(s), status, ok = false
        var have = p.persistentData.getInt('dw_room')
        if (s.id == 'room' && have >= 3) status = ['You have all the room the dark can give.', 'darkPurple']
        else if (s.id == 'title' && p.persistentData.getBoolean('dw_title')) status = ['You are already Hollow-Touched.', 'darkPurple']
        else if (s.id == 'mantle' && p.persistentData.getBoolean('dw_mantle')) status = ['It is yours. /hollow mantle shows or hides it.', 'darkPurple']
        else if (sig >= s.cost) { status = ['Click to trade.', 'green']; ok = true }
        else status = ['You hold ' + sig + ' - you need ' + (s.cost - sig) + ' more.', 'red']
        var lore = [[s.cost + ' sigils', 'gold'], ['', 'gray'], [s.desc + (s.id == 'room' ? ' (owned ' + have + '/3)' : ''), 'gray']]
        if (s.id == 'voidrend') {
          lore = lore.concat(VR_DESC.map(function (t) { return [t, 'gray'] }))
          lore.push([s.level < 3 ? 'Buy I, II, then III. Each book goes on any sword.' : 'III is the deepest. Buy more for other swords.', 'darkGray'])
        }
        lore = lore.concat([['"' + w[2] + '"', 'darkPurple'], ['', 'gray'], status])
        button(gui, WARE_SLOTS[i], 4, icon(w[0], w[1], 1, s.name, 'lightPurple', lore), function () {
          if (ok) later(server, function () { openConfirm(p, s) })
          else { sound(server, p, 'minecraft:entity.villager.no'); say(server, p.username, status[0]) }
        })
      })

      button(gui, 8, 5, icon('minecraft:barrier', null, 1, 'Leave', 'red', [['"Return when I do."', 'darkPurple']]), function () { closeGui(p) })
    })
  }

  function handIn(p) {
    var server = p.server, data = server.persistentData
    var day = data.getInt('dw_hollow_visit'), req = requestFor(day), tier = TIERS[req.tier]
    if (!data.getBoolean('dw_hollow_here') || p.persistentData.getInt('dw_hollow_done') == day + 1) return
    if (countHeld(p, req.id) < req.count) { sound(server, p, 'minecraft:entity.villager.no'); say(server, p.username, 'Bring me ' + req.count + ' ' + req.name + '.'); return }
    takeHeld(p, req.id, req.count)
    p.persistentData.putInt('dw_hollow_done', day + 1)
    addSigils(p, tier.sigils)
    p.persistentData.putInt('dw_hollow_points', p.persistentData.getInt('dw_hollow_points') + 1)
    var date = new Date().toDateString()
    server.runCommandSilent('give ' + p.username + ' dwquests:hollow_mark[minecraft:lore=[' +
      json(JSON.stringify({ text: 'Visit of ' + date, color: 'gray', italic: false })) + ',' +
      json(JSON.stringify({ text: 'Gave: ' + req.count + ' ' + req.name, color: 'dark_purple', italic: false })) + ']]')
    sound(server, p, 'minecraft:block.respawn_anchor.charge')
    say(server, p.username, LINES[Math.floor(Math.random() * LINES.length)])
    tell(server, p.username, [{ text: '+' + tier.sigils + ' Hollow Sigil' + (tier.sigils > 1 ? 's' : '') + ' (' + getSigils(p) + ' total) and a Hollow Mark.', color: 'gold' }])
    later(server, function () { openTree(p) })
  }

  function openTree(p) {
    var server = p.server, left = p.persistentData.getInt('dw_hollow_points')
    if (left <= 0) { openMerchant(p); return }
    p.openChestGUI(title(BG_TREE, 'Where should his gift settle?'), 3, function (gui) {
      gui.playerSlots = false
      TREES.forEach(function (t, i) {
        button(gui, i * 2, 1, icon(TREE_ITEM[t], null, 1, cap(t), 'aqua', [['"' + TREE_LINE[t] + '"', 'darkPurple'], ['', 'gray'],
          ['Click: +1 ' + cap(t) + ' skill point', 'gold']].concat(left > 1 ? [[left + ' points to place', 'gray']] : [])), function () {
          var n = p.persistentData.getInt('dw_hollow_points')
          if (n <= 0) return
          server.runCommandSilent('puffish_skills points add ' + p.username + ' skilltrees:' + t + ' 1')
          p.persistentData.putInt('dw_hollow_points', n - 1)
          sound(server, p, 'minecraft:entity.player.levelup')
          tell(server, p.username, [{ text: 'A skill point settles into ' + cap(t) + '.', color: 'aqua' }])
          later(server, function () { if (n - 1 > 0) openTree(p); else openMerchant(p) })
        })
      })
    })
  }

  function openConfirm(p, s) {
    var server = p.server, w = wareFor(s)
    p.openChestGUI(title(BG_CONFIRM, 'Trade ' + s.cost + ' sigils?'), 3, function (gui) {
      gui.playerSlots = false
      button(gui, 4, 1, icon(w[0], w[1], 1, s.name, 'lightPurple', [[s.desc, 'gray'], ['"' + w[2] + '"', 'darkPurple']]))
      button(gui, 2, 1, icon('minecraft:lime_dye', null, 1, 'Accept', 'green', [['Give ' + s.cost + ' sigils for', 'gray'], [s.name, 'lightPurple']]), function () {
        var err = buy(server, p, s.id)
        if (err) { sound(server, p, 'minecraft:entity.villager.no'); say(server, p.username, err) }
        else { sound(server, p, 'minecraft:entity.enderman.teleport'); say(server, p.username, 'A fair exchange.') }
        later(server, function () { openMerchant(p) })
      })
      button(gui, 6, 1, icon('minecraft:red_dye', null, 1, 'Refuse', 'red', [['"Another time, then."', 'darkPurple']]), function () {
        later(server, function () { openMerchant(p) })
      })
    })
  }

  // KubeJS ends a handler by throwing from event.cancel(), so the work runs inside the guard and the cancel happens after it.
  var talk = guard('interact', function (event, target) {
    var p = event.player, server = p.server, data = server.persistentData
    if (String(target.uuid) != data.getString('dw_hollow_uuid') || !data.getBoolean('dw_hollow_here')) { target.discard(); return }   // stray copy
    if (String(event.hand) != 'MAIN_HAND') return
    openMerchant(p)
  })
  ItemEvents.entityInteracted(function (event) {
    var target = event.target
    if (!target || !target.tags || !target.tags.contains(TAG)) return
    talk(event, target)
    event.cancel()                                             // never open the villager trade screen
  })

  // ---------- buying ----------
  function nearMerchant(server, p) {
    var m = merchant(server)
    return !!m && String(p.level.dimension) == 'minecraft:overworld' && p.distanceTo(m) <= SHOP_RANGE
  }

  function buy(server, p, id) {
    var item = null
    SHOP.forEach(function (s) { if (s.id == id) item = voidrendOffer(p, s) })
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
    } else if (id == 'mantle') {
      if (p.persistentData.getBoolean('dw_mantle')) return 'The dark already clings to you.'
      p.persistentData.putBoolean('dw_mantle', true)
      p.persistentData.putBoolean('dw_mantle_on', true)
      announce(server, n + ' has taken up the Void Mantle.')
      tell(server, n, [{ text: 'The Void Mantle is yours. Show or hide it with /hollow mantle or in the Da World Menu.', color: 'light_purple' }])
    } else if (id == 'voidrend') {
      give('minecraft:enchanted_book[minecraft:stored_enchantments={levels:{"dwquests:voidrend":' + item.level + '}},' + lore('Cut, and the nothing follows the cut.') + ']')
      p.persistentData.putInt('dw_voidrend_bought', Math.max(p.persistentData.getInt('dw_voidrend_bought'), item.level))
      tell(server, n, [{ text: 'Voidrend ' + VR_NUM[item.level - 1] + ' is yours. Put it on a sword at an anvil.', color: 'light_purple' }])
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
        if (here) { var vd = server.persistentData.getInt('dw_hollow_visit'), req = requestFor(vd); msg += 'He is in the ' + HUBS[Math.floor(rng(vd + 7)() * SPOTS.length)] + ' hub today, seeking ' + req.count + ' ' + req.name + '. Right-click him to trade.' }
        else msg += 'He is not here today. He returns tomorrow.'
        tell(server, p.username, [{ text: msg, color: 'light_purple' }])
        if (p.persistentData.getInt('dw_hollow_points') > 0) tell(server, p.username, [{ text: 'You have a skill point from him waiting. Right-click him to place it.', color: 'aqua' }])
      }))
      .then(Commands.literal('mantle').executes(run(function (ctx) {          // show or hide the Void Mantle
        var p = ctx.source.player, server = ctx.source.server
        if (!p) return 1
        if (!p.persistentData.getBoolean('dw_mantle')) { tell(server, p.username, [{ text: 'The Hollow Merchant sells the Void Mantle for 100 sigils.', color: 'light_purple' }]); return 1 }
        var on = !p.persistentData.getBoolean('dw_mantle_on')
        p.persistentData.putBoolean('dw_mantle_on', on)
        tell(server, p.username, [{ text: on ? 'The void unfurls.' : 'The void settles back into you.', color: 'light_purple' }])
      })))
      .then(Commands.literal('admin').requires(function (src) { return src.hasPermission(2) })
        .then(Commands.literal('mantle').executes(run(function (ctx) {   // give yourself the Void Mantle (to test it), or take it back
          var p = ctx.source.player
          if (!p) return 1
          var has = !p.persistentData.getBoolean('dw_mantle')
          p.persistentData.putBoolean('dw_mantle', has); p.persistentData.putBoolean('dw_mantle_on', has)
          tell(ctx.source.server, p.username, [{ text: has ? 'Void Mantle granted.' : 'Void Mantle removed.', color: 'light_purple' }])
        })))
        .then(Commands.literal('respawn').executes(run(function (ctx) {   // put him back if something went wrong during a visit
          var s = ctx.source.server
          if (s.persistentData.getBoolean('dw_hollow_here')) summon(s, s.persistentData.getInt('dw_hollow_visit'))
        })))))
  })
})()
