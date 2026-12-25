# Stellar Ores

**An original mod of the Event Horizon pack.** All rights reserved.

Many mods bring their own version of the same metal. Stellar Ores is our own fix for that: one set of ores, metals, gems and alloys that the whole pack shares.

The code, art, recipes and ore placement were made for this mod. None of it is taken from another mod.

## Working with other mods
- Everything carries the shared `c:` tags, so any mod that asks for "a steel ingot" takes ours.
- We wrote recipes for the machines of other mods. They are in `src/main/resources/data/stellarores/recipe/compat`, one folder per mod, and only load when that mod is installed.

## Working with our own mods
- **Starwrought:** the Star Sieve and Meteor Drill find these ores, and the Alloy Fuser and Star Foundry make the alloys.
- **IronStar Industries:** iridium and platinum grow in the Shattered Belt, and the Event Horizon Guide has the chapters.

Both are optional.

## Where things are
| | |
|---|---|
| `src/main/java/.../Mat.java` | the list of materials, and where each one grows |
| `ore_art.py` | the ores, drawn by hand |
| `gen.py` | writes every texture, model, recipe, tag and world file |
| `guide.py` | the chapters in the Event Horizon Guide |
