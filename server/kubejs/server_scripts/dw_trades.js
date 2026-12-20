// Da World Inc. - trades for the Engineer (Create), Network Tech (AE2) and Technician (Mekanism) villagers.
// Goes in kubejs/server_scripts/. Server only: players don't need this file.
// Each level lists more trades than a villager gets; every villager picks 2 at random per level, like vanilla.
// Format: [cost, cost2 or null, result]. 'N item' means N of that item.
;(function () {
  const $BasicItemListing = Java.loadClass('net.neoforged.neoforge.common.BasicItemListing')
  const $VillagerTradesEvent = Java.loadClass('net.neoforged.neoforge.event.village.VillagerTradesEvent')
  const $BuiltInRegistries = Java.loadClass('net.minecraft.core.registries.BuiltInRegistries')
  const $ArrayList = Java.loadClass('java.util.ArrayList')

  const E = n => n + ' minecraft:emerald'
  const TRADES = {
    'dwquests:engineer': {
      1: [['10 create:andesite_alloy', null, E(1)], [E(1), null, '8 create:andesite_alloy'], [E(1), null, '8 create:shaft'], ['6 create:zinc_ingot', null, E(1)]],
      2: [[E(2), null, '4 create:brass_ingot'], [E(3), null, '2 create:electron_tube'], ['16 create:crushed_raw_iron', null, E(1)], [E(4), null, '1 create:wrench']],
      3: [[E(6), null, '1 create:precision_mechanism'], [E(5), null, '1 create:encased_fan'], [E(8), null, '1 create:empty_blaze_burner'], ['12 create:brass_ingot', null, E(2)]],
      4: [[E(16), null, '1 create:mechanical_arm'], [E(20), null, '1 create:rotation_speed_controller'], [E(12), null, '1 create:extendo_grip']],
      5: [[E(24), null, '1 create:blaze_burner'], [E(40), '1 minecraft:netherite_ingot', '1 create:netherite_backtank']],
    },
    'dwquests:network_tech': {
      1: [['8 ae2:certus_quartz_crystal', null, E(1)], [E(1), null, '8 ae2:fluix_glass_cable'], [E(1), null, '8 ae2:sky_stone_block'], ['6 ae2:silicon', null, E(1)]],
      2: [[E(4), null, '1 ae2:cell_component_4k'], [E(6), null, '1 ae2:meteorite_compass'], [E(2), null, '4 ae2:silicon'], [E(10), null, '1 ae2:charger']],
      3: [[E(12), null, '1 ae2:logic_processor_press'], [E(12), null, '1 ae2:calculation_processor_press'], [E(12), null, '1 ae2:engineering_processor_press'], [E(12), null, '1 ae2:silicon_press']],
      4: [[E(10), null, '1 ae2:cell_component_16k'], [E(8), null, '1 ae2:speed_card'], [E(16), null, '1 ae2:pattern_provider']],
      5: [[E(24), null, '1 ae2:cell_component_64k'], [E(32), null, '1 ae2:wireless_terminal']],
    },
    'dwquests:technician': {
      1: [['6 mekanism:ingot_osmium', null, E(1)], [E(1), null, '8 mekanism:salt'], [E(1), null, '3 mekanism:ingot_steel'], [E(2), null, '2 mekanism:basic_control_circuit']],
      2: [[E(3), null, '4 mekanism:enriched_carbon'], [E(4), null, '2 mekanism:alloy_infused'], [E(5), null, '1 mekanism:upgrade_speed'], ['8 mekanism:ingot_steel', null, E(1)]],
      3: [[E(8), null, '1 mekanism:upgrade_energy'], [E(6), null, '1 mekanism:configurator'], [E(10), null, '2 mekanism:alloy_atomic']],
      4: [[E(14), null, '1 mekanism:elite_control_circuit'], [E(12), null, '1 mekanism:upgrade_speed'], [E(16), null, '4 mekanism:alloy_atomic']],
      5: [[E(24), null, '1 mekanism:ultimate_control_circuit'], [E(40), null, '1 mekanism:jetpack']],
    },
  }
  // uses before restock, villager XP per trade, price multiplier - per level
  const USES = { 1: 16, 2: 12, 3: 8, 4: 6, 5: 3 }
  const XP = { 1: 2, 2: 5, 3: 10, 4: 15, 5: 30 }

  function stack(s) {
    var i = s.indexOf(' ')
    return Item.of(s.substring(i + 1), parseInt(s.substring(0, i)))
  }

  NativeEvents.onEvent($VillagerTradesEvent, event => {
    try {
      var profKey = String($BuiltInRegistries.VILLAGER_PROFESSION.getKey(event.getType()))
      var table = TRADES[profKey]
      if (!table) return
      var trades = event.getTrades()
      for (var lvl = 1; lvl <= 5; lvl++) {
        var list = trades.get(lvl)
        if (!list) { list = new $ArrayList(); trades.put(lvl, list) }
        ;(table[lvl] || []).forEach(t => {
          list.add(t[1]
            ? new $BasicItemListing(stack(t[0]), stack(t[1]), stack(t[2]), USES[lvl], XP[lvl], 0.05)
            : new $BasicItemListing(stack(t[0]), stack(t[2]), USES[lvl], XP[lvl], 0.05))
        })
      }
      console.info('[dw_trades] added trades for ' + profKey)
    } catch (err) {
      console.error('[dw_trades] failed: ' + err)
    }
  })
})()
