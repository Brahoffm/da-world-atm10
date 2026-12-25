# Star Links

**An original mod by Da World Inc.** All rights reserved.

With 500 mods in one pack, two of them often want the same crafting grid, and many bring the same thing twice. Star Links sorts that out:

- **One grid, one result.** Most recipes only had to give up a few items (a plain bookshelf leaves the special woods to their own bookshelves); the others got a small change, such as a stick or a nugget.
- **Swap twins.** Where two mods bring the same thing, one is crafted and can be swapped for the other and back.
- **Shared parts.** Dusts, wires, an obsidian plate, silicon and two blocks that many mods need: one of each, ours, with the tags every mod asks for. Metals come from Stellar Ores.
- **One version of a part.** `pack-config/almostunified` holds the settings that make every recipe give our version; copy both files into the pack's `config/almostunified`. Things that only look alike keep to themselves (a list in `parts.py`).
- **Handy recipes.** Crops in a cloche, logs in a saw, old gear back into metal, ores in every crusher, and more. They are made by rules from what each mod says about itself, so new trees and crops join in by themselves.

The recipes are one data pack inside the mod (`src/main/resources/packs/without_atm`) that lies on top of every other mod's data. **It stays off while All the Tweaks is installed**, because such a pack still has its old scripts.

## Working on it
| | |
|---|---|
| `parts.py` | the shared parts: pictures, names, tags, merge settings. Run it first |
| `handy.py` | the rules for the handy recipes |
| `gen.py` | our decisions, and the search for clashes; writes every file |
| `../tools/recipe_audit.py` | reads all mods of the pack: which items lose their recipe, which recipes clash |

`python tools/recipe_audit.py scan` first, then `gen.py`. Don't edit the written files by hand.
