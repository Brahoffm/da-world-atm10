# Settings for the next pack

Put together by Event Horizon for the coming pack in which [Stellar Ores](../stellarores-mod) is the shared source of metals and gems. **Not for the current server.**

- `kubejs/data/*/neoforge/biome_modifier`: other mods' copies of the same ores no longer generate.
- `kubejs/data/*/recipe`: recipes of other mods that insisted on their own version of a metal. They belong to those mods; we only changed which version they give or take.
- `kubejs/data/ironstar`: IronStar's drills and the Worldeater bring up our metals. With IronStar 0.5.0 the Shattered Belt is the mining world, our own original work: its islands hold the ores of every world, those of other mods too.
- `config/almostunified`: our rules for which version wins, Star Links' shared parts included.
- `config/mysticalcustomization`: seeds of our own for things Mystical Agriculture has none for.
- `config/mekanismcovers.json`: turns off a way of drawing that crashes with the Sodium in this pack as soon as a world opens.
- Skill trees and their perks, Voidrend, the Void Mantle, the Hollow Gate and the villagers' houses: brought over from `server/` by `tools/next_ours.py`, with the ATM metals in them replaced by ours. It stops if one is left.
- `config/fancymenu`: the Event Horizon title and loading screens, drawn by `tools/make_brand.py` and then `DW_LOOK=next python tools/make_loading.py`.
- `kubejs/startup_scripts`, `server_scripts`, `client_scripts`, `assets`: the villager jobs, their trades and their looks.
- `config/ftbquests`: the quest book's own settings. The quests come from Star Charts.

Written by `tools/next_pack.py` (which also runs `tools/next_ours.py`), then `links-mod/parts.py`; don't edit by hand. The quests for Stellar Ores are in Star Charts (`charts-mod`).

Extreme Reactors keeps its own yellorite and yellorium, because they are part of its fuel system.

## Can everything be found early enough?
`tools/reach.py` works out the earliest place each item can come from, using every recipe of the running pack. Side routes such as bees, seeds and transmutation are left out. Run PackCheck of `stellarores-mod` on the pack first; it writes the two files the tool reads.

Result with IronStar 0.5.0 and Stellar Ores 0.1.0, without the ATM mods:
- Beltium is the only material that needs the Shattered Belt.
- Titanium ore grows only in the Belt, but titanium also comes out of bauxite, which is common in the Overworld.
- Platinum and iridium ore grow in the End and the Belt. Platinum is also a by-product of grinding nickel or osmium.
- Soulium is in the soulstone of the Nether.
- No recipe asks by name for a metal that Stellar Ores replaced.
