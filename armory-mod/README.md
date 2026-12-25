# Star Armory

**An original mod of the Event Horizon pack.** All rights reserved.

Four sets of late gear. The first three are made from the metals of the three giants, the last one melts all three around a Cosmic Black Hole. Each set has armor, robes, a main weapon, a bow, a shield, a mace, a universal tool and a spell book: 56 items.

The code, art, models and recipes were made for this mod. None of it is taken from another mod.

## Working with other mods
- Needs our own Starwrought and IronStar Industries, which make its materials.
- The robes and spell books feed Iron's Spells and Ars Nouveau, whichever of them is there. Neither is needed.

## Building
- `python gen.py` writes the names, item views, tags, recipes and guide pages.
- The models are drawn in code. Run `python design/serve.py`, open `http://127.0.0.1:8792/export.html` and call `await exportAll()` in its console. `await shots()` draws the result the way the game does, into `design/shots/`.
- `./gradlew jar -PdwPack=C:/path/to/mods`: a mods folder with the jars of Starwrought, Iron's Spells, Ars Nouveau and Curios, to compile against.

The build files started from the NeoForge project template (`TEMPLATE_LICENSE.txt`).
