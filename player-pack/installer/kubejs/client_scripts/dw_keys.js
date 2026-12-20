// Da World Inc. - opens the Da World Menu when its key is pressed (see startup_scripts/dw_keys.js)
KeyBindEvents.pressed('dw_menu', event => {
  try { event.player.runCommand('dw') } catch (err) { console.error('[dw_keys] ' + err) }
})
