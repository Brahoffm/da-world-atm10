# Star Links

**An original mod by Da World Inc.** All rights reserved.

With 500 mods in one pack, two of them often want the same crafting grid, and many bring the same thing twice. Star Links sorts that out:

- **One grid, one result.** Most recipes only had to give up a few items (a plain bookshelf leaves the special woods to their own bookshelves); the others got a small change, such as a stick or a nugget.
- **Swap twins.** Where two mods bring the same thing, one is crafted and can be swapped for the other and back.
- **Metals** come from [Stellar Ores](../stellarores-mod), so copies in other mods step back.

It is one data pack inside the mod (`src/main/resources/packs/without_atm`) that lies on top of every other mod's data. **It stays off while All the Tweaks is installed**, because such a pack still has its old scripts.

## Working on it
| | |
|---|---|
| `gen.py` | our decisions, and the search for clashes; writes every file |
| `../tools/recipe_audit.py` | reads all mods of the pack: which items lose their recipe, which recipes clash |

`python tools/recipe_audit.py scan` first, then `gen.py`. Don't edit the written files by hand.
