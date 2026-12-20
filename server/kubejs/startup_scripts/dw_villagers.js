// Da World Inc. - modded villager jobs (Engineer, Network Tech, Technician)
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
// Trades and daily quests run on the server, so they need nothing extra on your PC.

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

  StartupEvents.registry('villager_profession', event => {
    JOBS.forEach(j => {
      event.create('dwquests:' + j.id)
        .poiType('dwquests:' + j.id)
        .workSound(j.sound)
    })
  })
})()
