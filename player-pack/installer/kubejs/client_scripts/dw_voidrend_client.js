// Event Horizon - the look of a Voidrend sword in your inventory (player pack: kubejs/client_scripts/dw_voidrend_client.js)
//
// For any item enchanted with dwquests:voidrend (the Hollow Merchant's sword enchant):
//   - in inventory and chest windows and on the hotbar: a pulsing void aura with a black-hole core behind the item, and violet sparks over it
//   - its tooltip: a violet-to-black frame, the name in light purple, a flavour line and a "VOID-TOUCHED" rarity line
// The slash, the charge and the particles on the blade come from the server (dw_voidrend.js); this is only the inventory look.
// Plain ES5 (var / function), every handler guarded so a mistake here can never break a screen.

(function () {
  var ID = 'dwquests:voidrend'
  var J = {}
  try {
    J.DC = Java.loadClass('net.minecraft.core.component.DataComponents')
    J.Comp = Java.loadClass('net.minecraft.network.chat.Component')
  } catch (e) { console.error('[dw_voidrend] client classes: ' + e); return }

  var seen = {}
  function guard(name, fn) {
    return function (ev) {
      try { fn(ev) } catch (err) { if (!seen[name]) { seen[name] = 1; console.error('[dw_voidrend] ' + name + ': ' + err) } }
    }
  }
  // the enchantment's level on a stack (also on enchanted books, so the Merchant's books get the look too)
  function levelOf(stack) {
    if (!stack || stack.isEmpty()) return 0
    var comps = [J.DC.ENCHANTMENTS, J.DC.STORED_ENCHANTMENTS]
    for (var c = 0; c < comps.length; c++) {
      var en = stack.get(comps[c])
      if (!en || en.isEmpty()) continue
      var it = en.keySet().iterator()
      while (it.hasNext()) {
        var h = it.next(), k = h.unwrapKey()
        if (k.isPresent() && String(k.get().location()) == ID) return en.getLevel(h)
      }
    }
    return 0
  }

  // ---- the aura: 8 frames of a 20x20 pulse, worked out once as [x, y, argb] pixels ----
  var FRAMES = []
  for (var f = 0; f < 8; f++) {
    var pulse = 0.5 + 0.5 * Math.sin(f / 8 * 2 * Math.PI), px = []
    for (var y = 0; y < 20; y++) for (var x = 0; x < 20; x++) {
      var d = Math.sqrt((x - 9.5) * (x - 9.5) + (y - 9.5) * (y - 9.5))
      var ring = Math.max(0, 1 - Math.abs(d - (6.6 + pulse)) / 1.1)
      var glow = Math.pow(Math.max(0, 1 - d / (9.5 + pulse)), 1.1)
      var core = Math.pow(Math.max(0, 1 - d / 3.6), 0.7)
      var r = 110 * glow + 210 * ring, g = 25 * glow + 130 * ring, b = 190 * glow + 255 * ring
      var a = Math.min(255, 255 * glow + 200 * ring)
      if (core > 0) { r *= 1 - core; g *= 1 - core; b *= 1 - core; a = Math.min(255, a + 255 * core) }
      a = Math.round(a * 0.85)
      if (a < 8) continue
      px.push([x - 2, y - 2, ((a & 255) << 24 | (Math.min(255, Math.round(r)) << 16) | (Math.min(255, Math.round(g)) << 8) | Math.min(255, Math.round(b))) | 0])
    }
    FRAMES.push(px)
  }
  var SPARKS = []
  for (var s = 0; s < 5; s++) SPARKS.push({ x: 1 + Math.floor(Math.random() * 14), t0: Math.random() * 40,
    col: [0xE0B0FF, 0x9B30FF, 0xFFFFFF][s % 3] })

  function voidSlots(screen) {
    var out = [], slots = screen.getMenu().slots
    for (var i = 0; i < slots.size(); i++) {
      var sl = slots.get(i)
      if (!sl.isActive() || !sl.hasItem()) continue
      if (levelOf(sl.getItem())) out.push(sl)
    }
    return out
  }
  var cache = { screen: null, tick: -1, slots: [] }
  function slotsOf(screen) {                     // re-checked a few times a second, not every frame
    var t = Math.floor(Date.now() / 250)
    if (cache.screen !== screen || cache.tick !== t) { cache.screen = screen; cache.tick = t; cache.slots = voidSlots(screen) }
    return cache.slots
  }

  // behind the items (absolute screen coordinates)
  NativeEvents.onEvent('net.neoforged.neoforge.client.event.ContainerScreenEvent$Render$Background', guard('aura', function (ev) {
    var screen = ev.getContainerScreen(), gfx = ev.getGuiGraphics(), list = slotsOf(screen)
    if (!list.length) return
    var fr = FRAMES[Math.floor(Date.now() / 120) % 8], L = screen.getGuiLeft(), T = screen.getGuiTop()
    for (var i = 0; i < list.length; i++) {
      var ox = L + list[i].x, oy = T + list[i].y
      for (var k = 0; k < fr.length; k++) { var p = fr[k]; gfx.fill(ox + p[0], oy + p[1], ox + p[0] + 1, oy + p[1] + 1, p[2]) }
    }
  }))
  // over the items (coordinates relative to the window), lifted above the item models
  NativeEvents.onEvent('net.neoforged.neoforge.client.event.ContainerScreenEvent$Render$Foreground', guard('sparks', function (ev) {
    var screen = ev.getContainerScreen(), gfx = ev.getGuiGraphics(), list = slotsOf(screen)
    if (!list.length) return
    var now = Date.now() / 50
    gfx.pose().pushPose()
    gfx.pose().translate(0, 0, 400)
    for (var i = 0; i < list.length; i++) {
      var ox = list[i].x, oy = list[i].y
      for (var k = 0; k < SPARKS.length; k++) {
        var sp = SPARKS[k], t = (now + sp.t0 + i * 7) % 40
        if (t > 20) continue
        var a = Math.round(255 * (1 - Math.abs(t - 10) / 10)), yy = oy + 15 - Math.floor(t * 0.75)
        gfx.fill(ox + sp.x, yy, ox + sp.x + 1, yy + 1, ((a << 24) | sp.col) | 0)
      }
    }
    gfx.pose().popPose()
  }))

  // the hotbar: the aura is drawn just behind the item models (they sit higher up the depth range), sparks above them
  var MC = null
  try { MC = Java.loadClass('net.minecraft.client.Minecraft') } catch (e) { console.error('[dw_voidrend] no Minecraft class: ' + e) }
  var hot = { tick: -1, slots: [] }
  function hotbarSlots(player) {                // [index, item x offset] of hotbar slots holding a Voidrend item
    var t = Math.floor(Date.now() / 250)
    if (hot.tick === t) return hot.slots
    hot.tick = t; hot.slots = []
    var inv = player.getInventory()
    for (var i = 0; i < 9; i++) if (levelOf(inv.getItem(i))) hot.slots.push(-90 + i * 20 + 2)
    if (levelOf(player.getOffhandItem())) hot.slots.push(-91 - 26 + 3)
    return hot.slots
  }
  NativeEvents.onEvent('net.neoforged.neoforge.client.event.RenderGuiLayerEvent$Post', guard('hotbar', function (ev) {
    if (String(ev.getName()) != 'minecraft:hotbar' || !MC) return
    var mc = MC.getInstance(), player = mc.player
    if (!player || player.isSpectator() || mc.options.hideGui) return
    var xs = hotbarSlots(player)
    if (!xs.length) return
    var gfx = ev.getGuiGraphics(), cx = Math.floor(gfx.guiWidth() / 2), y = gfx.guiHeight() - 16 - 3
    var fr = FRAMES[Math.floor(Date.now() / 120) % 8], now = Date.now() / 50
    gfx.pose().pushPose()
    gfx.pose().translate(0, 0, 50)               // behind the items (drawn at +150), in front of the hotbar background
    for (var i = 0; i < xs.length; i++) {
      var ox = cx + xs[i]
      for (var k = 0; k < fr.length; k++) { var p = fr[k]; gfx.fill(ox + p[0], y + p[1], ox + p[0] + 1, y + p[1] + 1, p[2]) }
    }
    gfx.pose().translate(0, 0, 350)
    for (var j = 0; j < xs.length; j++) {
      for (var m = 0; m < SPARKS.length; m++) {
        var sp = SPARKS[m], t = (now + sp.t0 + j * 7) % 40
        if (t > 20) continue
        var a = Math.round(255 * (1 - Math.abs(t - 10) / 10)), yy = y + 15 - Math.floor(t * 0.75)
        gfx.fill(cx + xs[j] + sp.x, yy, cx + xs[j] + sp.x + 1, yy + 1, ((a << 24) | sp.col) | 0)
      }
    }
    gfx.pose().popPose()
  }))

  // the tooltip frame
  NativeEvents.onEvent('net.neoforged.neoforge.client.event.RenderTooltipEvent$Color', guard('frame', function (ev) {
    if (!levelOf(ev.getItemStack())) return
    ev.setBackground(0xF0050008 | 0)
    ev.setBorderStart(0xFF9B30FF | 0)
    ev.setBorderEnd(0xFF1A0033 | 0)
  }))
  // the tooltip text
  NativeEvents.onEvent('net.neoforged.neoforge.event.entity.player.ItemTooltipEvent', guard('tooltip', function (ev) {
    var stack = ev.getItemStack()
    if (!levelOf(stack)) return
    var lines = ev.getToolTip()
    // withColor(int) / setStyle: withStyle(ChatFormatting) is ambiguous to Rhino
    if (lines.size() > 0) lines.set(0, lines.get(0).copy().withColor(0xFF55FF))
    lines.add(J.Comp.literal('The void follows the cut.').withColor(0xAA00AA))
    lines.add(J.Comp.literal(''))
    var r = J.Comp.literal('\u2726 VOID-TOUCHED \u2726').withColor(0xE0B0FF)
    lines.add(r.setStyle(r.getStyle().withBold(true)))
  }))
})()
