# Settings for the next pack

Put together by Da World Inc. for the coming pack in which [Stellar Ores](../stellarores-mod) is the shared source of metals and gems. **Not for the current server.**

- `kubejs/data/*/neoforge/biome_modifier`: other mods' copies of the same ores no longer generate.
- `kubejs/data/*/recipe`: recipes of other mods that insisted on their own version of a metal. They belong to those mods; we only changed which version they give or take.
- `kubejs/data/ironstar`: IronStar's drills and the Worldeater bring up our metals. With IronStar 0.5.0 the Shattered Belt is the mining world, our own original work: its islands hold the ores of every world, those of other mods too.
- `config/almostunified`: our rules for which version wins.
- `config/ftbquests`: the quests for Stellar Ores.

Written by `tools/next_pack.py` and `tools/our_quests.py`; don't edit by hand.

Extreme Reactors keeps its own yellorite and yellorium, because they are part of its fuel system.
