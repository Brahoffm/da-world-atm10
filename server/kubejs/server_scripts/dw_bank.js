// Da World Inc. - the Vault: personal banks and faction vaults (server only: kubejs/server_scripts/dw_bank.js)
//
// Two void-astronaut bankers stand behind the counter in the Vault hub (north-east of spawn):
//   Nyx, the Personal Banker   - right-click for your Personal Bank
//   Orion, the Faction Banker  - right-click for your faction's vault
// They stand on markers the spawn build places (tags dw_banker_personal / dw_banker_faction) and are re-summoned
// if they go missing. Their outfits are villager jobs from dw_villagers.js v3 (player pack v1.4).
//
//   Personal Bank  - up to 6 tabs of 27 slots. Tab 1 is free; each further tab costs more (TAB_COST below).
//   Faction Vault  - for FTB Teams parties ("factions"): up to 6 tabs of 45 slots, 5x the cost, bought by the
//                    leader (owner) or a co-leader (officer). The leader sets, per tab, what members may do:
//                    nothing, view, deposit, deposit + withdraw a few stacks a day, or full access.
//                    Co-leaders always have full access. Allies have none. Every deposit and withdrawal is logged.
//
// Storage tabs open as real chest windows, so items move exactly like in a chest; every tab is one shared
// inventory kept in memory and saved to the world's KubeJS data on every change. Members with a daily limit
// deposit through a deposit box and withdraw one stack per click, so the limit can't be passed.
// Themed window art: glyphs \uE104-\uE106 in dwquests:hollow_gui (player pack v1.4). Without the pack the
// windows keep the plain chest look.

;(function () {
  var PERSONAL_COST = [null, ['minecraft:netherite_block', 8], ['allthemodium:allthemodium_ingot', 16],
    ['allthemodium:vibranium_allthemodium_alloy_ingot', 32], ['allthemodium:unobtainium_vibranium_alloy_ingot', 64], ['allthetweaks:atm_star', 1]]
  var FACTION_COST = [['minecraft:diamond_block', 5], ['minecraft:netherite_block', 40], ['allthemodium:allthemodium_ingot', 80],
    ['allthemodium:vibranium_allthemodium_alloy_ingot', 160], ['allthemodium:unobtainium_vibranium_alloy_ingot', 320], ['allthetweaks:atm_star', 5]]
  var COST_NAME = {
    'minecraft:netherite_block': 'Netherite Block', 'minecraft:diamond_block': 'Diamond Block', 'allthemodium:allthemodium_ingot': 'Allthemodium Ingot',
    'allthemodium:vibranium_allthemodium_alloy_ingot': 'Vibranium-Allthemodium Alloy Ingot',
    'allthemodium:unobtainium_vibranium_alloy_ingot': 'Unobtainium-Vibranium Alloy Ingot', 'allthetweaks:atm_star': 'ATM Star'
  }
  var PERSONAL_SLOTS = 27, FACTION_SLOTS = 45, LOG_KEEP = 50, VAULT_RANGE = 120
  // member access levels for a faction tab (set by the leader)
  var ACCESS = [
    ['No access', 'minecraft:gray_dye', 'darkGray'], ['View only', 'minecraft:ender_eye', 'gray'], ['Deposit only', 'minecraft:hopper', 'yellow'],
    ['Deposit + daily withdraw', 'minecraft:chest', 'green'], ['Full access', 'minecraft:ender_chest', 'aqua']]
  var DEFAULT_ACCESS = [3, 2, 2, 2, 2, 2], DEFAULT_LIMIT = 10

  var $RL = Java.loadClass('net.minecraft.resources.ResourceLocation')
  var $SimpleContainer = Java.loadClass('net.minecraft.world.SimpleContainer')
  var $ChestMenu = Java.loadClass('net.minecraft.world.inventory.ChestMenu')
  var $MenuType = Java.loadClass('net.minecraft.world.inventory.MenuType')
  var $SimpleMenuProvider = Java.loadClass('net.minecraft.world.SimpleMenuProvider')
  var $ItemStack = Java.loadClass('net.minecraft.world.item.ItemStack')
  var $CompoundTag = Java.loadClass('net.minecraft.nbt.CompoundTag')
  var $ListTag = Java.loadClass('net.minecraft.nbt.ListTag')
  var $StringTag = Java.loadClass('net.minecraft.nbt.StringTag')
  var $FTB = Java.loadClass('dev.ftb.mods.ftbteams.api.FTBTeamsAPI')
  var GUI_FONT = $RL.parse('dwquests:hollow_gui')
  // new SimpleContainer(27) picks the ItemStack... constructor here and tries to read 27 as an item, so the
  // empty slots are handed over as ItemStacks instead (three ways; the first that works is logged once)
  function newContainer(n) {
    var E = $ItemStack.EMPTY, list = []
    for (var i = 0; i < n; i++) list.push(E)
    try {
      var A = Java.loadClass('java.lang.reflect.Array'), arr = A.newInstance($ItemStack, n)
      for (var j = 0; j < n; j++) arr[j] = E
      var c1 = new $SimpleContainer(arr)
      if (c1.getContainerSize() == n) { dwNote('container', 'ItemStack[]'); return c1 }
    } catch (e) {}
    try {
      var c2 = new $SimpleContainer(list)
      if (c2.getContainerSize() == n) { dwNote('container', 'JS array'); return c2 }
    } catch (e) {}
    var c3 = n == 27 ? new $SimpleContainer(E, E, E, E, E, E, E, E, E, E, E, E, E, E, E, E, E, E, E, E, E, E, E, E, E, E, E) : new $SimpleContainer(E, E, E, E, E, E, E, E, E, E, E, E, E, E, E, E, E, E, E, E, E, E, E, E, E, E, E, E, E, E, E, E, E, E, E, E, E, E, E, E, E, E, E, E, E)
    dwNote('container', 'listed stacks'); return c3
  }

  var BANKERS = {
    personal: { name: 'Nyx', title: 'Personal Banker', color: 'aqua', menu: 'Nyx - Personal Banking',
      lines: ['Your things rest safe in the void.', 'Nothing is lost out here. Only stored.', 'The void keeps what you give it. I keep the void.'] },
    faction: { name: 'Orion', title: 'Faction Banker', color: 'gold', menu: 'Orion - Faction Vaults',
      lines: ['Shared spoils, shared vault.', 'Your leader sets the rules. I just guard the airlock.', 'A faction that saves together survives together.'] }
  }
  var lastDesk = {}                                       // which banker each player last spoke to, so Back returns there


  // KubeJS on this server hides some of Minecraft's own player methods (getUUID, closeContainer), so every player call goes
  // through these: the KubeJS form first, then the Minecraft one. The first working form is logged once.
  var dwSeen = {}
  function dwNote(k, how) { if (!dwSeen[k]) { dwSeen[k] = 1; console.info('[dw_bank] ' + k + ' via ' + how) } }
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
    try { p.doCloseContainer(); dwNote('close', 'p.doCloseContainer()') } catch (e) { console.warn('[dw_bank] no way to close a window: ' + e) }
  }
  var lastError = 0
  function guard(name, fn) {
    return function (a, b) {
      try { return fn(a, b) } catch (err) {
        var now = Date.now()
        if (now - lastError > 30000) { lastError = now; console.error('[dw_bank] ' + name + ': ' + err) }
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
  function button(gui, x, y, stack, onLeft, onRight) {
    gui.slot(x, y, function (slot) {
      slot.item = stack
      if (onLeft) { var l = guard('click', function () { onLeft() }); slot.leftClicked = l; slot.shiftLeftClicked = l }
      if (onRight || onLeft) slot.rightClicked = guard('click', function () { (onRight || onLeft)() })
    })
  }
  function later(server, ticks, fn) { server.scheduleInTicks(ticks, guard('later', function () { fn() })) }
  function sound(server, p, id) { server.runCommandSilent('execute at ' + p.username + ' run playsound ' + id + ' player ' + p.username) }
  function today() { var d = new Date(); return Math.floor((d.getTime() - d.getTimezoneOffset() * 60000) / 86400000) }
  function titled(glyph, text, color) { return Text.join(Text.literal('\uF801' + glyph + '\uF802').font(GUI_FONT).white(), Text.literal(text)[color || 'gold']()) }

  // ---------- saved data: server.persistentData.dw_bank.{players.<uuid>, factions.<teamId>} ----------
  function child(parent, key) { if (!parent.contains(key)) parent.put(key, new $CompoundTag()); return parent.getCompound(key) }
  function playerNode(server, uuid) { return child(child(child(server.persistentData, 'dw_bank'), 'players'), String(uuid)) }
  function factionNode(server, id) { return child(child(child(server.persistentData, 'dw_bank'), 'factions'), String(id)) }
  function tabsOwned(node, personal) { var n = node.getInt('tabs'); return personal ? Math.max(1, n) : n }

  // every tab is one live container, shared by everyone who opens it; it saves itself on every change
  var LIVE = {}
  function liveTab(server, personal, ownerId, tab) {
    var key = (personal ? 'p:' : 'f:') + ownerId + ':' + tab
    if (LIVE[key]) return LIVE[key]
    var size = personal ? PERSONAL_SLOTS : FACTION_SLOTS
    var node = personal ? playerNode(server, ownerId) : factionNode(server, ownerId)
    var c = newContainer(size), prov = server.registryAccess()
    var list = node.getList('t' + tab, 10)
    for (var j = 0; j < list.size(); j++) {
      var t = list.getCompound(j), slot = t.getByte('Slot') & 255
      if (slot < size) c.setItem(slot, $ItemStack.parseOptional(prov, t))
    }
    var entry = { key: key, c: c, personal: personal, owner: String(ownerId), tab: tab, saving: false }
    c.addListener(function () { save(server, entry) })
    LIVE[key] = entry
    return entry
  }
  function save(server, entry) {
    var node = entry.personal ? playerNode(server, entry.owner) : factionNode(server, entry.owner)
    var list = new $ListTag(), prov = server.registryAccess()
    for (var i = 0; i < entry.c.getContainerSize(); i++) {
      var st = entry.c.getItem(i)
      if (st.isEmpty()) continue
      var t = new $CompoundTag(); t.putByte('Slot', i)
      list.add(st.save(prov, t))
    }
    node.put('t' + entry.tab, list)
  }

  // ---------- factions (FTB Teams parties) ----------
  function factionOf(p) {
    try {
      var opt = $FTB.api().getManager().getTeamForPlayer(p)
      if (!opt.isPresent()) return null
      var t = opt.get()
      if (!t.isPartyTeam()) return null
      var r = t.getRankForPlayer(uuidOf(p))
      if (!r.isMemberOrBetter()) return null
      return { id: String(t.getId()), name: String(t.getShortName()), owner: r.isOwner(), officer: r.isOfficerOrBetter() }
    } catch (err) { return null }
  }
  function access(node, tab) { return node.contains('a' + tab) ? node.getInt('a' + tab) : DEFAULT_ACCESS[tab] }
  function limit(node, tab) { return node.contains('l' + tab) ? node.getInt('l' + tab) : DEFAULT_LIMIT }
  // what this player may do with a faction tab: 0..4 as in ACCESS (co-leaders and the leader: 4)
  function myAccess(f, node, tab) { return f.officer ? 4 : access(node, tab) }
  function takenToday(node, uuid, tab) {
    var k = 'd' + tab + '_' + uuid
    return node.getInt(k + '_day') == today() ? node.getInt(k + '_n') : 0
  }
  function addTaken(node, uuid, tab, n) {
    var k = 'd' + tab + '_' + uuid
    if (node.getInt(k + '_day') != today()) { node.putInt(k + '_day', today()); node.putInt(k + '_n', 0) }
    node.putInt(k + '_n', node.getInt(k + '_n') + n)
  }
  function log(server, fid, tab, who, verb, count, what) {
    var node = factionNode(server, fid), list = node.getList('log' + tab, 8)
    var d = new Date(), stamp = (d.getMonth() + 1) + '/' + d.getDate() + ' ' + ('0' + d.getHours()).slice(-2) + ':' + ('0' + d.getMinutes()).slice(-2)
    list.add(0, $StringTag.valueOf(stamp + '|' + who + '|' + verb + '|' + count + '|' + what))
    while (list.size() > LOG_KEEP) list.remove(list.size() - 1)
    node.put('log' + tab, list)
  }
  function logLines(server, fid, tab, n) {
    var list = factionNode(server, fid).getList('log' + tab, 8), out = []
    for (var i = 0; i < Math.min(n, list.size()); i++) {
      var p = String(list.getString(i)).split('|')
      out.push([p[0] + '  ' + p[1] + (p[2] == 'took' ? ' took ' : ' put in ') + p[3] + ' ' + p[4], p[2] == 'took' ? 'red' : 'green'])
    }
    return out
  }

  // ---------- inventory helpers ----------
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
  // item id -> [count, display name] of everything in the player's inventory
  function snapshot(p) {
    var inv = invOf(p), m = {}
    for (var i = 0; i < inv.getContainerSize(); i++) {
      var s = inv.getItem(i)
      if (s.isEmpty()) continue
      var k = String(s.id)
      if (!m[k]) m[k] = [0, String(s.hoverName.getString())]
      m[k][0] += s.count
    }
    return m
  }

  // ---------- opening chests ----------
  var OPEN = {}                       // player name -> what they have open (to log and finish it when it closes)
  function openChest(p, container, rows, title, info) {
    var prov = new $SimpleMenuProvider(function (id, inv, pl) {
      return rows == 3 ? $ChestMenu.threeRows(id, inv, container) : new $ChestMenu($MenuType.GENERIC_9x5, id, inv, container, 5)
    }, title)
    // Opened a tick later, outside the click on the bank window: switching windows inside that click doesn't stick
    // (the Hollow Merchant's windows do the same).
    later(p.server, 1, function () {
      try { p.openMenu(prov) } catch (err) {
        console.error('[dw_bank] openMenu: ' + err)
        tell(p.server, p.username, [{ text: 'The vault door is stuck - tell an admin (openMenu).', color: 'red' }])
        return
      }
      try { dwNote('chest', 'openMenu -> ' + p.containerMenu.getClass().getSimpleName()) } catch (e) {}
      info.container = container
      info.snap = snapshot(p)
      OPEN[p.username] = info
      sound(p.server, p, 'minecraft:block.vault.open_shutter')
    })
  }
  function finish(p) {
    var info = OPEN[p.username]
    if (!info) return
    delete OPEN[p.username]
    var server = p.server
    if (info.box) {                   // deposit box: move everything into the tab, give back what doesn't fit
      var put = {}
      for (var i = 0; i < info.box.getContainerSize(); i++) {
        var st = info.box.getItem(i)
        if (st.isEmpty()) continue
        info.box.setItem(i, $ItemStack.EMPTY)
        var name = String(st.hoverName.getString()), before = st.count
        var rem = info.entry.c.addItem(st)
        var moved = before - (rem.isEmpty() ? 0 : rem.count)
        if (moved > 0) put[name] = (put[name] || 0) + moved
        if (!rem.isEmpty()) p.give(rem)
      }
      Object.keys(put).forEach(function (n) { log(server, info.fid, info.entry.tab, p.username, 'put', put[n], n) })
      if (Object.keys(put).length) tell(server, p.username, [{ text: 'Deposited into the faction vault.', color: 'green' }])
      return
    }
    if (info.fid) {                   // full-access faction chest: log by how the player's inventory changed
      var after = snapshot(p), ids = {}
      Object.keys(info.snap).forEach(function (k) { ids[k] = 1 }); Object.keys(after).forEach(function (k) { ids[k] = 1 })
      Object.keys(ids).forEach(function (k) {
        var a = info.snap[k] ? info.snap[k][0] : 0, b = after[k] ? after[k][0] : 0, n = (after[k] || info.snap[k])[1]
        if (b > a) log(server, info.fid, info.entry.tab, p.username, 'took', b - a, n)
        else if (a > b) log(server, info.fid, info.entry.tab, p.username, 'put', a - b, n)
      })
    }
  }

  // ---------- buying tabs ----------
  function buyTab(p, personal, f) {
    var server = p.server
    var node = personal ? playerNode(server, uuidOf(p)) : factionNode(server, f.id)
    var have = tabsOwned(node, personal), costs = personal ? PERSONAL_COST : FACTION_COST
    if (have >= 6) return
    if (!personal && !f.officer) { tell(server, p.username, [{ text: 'Only your faction leader or a co-leader can unlock vault tabs.', color: 'red' }]); return }
    var cost = costs[have], held = countHeld(p, cost[0])
    if (held < cost[1]) {
      tell(server, p.username, [{ text: 'You need ' + cost[1] + ' ' + COST_NAME[cost[0]] + (cost[1] > 1 ? 's' : '') + ' (you have ' + held + ').', color: 'red' }])
      sound(server, p, 'minecraft:block.vault.reject_rewarded_player'); return
    }
    takeHeld(p, cost[0], cost[1])
    node.putInt('tabs', have + 1)
    if (!personal) log(server, f.id, have, p.username, 'put', cost[1], COST_NAME[cost[0]] + ' (unlocked this tab)')
    tell(server, p.username, [{ text: (personal ? 'Personal bank' : 'Faction vault') + ' tab ' + (have + 1) + ' unlocked!', color: 'gold' }])
    sound(server, p, 'minecraft:block.vault.open_shutter'); sound(server, p, 'minecraft:entity.player.levelup')
    openBank(p)
  }
  function costLore(cost, p) {
    var held = countHeld(p, cost[0])
    return [['Costs ' + cost[1] + ' ' + COST_NAME[cost[0]] + (cost[1] > 1 ? 's' : ''), 'gold'], ['You have ' + held + ' of ' + cost[1], held >= cost[1] ? 'green' : 'yellow']]
  }

  // ---------- the Vault menu ----------
  // mode: 'personal' (Nyx), 'faction' (Orion), or undefined for both rows (/dwbank)
  function openBank(p, mode) {
    if (mode === undefined) mode = lastDesk[p.username]
    var server = p.server, pnode = playerNode(server, uuidOf(p)), pTabs = tabsOwned(pnode, true), f = factionOf(p)
    var title = mode ? BANKERS[mode].menu : 'The Vault'
    p.openChestGUI(titled('\uE104', title, mode ? BANKERS[mode].color : 'gold'), 6, function (gui) {
      gui.playerSlots = false
      // personal tabs, row 1
      if (mode != 'faction') for (var t = 0; t < 6; t++) (function (t) {
        if (t < pTabs) {
          button(gui, 1 + t, 1, icon(t == 0 ? 'minecraft:trial_key' : 'minecraft:ominous_trial_key', t + 1, 'Personal Tab ' + (t + 1), 'gold',
            [PERSONAL_SLOTS + ' slots, only yours.', '', ['Click to open.', 'green']]), function () { openPersonal(p, t) })
        } else if (t == pTabs) {
          var c = PERSONAL_COST[t]
          button(gui, 1 + t, 1, icon(c[0], Math.min(64, c[1]), 'Personal Tab ' + (t + 1) + ' - Locked', 'red',
            costLore(c, p).concat(['', ['Click to unlock (takes them from your inventory).', 'green']])), function () { buyTab(p, true, null) })
        } else {
          var c2 = PERSONAL_COST[t]
          button(gui, 1 + t, 1, icon('minecraft:barrier', 1, 'Personal Tab ' + (t + 1) + ' - Locked', 'darkGray',
            [['Costs ' + c2[1] + ' ' + COST_NAME[c2[0]] + (c2[1] > 1 ? 's' : ''), 'gray'], 'Unlock the tabs before it first.']))
        }
      })(t)
      if (mode != 'faction') button(gui, 8, 1, icon('minecraft:book', 1, 'Your Personal Bank', 'gold', [
        'Up to 6 tabs of ' + PERSONAL_SLOTS + ' slots.', 'Each tab costs more than the last.', 'Opens only here, at the Vault.']))

      // faction tabs, row 3
      if (mode == 'personal') {
        button(gui, 4, 3, icon('minecraft:white_banner', 1, 'Faction Vaults', 'gold', ['Talk to Orion, the Faction Banker,', 'for your faction\'s shared vault.']))
      } else if (!f) {
        button(gui, 4, 3, icon('minecraft:white_banner', 1, 'Faction Vault', 'aqua', [
          'Join or start a faction to share a vault.', ['/ftbteams party create <name>', 'yellow'], ['/ftbteams party invite <player>', 'yellow'],
          'The party owner is the leader; promote', 'co-leaders with /ftbteams party promote.']))
      } else {
        var fnode = factionNode(server, f.id), fTabs = tabsOwned(fnode, false)
        for (var u = 0; u < 6; u++) (function (u) {
          if (u < fTabs) {
            var a = myAccess(f, fnode, u), lore = [FACTION_SLOTS + ' slots, shared with ' + f.name + '.', ['Your access: ' + ACCESS[a][0], ACCESS[a][2]]]
            if (a == 3) lore.push(['Taken today: ' + takenToday(fnode, uuidOf(p), u) + ' of ' + limit(fnode, u) + ' stacks', 'yellow'])
            lore.push('')
            if (a == 4) lore.push(['Click to open.', 'green'])
            if (a == 2 || a == 3) lore.push(['Left-click: deposit', 'green'])
            if (a == 1 || a == 3) lore.push(['Right-click: ' + (a == 3 ? 'withdraw' : 'look inside'), 'aqua'])
            if (a == 0) lore.push(['Your leader has closed this tab to members.', 'red'])
            button(gui, 1 + u, 3, icon(a == 0 ? 'minecraft:gray_dye' : 'minecraft:trial_key', u + 1, f.name + ' Vault - Tab ' + (u + 1), 'aqua', lore),
              function () { openFaction(p, f, u, false) }, function () { openFaction(p, f, u, true) })
          } else if (u == fTabs) {
            var c = FACTION_COST[u]
            button(gui, 1 + u, 3, icon(c[0], Math.min(64, c[1]), 'Faction Tab ' + (u + 1) + ' - Locked', 'red',
              costLore(c, p).concat(['', f.officer ? ['Click to unlock (takes them from your inventory).', 'green'] : ['Your leader or a co-leader can unlock it.', 'gray']])),
              function () { buyTab(p, false, f) })
          } else {
            var c3 = FACTION_COST[u]
            button(gui, 1 + u, 3, icon('minecraft:barrier', 1, 'Faction Tab ' + (u + 1) + ' - Locked', 'darkGray',
              [['Costs ' + c3[1] + ' ' + COST_NAME[c3[0]] + (c3[1] > 1 ? 's' : ''), 'gray'], 'Unlock the tabs before it first.']))
          }
        })(u)
        var recent = fTabs > 0 ? logLines(server, f.id, 0, 6) : []
        button(gui, 8, 3, icon('minecraft:writable_book', 1, 'Vault Log', 'aqua',
          (recent.length ? recent : ['Nothing yet.']).concat(['', ['Click for the full log of every tab.', 'green']])), function () { showLog(p, f) })
        if (f.owner) button(gui, 0, 5, icon('minecraft:name_tag', 1, 'Permissions', 'gold', ['Choose what members may do', 'with each tab of the vault.', '', ['Click to edit.', 'green']]),
          function () { openPerms(p, f) })
      }
      if (mode == 'faction') button(gui, 4, 1, icon('minecraft:trial_key', 1, 'Personal Bank', 'aqua', ['Talk to Nyx, the Personal Banker,', 'for your own bank tabs.']))
      button(gui, 8, 5, icon('minecraft:barrier', 1, 'Close', 'red', []), function () { closeGui(p) })
    })
    sound(server, p, 'minecraft:block.vault.activate')
  }

  function openPersonal(p, t) {
    var server = p.server
    if (t >= tabsOwned(playerNode(server, uuidOf(p)), true)) return
    var entry = liveTab(server, true, String(uuidOf(p)), t)
    openChest(p, entry.c, 3, titled('\uE105', 'Personal Bank - Tab ' + (t + 1), 'gold'), { entry: entry })
  }

  function openFaction(p, f, t, right) {
    var server = p.server, fnode = factionNode(server, f.id)
    f = factionOf(p)                                     // re-check: rank or membership may have changed
    if (!f || t >= tabsOwned(fnode = factionNode(server, f.id), false)) return
    var a = myAccess(f, fnode, t), entry = liveTab(server, false, f.id, t)
    if (a == 4) { openChest(p, entry.c, 5, titled('\uE106', f.name + ' Vault - Tab ' + (t + 1), 'aqua'), { entry: entry, fid: f.id }); return }
    if (right && (a == 1 || a == 3)) { openWithdraw(p, f, t); return }
    if (!right && (a == 2 || a == 3)) {
      var box = newContainer(27)
      openChest(p, box, 3, titled('\uE105', 'Deposit into ' + f.name + ' Tab ' + (t + 1), 'green'), { entry: entry, fid: f.id, box: box })
      tell(server, p.username, [{ text: 'Put items in this box; they go into the vault when you close it.', color: 'gray' }])
      return
    }
    tell(server, p.username, [{ text: 'You can\'t do that with this tab.', color: 'red' }])
  }

  // members with a daily limit (or view-only) see the tab here and take one stack per click
  function openWithdraw(p, f, t) {
    var server = p.server, fnode = factionNode(server, f.id), entry = liveTab(server, false, f.id, t), a = myAccess(f, fnode, t)
    var lim = limit(fnode, t)
    p.openChestGUI(titled('\uE104', f.name + ' Tab ' + (t + 1) + (a == 3 ? ' - Withdraw' : ' - View'), 'aqua'), 6, function (gui) {
      gui.playerSlots = false
      var used = takenToday(fnode, uuidOf(p), t)
      button(gui, 0, 0, icon('minecraft:arrow', 1, 'Back', 'yellow', []), function () { openBank(p) })
      button(gui, 4, 0, icon('minecraft:clock', 1, a == 3 ? 'Taken today: ' + used + ' of ' + lim + ' stacks' : 'View only', 'yellow',
        a == 3 ? ['Click a stack to take it.', 'Resets every day.'] : ['Your leader lets members look, not take.']))
      for (var i = 0; i < FACTION_SLOTS; i++) (function (i) {
        var st = entry.c.getItem(i)
        if (st.isEmpty()) return
        gui.slot(i % 9, 1 + Math.floor(i / 9), function (slot) {
          slot.item = st.copy()
          if (a != 3) return
          var take = guard('take', function () {
            var f2 = factionOf(p)
            if (!f2 || f2.id != f.id || myAccess(f2, factionNode(server, f.id), t) != 3) { closeGui(p); return }
            if (takenToday(fnode, uuidOf(p), t) >= lim) {
              tell(server, p.username, [{ text: 'You\'ve taken your ' + lim + ' stacks for today from this tab.', color: 'red' }]); return
            }
            var real = entry.c.getItem(i)                // the live stack, so two people can't take the same one
            if (real.isEmpty()) { openWithdraw(p, f, t); return }
            var got = entry.c.removeItem(i, real.count)
            var n = got.count, name = String(got.hoverName.getString())
            p.give(got)
            addTaken(fnode, uuidOf(p), t, 1)
            log(server, f.id, t, p.username, 'took', n, name)
            sound(server, p, 'minecraft:entity.item.pickup')
            openWithdraw(p, f, t)
          })
          slot.leftClicked = take; slot.shiftLeftClicked = take; slot.rightClicked = take
        })
      })(i)
      button(gui, 8, 0, icon('minecraft:barrier', 1, 'Close', 'red', []), function () { closeGui(p) })
    })
  }

  function showLog(p, f) {
    var server = p.server, fTabs = tabsOwned(factionNode(server, f.id), false)
    closeGui(p)
    tell(server, p.username, [{ text: '--- ' + f.name + ' Vault Log ---', color: 'gold' }])
    for (var t = 0; t < fTabs; t++) {
      var lines = logLines(server, f.id, t, 10)
      tell(server, p.username, [{ text: 'Tab ' + (t + 1) + (lines.length ? ':' : ': nothing yet'), color: 'aqua' }])
      lines.forEach(function (l) { tell(server, p.username, [{ text: '  ' + l[0], color: l[1] == 'red' ? 'red' : 'green' }]) })
    }
  }

  function openPerms(p, f) {
    var server = p.server, fnode = factionNode(server, f.id), fTabs = tabsOwned(fnode, false)
    if (!factionOf(p) || !factionOf(p).owner) return
    p.openChestGUI(titled('\uE104', 'Member Permissions', 'gold'), 6, function (gui) {
      gui.playerSlots = false
      button(gui, 0, 0, icon('minecraft:arrow', 1, 'Back', 'yellow', []), function () { openBank(p) })
      button(gui, 8, 0, icon('minecraft:book', 1, 'How this works', 'gold', [
        'Row 2: what members may do with each tab.', 'Row 3: how many stacks a member may take', 'from a tab each day (when allowed).',
        '', 'Co-leaders always have full access.', 'Allies have no access.']))
      for (var t = 0; t < 6; t++) (function (t) {
        if (t >= fTabs) { button(gui, 1 + t, 1, icon('minecraft:barrier', 1, 'Tab ' + (t + 1) + ' - not unlocked', 'darkGray', [])); return }
        var a = access(fnode, t), lim = limit(fnode, t)
        button(gui, 1 + t, 1, icon('minecraft:trial_key', t + 1, 'Tab ' + (t + 1), 'aqua', []))
        button(gui, 1 + t, 2, icon(ACCESS[a][1], 1, 'Members: ' + ACCESS[a][0], ACCESS[a][2], [['Left-click: next', 'green'], ['Right-click: previous', 'aqua']]),
          function () { fnode.putInt('a' + t, (a + 1) % ACCESS.length); openPerms(p, f) },
          function () { fnode.putInt('a' + t, (a + ACCESS.length - 1) % ACCESS.length); openPerms(p, f) })
        button(gui, 1 + t, 3, icon('minecraft:paper', lim, 'Daily limit: ' + lim + ' stacks', 'yellow',
          ['Only used with "Deposit + daily withdraw".', ['Left-click: +1', 'green'], ['Right-click: -1', 'aqua']]),
          function () { fnode.putInt('l' + t, Math.min(64, lim + 1)); openPerms(p, f) },
          function () { fnode.putInt('l' + t, Math.max(1, lim - 1)); openPerms(p, f) })
      })(t)
    })
  }

  // ---------- events ----------
  // the spawn claim blocks clicking most blocks; let players use the Vault's counter blocks
  ServerEvents.tags('block', function (e) { e.add('ftbchunks:interact_whitelist', 'minecraft:vault') })
  BlockEvents.rightClicked('minecraft:vault', function (e) {
    var open = guard('vault click', function () {
      var p = e.player, sp = e.level.getSharedSpawnPos(), b = e.block
      if (String(e.level.dimension) != 'minecraft:overworld') return false
      if (Math.abs(b.x - sp.x) > VAULT_RANGE || Math.abs(b.z - sp.z) > VAULT_RANGE) return false
      if (String(e.hand) == 'MAIN_HAND') openBank(p)
      return true
    })()
    if (open) e.cancel()
  })
  // ---------- the bankers ----------
  function summonBankers(server) {
    Object.keys(BANKERS).forEach(function (k) {
      var b = BANKERS[k]
      var name = JSON.stringify([{ text: b.name, color: b.color, bold: true }, { text: ' - ' + b.title, color: 'gray', bold: false }])
      server.runCommandSilent('execute in minecraft:overworld at @e[type=minecraft:marker,tag=dw_banker_' + k + ',limit=1]' +
        ' unless entity @e[type=minecraft:villager,tag=dw_banker_' + k + ',distance=..3] run summon minecraft:villager ~ ~ ~ ' +
        '{NoAI:1b,Invulnerable:1b,PersistenceRequired:1b,Silent:1b,CanPickUpLoot:0b,Rotation:[45f,0f],Tags:["dw_banker","dw_banker_' + k + '"],' +
        "CustomName:'" + name + "',CustomNameVisible:1b," +
        'VillagerData:{profession:"dwquests:' + k + '_banker",level:5,type:"minecraft:plains"}}')
      // one banker per desk: remove copies that wandered off or doubled up
      server.runCommandSilent('execute in minecraft:overworld at @e[type=minecraft:marker,tag=dw_banker_' + k + ',limit=1]' +
        ' run kill @e[type=minecraft:villager,tag=dw_banker_' + k + ',distance=3..]')
    })
  }
  // hover effects: each banker floats on a jetpack over a glowing pad, in their own colours (Nyx cyan, Orion amber).
  // The bankers face south-west, so their jetpacks are on the north-east side (+x, -z).
  // Jetpack exhaust: two nozzles on the pack (behind the shoulders, ^ = turned with the banker), each with
  // a bright core flame fired straight down, a two-colour plume streaming onto the pad, then smoke and sparks
  // where it hits. [every n ticks, particle]
  function jets(core, from, to, glow, smoke, spark) {
    var L = [], N = ['^0.14 ^0.95 ^-0.36', '^-0.14 ^0.95 ^-0.36']
    N.forEach(function (n) {
      L.push([2, core + ' ' + n + ' 0 -1 0 0.09 0'])                                         // core jet, fired down
      L.push([2, 'minecraft:dust_color_transition{from_color:' + from + ',to_color:' + to + ',scale:0.9} ' +
                 n.replace('^0.95', '^0.62') + ' 0.03 0.22 0.03 0 3'])                    // the plume
    })
    L.push([4, glow + ' ^ ^0.3 ^-0.3 0.1 0.15 0.1 0 2'])                                    // heat haze under the pack
    L.push([6, smoke + ' ~ ~0.05 ~ 0.25 0.02 0.25 0.01 2'])                                // smoke rolling off the pad
    L.push([4, 'minecraft:dust{color:' + to + ',scale:1.3} ~ ~0.08 ~ 0.3 0.01 0.3 0 3'])       // splash glow on the pad
    L.push([30, spark + ' ~ ~0.15 ~ 0.25 0.05 0.25 0.02 2'])                               // the odd spark
    return L
  }
  var HOVER = {
    personal: jets('minecraft:soul_fire_flame', '[0.85,1.0,1.0]', '[0.2,0.75,1.0]', 'minecraft:dust{color:[0.5,0.95,1.0],scale:0.6}',
                   'minecraft:white_smoke', 'minecraft:end_rod'),
    faction: jets('minecraft:flame', '[1.0,0.92,0.45]', '[1.0,0.45,0.1]', 'minecraft:dust{color:[1.0,0.7,0.25],scale:0.6}',
                  'minecraft:smoke', 'minecraft:lava')
  }
  var bankerTick = 0
  ServerEvents.tick(function (e) {
    ++bankerTick
    if (bankerTick % 2 == 0) guard('hover', function () {
      Object.keys(HOVER).forEach(function (k) {
        HOVER[k].forEach(function (pt) {
          if (bankerTick % pt[0] != 0) return
          e.server.runCommandSilent('execute in minecraft:overworld as @e[type=minecraft:villager,tag=dw_banker_' + k + ',limit=1] at @s run particle ' + pt[1])
        })
      })
    })()
    if (bankerTick % 600 != 20) return                 // every 30 seconds (and once just after start-up)
    guard('bankers', function () { summonBankers(e.server) })()
  })
  var talk = guard('banker', function (e, target) {
    var p = e.player, kind = target.tags.contains('dw_banker_personal') ? 'personal' : 'faction', b = BANKERS[kind]
    if (String(e.hand) != 'MAIN_HAND') return
    lastDesk[p.username] = kind
    p.server.runCommandSilent('title ' + p.username + ' actionbar ' + JSON.stringify([{ text: b.name + ': ', color: b.color },
      { text: b.lines[Math.floor(Math.random() * b.lines.length)], color: 'gray', italic: true }]))
    openBank(p, kind)
  })
  ItemEvents.entityInteracted(function (e) {
    var target = e.target
    if (!target || !target.tags || !target.tags.contains('dw_banker')) return
    talk(e, target)
    e.cancel()                                           // never the villager trade screen
  })

  PlayerEvents.inventoryClosed(function (e) { guard('closed', function () { finish(e.player) })() })
  PlayerEvents.loggedOut(function (e) { guard('logout', function () { finish(e.player) })() })

  ServerEvents.commandRegistry(function (event) {
    var Commands = event.commands
    // ops only: open the Vault menu anywhere (for testing and support)
    event.register(Commands.literal('dwbank').requires(function (s) { return s.hasPermission(2) }).executes(function (ctx) {
      try { var p = ctx.source.player; if (p) { delete lastDesk[p.username]; openBank(p, null) } } catch (err) { console.error('[dw_bank] /dwbank: ' + err) }
      return 1
    }))
  })
})()
