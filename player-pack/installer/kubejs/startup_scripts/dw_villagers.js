// Da World Inc. - modded villager jobs (Engineer, Network Tech, Technician) + the Vault's bankers  [version 6]
//
// INSTALL (every player AND the server need this exact file):
//   Put this file in   <your ATM10 instance>/kubejs/startup_scripts/dw_villagers.js
//   then restart Minecraft. Without it you'll be kicked with a registry mismatch error.
//   (The player zip also adds their outfits and names under kubejs/assets/dwquests.)
//
// An unemployed villager next to the workstation takes the job:
//   Engineer      - Create   Depot
//   Network Tech  - AE2      Inscriber
//   Technician    - Mekanism Metallurgic Infuser
// Trades, quests and the Hollow Merchant's visits run on the server.
// Version 2 adds the Hollow Merchant and his items: players on version 1 must update to join.
// Version 3 adds the Vault's two bankers, Nyx and Orion: players on version 2 must update to join.
// Version 4 adds the Void Ingot (the Void Metal for Silent Gear): players on version 3 must update to join.
// Version 5 adds the Void Scythe and its tool tier: players on version 4 must update to join.
// Version 6 moves the Hollow Mark, Emptiness, the Void Ingot and the Void Scythe into the Hollow Void mod (same ids):
//   players need the mod jar and this file together.

;(function () {
  const JOBS = [
    { id: 'engineer',     name: 'Engineer',     block: 'create:depot',                   sound: 'minecraft:entity.villager.work_toolsmith' },
    { id: 'network_tech', name: 'Network Tech', block: 'ae2:inscriber',                  sound: 'minecraft:entity.villager.work_cartographer' },
    { id: 'technician',   name: 'Technician',   block: 'mekanism:metallurgic_infuser',   sound: 'minecraft:entity.villager.work_armorer' },
  ]

  StartupEvents.registry('point_of_interest_type', event => {
    JOBS.forEach(j => {
      event.create('dwquests:' + j.id).block(j.block).maxTickets(1).validRange(1)
    })
  })

  StartupEvents.registry('point_of_interest_type', event => {
    // The Hollow Merchant never takes a job; this "workstation" is a block nobody can place.
    event.create('dwquests:hollow_merchant').block('minecraft:barrier').maxTickets(1).validRange(1)
  })

  StartupEvents.registry('villager_profession', event => {
    JOBS.forEach(j => {
      event.create('dwquests:' + j.id)
        .poiType('dwquests:' + j.id)
        .workSound(j.sound)
    })
    event.create('dwquests:hollow_merchant').poiType('dwquests:hollow_merchant').workSound('minecraft:entity.enderman.ambient')
    // The Vault's bankers never take a job either: they share the Hollow Merchant's unplaceable workstation
    event.create('dwquests:personal_banker').poiType('dwquests:hollow_merchant').workSound('minecraft:block.beacon.ambient')
    event.create('dwquests:faction_banker').poiType('dwquests:hollow_merchant').workSound('minecraft:block.beacon.ambient')
  })

  // The Hollow Mark, Emptiness, the Void Ingot and the Void Scythe moved into the Da World: Hollow Void mod in v6.
})()
