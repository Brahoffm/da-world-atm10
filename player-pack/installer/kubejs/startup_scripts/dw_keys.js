// Da World Inc. - the Da World Menu key (client side, part of the player pack)
// Adds "Open Da World Menu" to Options > Controls, under Da World Inc. Default key: ; (semicolon).
// The key just runs /dw, so the menu itself lives on the server (server_scripts/dw_menu.js).
KeyBindEvents.registry(event => {
  event.register('dw_menu').defaultKey('key.keyboard.semicolon').category('key.categories.daworld').inGame()
})
