// Event Horizon - modded villager jobs (Engineer, Network Tech, Technician) + the Vault's bankers  [version 6]
//
// An unemployed villager next to the workstation takes the job:
//   Engineer      - Create   Depot
//   Network Tech  - AE2      Inscriber
//   Technician    - Mekanism Metallurgic Infuser
// Trades, quests and the Hollow Merchant's visits run on the server.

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

  // The Hollow Mark, Emptiness, the Void Ingot and the Void Scythe moved into the Hollow Void mod in v6.
})()
