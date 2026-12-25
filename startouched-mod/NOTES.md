# Star Touched: where it stands

Version 0.1.0 came out with player pack v2.10. All 24 automatic checks pass, and the ships, Oru, the first star, the quests and the guide were tried in the full modpack. Not tried there yet: stars two to five and the awakening.

## Carry on on another computer
Needed: Git (with Git Bash) and a Java 21 JDK. Python with `numpy` and `pillow` only to change textures, recipes or texts.

    git clone https://github.com/Brahoffm/da-world-atm10.git
    cd da-world-atm10
    bash tools/test_startouched.sh          # builds the mods and runs the checks
    bash tools/test_startouched.sh tour     # opens a small test game; pictures land in startouched-mod/run/screenshots

While a test game loads, click nowhere outside its window.

## What is where
- `gen.py` writes every texture, model, recipe, tag, text and world file, with `texts.py` (names and texts), `guide.py` (guide chapters) and `keeper_art.py` (Oru). Change those, not the files they write.
- `design/ship_plan.py` writes the ship (`ship.bin`), from the drawing in `design/alien.py`.
- `check.py` checks that every text, texture and item exists.
- Java: `power` (stars and powers), `forge`, `oru` (guide, story, weapons being worked on), `ship`, `client`, `test`.
- Changed elsewhere: IronStar 0.4.1 shows the chapters in the Event Horizon Guide, and `tools/our_quests.py` has the Star Touched quests.

## Approved design
- An alien ship torn out of the void, in the Shattered Belt and over the outer End, only in new chunks. A guide of a unique race: no robot, and no ship from Earth.
- The Rift Forge fuses any mod's weapon with a singularity, up to five stars. The singularity used most sets the look. Later stars need IronStar metals, Void Ingots and a Rift boss relic.
- At five stars, Oru awakens the weapon with a Cosmic Singularity.

## Can still change
- Numbers: +8% damage a star, +60% awakened, 1/3/8/20/50 million FE.

## The ship's shape
The ship is drawn at two cells to a block. `ship/CarvedBlock.java` is a hull block with some of its eight corners missing; the ship uses 254 shapes of it to look round. It breaks into the whole block. End ships only appear where the ground stays below them.

## Rules for our mods
Nothing made by the ATM team. Don't name or compare with other mods in descriptions. New mods get chapters in the one Event Horizon Guide, quests, and recipes linked to our other mods (`_alone` files for packs without them). Never change ids in `tools/our_quests.py`.
