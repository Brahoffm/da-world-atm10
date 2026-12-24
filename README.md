# Da World Inc. – ATM10 server files

Everything you need to play on the Da World Inc. server: what to install, the mods we added on top of ATM10, and the custom files that run the server.

<p align="center">
  <a href="https://github.com/Brahoffm/da-world-atm10/releases/latest/download/DaWorld-PlayerPack.zip">
    <img src="https://img.shields.io/badge/Download-Da%20World%20Player%20Pack-2ea44f?style=for-the-badge&logo=windows" alt="Download Da World Player Pack">
  </a>
</p>

**One-click setup (Windows):** download the pack above, extract it, and double-click `Install Da World Pack.bat`. It finds your ATM10 install, adds the villager files and the Da World menus, and downloads the required mods, including our own Hollow Void, Vault, Starwrought, IronStar Industries, Starhold and Star Touched mods (ours from this page's releases, Lucky Block from Modrinth, the rest from CurseForge). Every file is checked against the server's exact copy. Nothing is deleted; old versions of these mods go to a `mods_backup_daworld` folder.

**Base pack:** All the Mods 10 (ATM10) version 8.8 · Minecraft 1.21.1 · NeoForge 21.1.268

## Manual player setup

Only needed if you skip the one-click pack, or aren't on Windows.

1. Install **All the Mods 10, version 8.8** in CurseForge.
2. In CurseForge, right-click the modpack and choose **Open Folder**.
3. Download these mods (links below) and put the `.jar` files in the `mods` folder:
   - [Create Slice & Dice](https://modrinth.com/mod/slice-and-dice) 4.3.4
   - [Pufferfish's Skills](https://modrinth.com/mod/skills) 0.19.2
   - [Pufferfish's Attributes](https://modrinth.com/mod/attributes) 0.8.4
   - [Lucky Block](https://modrinth.com/mod/luckyblock) 0.5.0
   - **Da World: Hollow Void** 1.3.1: [`dwquests-1.3.1.jar`](https://github.com/Brahoffm/da-world-atm10/releases/download/v2.11/dwquests-1.3.1.jar) (our own mod)
   - **Starwrought** 1.2.0: [`starwrought-1.2.0.jar`](https://github.com/Brahoffm/da-world-atm10/releases/download/v2.11/starwrought-1.2.0.jar) (our own mod)
   - **IronStar Industries** 0.5.0: [`ironstar-0.5.0.jar`](https://github.com/Brahoffm/da-world-atm10/releases/download/v2.12/ironstar-0.5.0.jar) (our own mod)
   - **Star Touched** 0.2.0: [`startouched-0.2.0.jar`](https://github.com/Brahoffm/da-world-atm10/releases/download/v2.12/startouched-0.2.0.jar) (our own mod)
   - **Starhold** 0.2.1: [`starhold-0.2.1.jar`](https://github.com/Brahoffm/da-world-atm10/releases/download/v2.11/starhold-0.2.1.jar) (our own mod)
   - **Da World: The Vault** 1.0.0: [`dwvault-1.0.0.jar`](https://github.com/Brahoffm/da-world-atm10/releases/download/v2.2/dwvault-1.0.0.jar) (our own mod)
4. Download [`player/DWVillagers_Player.zip`](player/DWVillagers_Player.zip) and **extract it into the modpack folder** (the one with `mods`, `config` and `kubejs`). Afterwards this file must exist:
   `kubejs/startup_scripts/dw_villagers.js`
   - Shortcut: you can instead drop [`player/dw_villagers.js`](player/dw_villagers.js) straight into `kubejs/startup_scripts/`. That alone stops the join error; the zip adds the villager outfits and names too.
5. Fully close and relaunch Minecraft, then join.

### Optional (client only – your choice)

| Mod | What it does | Download |
| --- | --- | --- |
| ToroHealth Continued 1.4.0-beta | Health bars above mobs | [Modrinth](https://modrinth.com/mod/torohealth-continued) |
| DurabilityDisplay 2.1.1 | Durability % on hotbar items | [Modrinth](https://modrinth.com/mod/durability-display) |

## Common join errors

| Error says | Fix |
| --- | --- |
| `server send registries with unknown keys ... dwquests` | `dw_villagers.js` is missing from `kubejs/startup_scripts`, or the game was open when you added it. Check the path, then fully restart Minecraft. |
| Missing mods: `dwquests`, `dwvault`, `starwrought`, `ironstar`, `starhold`, `startouched`, `lucky`, `puffish_skills`, `puffish_attributes`, `sliceanddice` | Run the player pack again (v2.12 or later), or add the required mods from step 3. |
| Mod version mismatch | Your ATM10 or one of the added mods is a different version. Match the versions on this page. |

## Our own mods

Eight mods of our own. Seven run on this server; Stellar Ores is for our next pack. Click one to read about it.

<table>
<tr>
<td width="50%"><a href="#star-touched"><img src="images/mods/star_touched.png" alt="Star Touched"></a></td>
<td width="50%"><a href="#stellar-ores"><img src="images/mods/stellar_ores.png" alt="Stellar Ores"></a></td>
</tr>
<tr>
<td width="50%"><a href="#ironstar-industries"><img src="images/mods/ironstar.png" alt="IronStar Industries"></a></td>
<td width="50%"><a href="#starhold"><img src="images/mods/starhold.png" alt="Starhold"></a></td>
</tr>
<tr>
<td width="50%"><a href="#starwrought"><img src="images/mods/starwrought.png" alt="Starwrought"></a></td>
<td width="50%"><a href="#hollow-rift"><img src="images/mods/hollow_void.png" alt="Hollow Void"></a></td>
</tr>
<tr>
<td width="50%"><a href="#the-vault"><img src="images/mods/the_vault.png" alt="The Vault"></a></td>
<td width="50%"><a href="#what-we-added-to-atm10"><img src="images/mods/join_fix.png" alt="Join Fix"></a></td>
</tr>
</table>

### The Da World Guide

One book explains them. Craft the **Da World Guide** from a book and an iron nugget. Bookmarks on its left edge open IronStar Industries, Starhold, Starwrought, Hollow Void and Star Touched: 127 chapters with pictures, machines you can turn, parts lists, recipes and a search box. Sneak and right-click one of our machines with it to read about that one. The older Starwrought and Hollow Void guides open the same book at their own part.

![The Da World Guide, one page from each mod](images/guide_book.png)

## What we added to ATM10

| Addition | Type | Server | Players |
| --- | --- | --- | --- |
| [Create Slice & Dice](https://modrinth.com/mod/slice-and-dice) 4.3.4 | Mod | Yes | Required |
| [Pufferfish's Skills](https://modrinth.com/mod/skills) 0.19.2 | Mod – skill trees | Yes | Required |
| [Pufferfish's Attributes](https://modrinth.com/mod/attributes) 0.8.4 | Mod – skill trees | Yes | Required |
| [Lucky Block](https://modrinth.com/mod/luckyblock) 0.5.0 | Mod | Yes | Required |
| **Da World: Hollow Void** 1.3.1 (`dwquests-1.3.1.jar`, our own mod, source in `mod/`) | Mod – the Da World Menu and Esc menu, update notices, the Hollow Merchant and his shop, the Hollow Rift with three weekly bosses (the Unmade, the Devourer, the Echo), the Hollow dimension and its gate, the Void Ingot and Void Metal, the Hollow Mark, the Hollow Seal, Emptiness and the Hollow Void Guide | Yes | Required (player pack v2.11) |
| **Da World: The Vault** 1.0.0 (`dwvault-1.0.0.jar`, our own mod, source in `vault-mod/`) | Mod – the Vault: Nyx and Orion, personal banks and faction vaults | Yes | Required (player pack v2.2) |
| **Starwrought** 1.2.0 (`starwrought-1.2.0.jar`, our own mod, source in `machines-mod/`) | Mod – our own tech-and-magic machines, singularities and cosmic gear, with quests | Yes | Required (player pack v2.11) |
| **IronStar Industries** 0.5.0 (`ironstar-0.5.0.jar`, our own mod, source in `ironstar-mod/`) | Mod – resource generation from the first scan to three giant machines, with its own metals, circuits, fuels, reactors and the Shattered Belt dimension. Also holds the Da World Guide, the book about all our mods | Yes | Required (player pack v2.11) |
| **Star Touched** 0.2.0 (`startouched-0.2.0.jar`, our own mod, source in `startouched-mod/`) | Mod – alien ships in the Shattered Belt and the End, their keeper Oru, and the Rift Forge, which fuses weapons with singularities | Yes | Required (player pack v2.11) |
| **Starhold** 0.2.1 (`starhold-0.2.1.jar`, our own mod, source in `starhold-mod/`) | Mod – storage and transport: four self-building silos, drums, shuttle docks and conveyors in five speeds | Yes | Required (player pack v2.11) |
| **Da World: Join Fix** 1.0.0 (`dwnetfix-1.0.0.jar`, our own mod, source in `netfix-mod/`) | Mod – splits join data that is over Minecraft's 2 MB limit, which dropped players with "Packet too large" | Yes | Not needed (server only) |
| `dw_villagers.js` (version 6) | Script – Engineer, Network Tech, Technician and the Vault's two bankers as villager jobs (the items moved into the Hollow Void mod) | Yes | Required |
| `dw_trades.js` | Script – trades for the three villagers | Yes | Not needed |
| `skilltrees_perks.js` | Script – skill tree perk effects | Yes | Not needed |
| `SkillTrees.zip` | Datapack – Combat, Mining, Movement, Energy, Farming & Food trees | Yes | Not needed |
| `DWVillagers.zip` | Datapack – villager workshops in villages | Yes | Not needed |
| `SpawnHub.zip` | Datapack – floating island spawn with four themed hubs, the Vault and the portal | Yes | Not needed |
| `HollowMerchant.zip` | Datapack – the Hollow Gate fight | Yes | Not needed |
| `dw_void_mantle.js` | Script – the Void Mantle cosmetic (100 sigils from the Hollow Merchant) | Yes | Not needed |
| `dw_execute_fx.js` | Script – the Execute perk's void beam and tendril (skill trees) | Yes | Not needed |
| `Voidrend.zip` | Datapack – the Voidrend sword enchantment, I–III (needs a restart the first time) | Yes | Not needed |
| `dw_voidrend.js` | Script – Voidrend's charge, void slash and blade effects | Yes | Not needed |
| `dw_voidrend_client.js` | Client script – Voidrend's inventory and hotbar aura and its tooltip | No | Optional (player pack) |

### Custom villagers

| Villager | Mod | Workstation block |
| --- | --- | --- |
| Engineer | Create | Depot |
| Network Tech | Applied Energistics 2 | Inscriber |
| Technician | Mekanism | Metallurgic Infuser |

Place the workstation next to an unemployed villager (not a nitwit). Workshops for each one also generate in new villages.

### Hollow Rift

A void gate on a ledge past the spawn island's west edge leads to the Hollow, a dimension of its own. Three bosses take turns, one a week: the Unmade, the Devourer and the Echo. Step onto the arena and the week's boss wakes after 10 seconds, with +50% health for each extra player on the arena. Everyone who fought gets 6 Hollow Sigils, once a week (resets Monday). Ten seconds after the kill everyone is sent home and the arena rebuilds itself.

- Build once: `/function dwrift:build_arena` and `/function dwrift:build_ledge`. `/function dwrift:remove_ledge` puts the island back.
- Admins: `/hollowrift status`, `/hollowrift reset`, `/hollowrift unclaim`.
- Rebuild the datapack with `tools/make_rift_pack.py`.

![The three Rift bosses](images/rift_bosses.png)

### Skill trees

Five trees, 310 skills in total. When Execute procs, a void beam hits the mob and a crying-obsidian tendril erupts beside it and stabs it (`dw_execute_fx.js`, at most once a second per player; design in `tools/execute_fx.py`). Skill points come at 35% of the default rate, so every level costs about 2.86× the XP.

### Spawn hub

The spawn floats high above the world: a main dome (meadow, the portal to the wild, the spawn waystone) linked by glass tunnels to four themed hubs: Frost (north), Mushroom (east), End (south) and Nether (west), plus the Vault (north-east). Empty pads at the other corners leave room for future hubs.

![Spawn hub](images/spawnhub.png)

### The Vault

The bank, north-east of spawn. Two void astronauts keep your items safe in the void:

- **Nyx, the Personal Banker:** your own bank. Tab 1 (27 slots) is free; up to 6 tabs, each costing more: 8 Netherite Blocks, 16 Allthemodium Ingots, 32 Vibranium–Allthemodium Alloy Ingots, 64 Unobtainium–Vibranium Alloy Ingots, then 1 ATM Star.
- **Orion, the Faction Banker:** a shared vault for your faction (an FTB Teams party). Up to 6 tabs of 45 slots at 5× the cost; the first costs 5 Diamond Blocks. The leader (party owner) and co-leaders (officers) buy tabs; the leader chooses what members may do with each tab, from view only to a daily withdraw limit or full access. Every deposit and withdrawal is logged.

Every tab takes any item. Right-click a banker, or a vault block on their counter, to open your bank; hold the button on a locked tab's vault door to unlock it. It only opens at the Vault, so carrying loot home still takes a trip. Start a faction with `/ftbteams party create <name>`.

The Vault is its own mod (`vault-mod/`). It reads the banks the old `dw_bank.js` script saved, so nothing was lost in the move; it won't run the bank while that script is still in `kubejs/server_scripts`. Admins: `/dwbank` and `/dwbank faction` open a bank from anywhere, `/dwbank place` puts the bankers back, `/dwbank orphans` lists vaults whose faction is gone, and `/dwbank assign <vault id> <player>` gives one to that player's faction.

![The Vault](images/vault.png)

![Nyx and Orion](images/bankers.png)

![The bank windows](images/bank_window.png)

### The Hollow Merchant

A wandering merchant who visits one of the four spawn hubs every other day. Each visit he asks for one mid-to-endgame item. Right-click him to open his window: hand over what he seeks for Hollow Sigils and a skill point (you pick the tree), and spend sigils on his wares. He sells the **Hollow Seal** (8 Sigils) for the void gear, and also asks for Starwrought items. Type `/hollow` to see if he's here today.

![The Hollow Merchant's window](images/hollow_window.png)

The Da World Guide explains him, the Rift's bosses and the void gear, under the Hollow Void bookmark.

#### Voidrend

The Merchant is the only source of **Voidrend**, a sword enchantment (it is not in the enchanting table, loot or villager trades). He sells the books in order: I for 20 sigils, II for 35, III for 50, and III again for more swords. Put a book on any sword at an anvil.

- Each melee hit on a mob charges it (10% / 12.5% / 16.7% by level, at most once every half second). The charge shows in the action bar.
- At 100%, the next swing unleashes a void crescent: at a mob, at the air or at a block, so it works as a ranged opener. It widens to 5 blocks, flies 20 blocks, and hits every mob it passes for 150% / 200% / 250% of your attack damage. It stops at walls, breaks no blocks, and never hits players, pets, villagers or armor stands.
- A Voidrend sword sheds dark motes while held (sparks when charged), leaves a dark arc on each swing, and mobs it kills collapse in a violet implosion. Everyone sees these.
- With the player pack's `dw_voidrend_client.js`, the sword (and the Merchant's books) also get a pulsing void aura in inventories and on the hotbar, and a void-framed tooltip with a VOID-TOUCHED line.

Design and previews: `tools/slash_fx.py` (the slash) and `tools/voidrend_ui_mock.py` (the inventory look). `tools/make_voidrend_pack.py` builds `Voidrend.zip`.

### The Void Metal

An end-game Silent Gear metal, the strongest in the pack. A **Void Ingot** is forged in Starwrought's Star Forge from 1 Hollow Seal, 2 Hollow Marks, 8 Void Alloy, 4 echo shards, 2 Rift Essence and 1 Star Core. JEI and the Da World Guide show the pattern. (If Hollow Void runs without Starwrought, the old crafting table recipe is used.)

| | Void Metal | Uru Metal | Unobtainium |
| --- | --- | --- | --- |
| Attack damage | 43 | 35 | 35 |
| Attack speed | 18.5 | 18 | 18.2 |
| Durability | 16,000 | 15,000 | 9,500 |
| Magic damage | 12 | 11 | – |
| Rarity | 230 | 200 | 99 |

Traits: Malleable V and Void Ward (saves you from falling into the void); the rod adds Hard V. It works in the Metal Alloyer: an alloy is the average of its metals times synergy, which drops with the rarity gap, so **Uru + Void** (about 45 damage) is the best alloy in the pack, while Void + Unobtainium (about 41) is worse than pure Void. These alloy numbers are estimates from Silent Gear's formula.

The Void Ingot comes from the Hollow Void mod. `tools/make_void_metal_pack.py` builds `VoidMetal.zip`; `tools/void_metal_mock.py` draws the ingot and the previews.

### Da World menus

The player pack (v1.3 or later) replaces ATM10's title screen, loading screen and Esc menu with Da World ones.

- **Title screen:** the spawn floats gently above the clouds. Every minute the Hollow Merchant drops by in 3D: he winks, then warps into his void. Twenty seconds later Nyx and Orion dive in on their jetpacks, wave, spin together and blast off into the distance. **Join Da World** connects straight to the server, and the line under it shows whether the server is online, how many players are on and the ping.
- **Loading screen:** the Da World logo and progress bar over the spawn island, with Nyx, Orion and the Hollow Merchant, a tip, and cards for the Vault, the Hollow Merchant and the Da World Menu.
- **Esc menu:** your usual buttons, a gold **Da World Menu** button, and a "Right now" card: who's online, where the Hollow Merchant is, this week's Rift boss and your sigils.
- **Update notices:** the title screen tells you when a newer player pack is out, and **What's new** shows the release notes.

![Title screen](images/title_screen.png)

![Loading screen](images/loading_screen.png)

**The Da World Menu** opens with the **;** key, the gold button in the Esc menu, or `/dw` in chat. From it you can travel to spawn, any of the four hubs, your home or the wild (stand still for 3 seconds; 30-second cooldown), read the rules, the update log and the quest villager jobs, see where the Hollow Merchant is today and this week's Rift boss, and check your skill points and Hollow Sigils. Hover a dome on the map to read about it; click it to travel. Server owners edit the rules in `config/dwquests-menu.toml` on the server. You can change the key in Options › Controls › Key Binds, under "Da World Inc.".

![Da World Menu](images/dw_menu.png)

![Esc menu](images/pause_menu.png)

To go back to ATM10's own menus, move the files from `mods_backup_daworld/fancymenu_atm10` in your ATM10 folder back into `config/fancymenu/customization`, and delete the `daworld_` files there.

### IronStar Industries

Our own resource mod, from the first scan to three giant machines. You need it to join; the player pack (v2.12 or later) installs it.

- **Starting out:** scan chunks for what lies below, find Seep, and use it to turn iron into the mod's first own metal.
- **Mid game:** drills, separators, generators, circuits, conveyors and survey stations, then reactors and Sunmelt, a lava far hotter than lava.
- **End game:** three giants that build themselves in stages: the Leviathan (offshore oil), the Worldeater (digs in the Shattered Belt, a dimension of its own) and the Faultbreaker (fracking rig). Each works alone, takes add-on rooms with circuits that stay for good, and burns catalysts such as Void Ingots for rare finds.
- **A place to dig:** the Shattered Belt is our own mining world. Pieces of an Overworld, its deep rock, a Nether and an End drift there, each with the ores of its world, and far more of them than at home. The Worldeater digs up what its island is made of. The islands grow in areas nobody has visited yet.

![IronStar Industries: first rigs, reactors, the three giants and the Launch Gate](images/ironstar.png)

![The lost islands of the Shattered Belt: Lost Meadow, Lost Depths, Lost Nether and Lost End](images/lost_islands.png)

The Da World Guide has 60 illustrated chapters on it, from the first hour to the last giant, with every parts list. JEI shows every recipe, and the advancements lead you through in order.

### Star Touched

Our own mod for the weapons you already have. You need it to join; the player pack (v2.11 or later) installs it.

- **The ships:** alien ships, torn out of the void, hang in the Shattered Belt and over the outer End, in areas nobody has visited yet. A Rift Compass leads you to one and takes you aboard.
- **Oru:** the keeper, last of the Sereth. Oru tells you about the ship, gives you tasks and has a use for your spare finds.
- **The Rift Forge:** the black hole aboard fuses a sword, axe, bow or other weapon with a singularity. Each star adds damage and a power, up to five stars. Each of the five kinds of singularity offers four powers, such as Arc, Midas and Starfall. You pick one, and it's stronger the more often the singularity was stepped up. The power you picked most decides how the weapon glows.
- **Awakening:** at five stars, Oru awakens the weapon with a Black Hole. An awakened weapon can open a black hole of its own.

The later stars need metals from IronStar Industries, Void Ingots and a relic from a Rift boss. The Da World Guide has 13 chapters on it, and the quest book a chapter of its own.

![Star Touched: a ship in the Shattered Belt, one in the End, the forge room with Oru, and talking to Oru](images/star_touched.png)

### Stellar Ores

Our own ores and metals, made for our next pack. **It isn't on the server, and you don't need it to join.** Don't add it to your ATM10 yet: you would get every ore twice.

Many mods bring their own version of the same metal. This is our own fix: one set that the whole pack shares, so a steel ingot is a steel ingot in every recipe. It works with the machines of other mods and with our own.

- **17 ores, each with its own look:** ruby breaks out in jagged clusters, sapphire in long columns, nickel in fine golden needles, and uranium glows. They grow in the Overworld, the Nether, the End and the Shattered Belt.
- **A place to dig:** in the next pack the Shattered Belt becomes our own mining world, made by us from the ground up. Pieces of an Overworld, its deep rock, a Nether and an End drift there, each with the ores of its world, and the Worldeater digs up what its island is made of.
- **Fallen stars:** craters with a Star Heart in the middle. After dark a thin golden light rises from them.
- **9 alloys**, from bronze and steel to enderium, with plates, gears, rods and dusts for every metal.
- **The Star Hammer** makes parts by hand before you have a machine.
- **With our own mods:** Starwrought's Star Sieve and Meteor Drill find these ores, its Alloy Fuser and Star Foundry make the alloys, and the Da World Guide has the chapters.

![Stellar Ores: the ores by day and in the dark, a fallen star and its light at night](images/stellar_ores.png)

![The Shattered Belt as a mining world: a green island, one of deep rock, a red one and a pale one](images/lost_islands.png)

Not released yet: it stays on the `stellar-ores` branch, out of the downloads and off the server, until the new pack is ready. Source in `stellarores-mod/`, settings for the next pack in `next-pack/`.

### Starhold

Our own storage and transport mod, for the liquids, gases and singularities of IronStar and Starwrought. You need it to join; the player pack (v2.11 or later) installs it.

- **Silos:** place a Silo Controller, pick plain, gas, hot or cold and bring the parts; it builds itself on 11 by 11 blocks. They hold 125,000 to 500,000 buckets, four times that with a Stellar Upgrade Kit.
- **Shuttle docks:** link docks with a Dock Key and shuttles fly items, liquids, gas and power between them. Flight chips set how far.
- **Conveyors:** five speeds, ramps, a splitter and a sorter. Right-click a placed dock or conveyor with a better one to swap it.
- **Drums, drum racks and singularity stands** for the smaller jobs.

![Starhold: the four silos, shuttles, conveyors and drums](images/starhold.png)

### Starwrought

Our own machines mod, part tech and part magic. You need it to join; the player pack (v2.11 or later) installs it.

- **Starting out:** the Star Sieve shakes ores and Stardust out of cobblestone, gravel or sand. Then come the Solar Kiln, the Meteor Drill (different finds in the Overworld, the Nether and the End) and the Biodome.
- **Mid game:** the Alloy Fuser, Star Cell, Star Foundry and Salvage Beacon.
- **Very late game:** the Void Collector, Singularity Press, Soul Lantern, Rift Extractor, Hollow Reactor and Star Forge, singularities up to the Cosmic Black Hole, and cosmic tools and armor. The Hollow Rift's three bosses drop relics for it.
- **Built with IronStar parts:** from the Meteor Drill on, the bigger machines need drill heads, circuits, pistons and cells from IronStar Industries. In return, the controllers of its three giants need Starwrought alloys.

The small machines are single blocks and the big ones are multiblocks. You choose what goes in and out of each side. The Da World Guide explains everything in order, and JEI shows the whole machine on its recipe pages. The quest book has a section of its own for our mods, Da World Inc.: 52 quests for Starwrought, and chapters for IronStar Industries, Starhold, Hollow Void and Star Touched. Recipes use vanilla items, our own, and items from mods that aren't made by the ATM team.

The first machines: the Star Sieve, Solar Kiln, Meteor Drill and Biodome.

![The first machines](images/starwrought_early.png)

Mid game and later:

![The later machines](images/starwrought.png)

#### Singularities

They're made of whatever you put in, not of one material. The Singularity Press, 7 by 7 blocks, pulls your ingredients in, crushes them, and throws out a singularity after 128,000 points.

![The Singularity Press crushing its ingredients and bursting out a singularity](images/singularity_press.gif)

- **Five kinds:** Matter from blocks and items, Tidal from liquids, Light from power and spent fuel, Living from plants and food, Soul from mobs. Whatever makes up 51% of the points decides which one you get.
- **Any farm counts:** pipes, cables and tanks from other mods go into the press's Rune Hatches. A Soul Lantern near a mob farm gathers the souls.
- **Five steps:** five of a step make one of the next, from 1x to 5x. A 5x holds 400 million points.
- **The Black Hole:** all five kinds, stepped up and forged together with relics of the Hollow Rift's bosses. Five of them make a Black Hole 1x.
- **The Cosmic Black Hole:** the last thing to make. It takes nine Black Holes 1x and nine of the relic each big machine makes as it works.

Singularities from before still work, but no more of them can be made. A press that was already placed waits until the rest of it is built, and keeps what's inside.

![Every singularity, the relics and the Cosmic Black Hole](images/singularities.png)

The guide book, the Star Forge, cosmic armor and the quests:

![Guide, Star Forge, cosmic armor and quests](images/starwrought_more.png)

## Repository layout

| Folder | What's in it |
| --- | --- |
| `player/` | Files players install |
| `player-pack/` | Source of the one-click installer (the release zip is built from this) |
| `server/datapacks/` | Datapacks in the server's `datapacks` folder |
| `server/kubejs/` | Scripts in the server's `kubejs` folder |
| `server/config/` | Our own quest chapters, one for each of our mods, and the list of sections with ours in it, for the server's `config` folder (made by `tools/our_quests.py`) |
| `mod/`, `vault-mod/`, `machines-mod/`, `ironstar-mod/`, `starhold-mod/`, `startouched-mod/`, `netfix-mod/` | Source of our own mods: Hollow Void, The Vault, Starwrought, IronStar Industries, Starhold, Star Touched and the server-only Join Fix |
| `tools/` | Python scripts that build the datapacks and villager files |
| `images/` | Previews of the villager workshops, outfits, spawn and menus |

Mod `.jar` files are not stored here, because most mod licenses don't allow re-sharing them. Download them from the links above.

## Full mod list (local install, 501 mods)

| Mod | Version | File |
| --- | --- | --- |
| Accelerated Decay | 21.1.1 | accelerated-decay-neoforge-21.1.1.jar |
| Actually Additions | 1.3.26 | actuallyadditions-1.3.26+mc1.21.1.jar |
| Ad Astra | 1.16.26 | adastra-1.21.1-1.16.26-neoforge.jar |
| Ad Astra: Giselle Addon | 8.9 | Ad-Astra-Giselle-Addon-neoforge-1.21.1-8.9.jar |
| Additional Lights | 2.1.10 | additional_lights-neoforge-1.21-2.1.10.jar |
| Advanced AE | 1.6.12-1.21.1 | AdvancedAE-1.6.12-1.21.1.jar |
| Advanced Peripherals | 1.21.1-0.8.2a | AdvancedPeripherals-1.21.1-0.8.2a.jar |
| AE2 Import Export Card | 1.21.1-1.9.1 | ae2importexportcard-1.21.1-1.9.1.jar |
| AE2 JEI Integration | 1.2.1 | ae2jeiintegration-1.2.1.jar |
| AE2:Crafting Tree | 1.21.1-1.1.1 | ae2ct-1.21.1-1.1.1.jar |
| AE2NetworkAnalyzer | 1.21-2.1.6-neoforge | AE2NetworkAnalyzer-1.21-2.1.6-neoforge.jar |
| AE2WTLib | 19.6.1 | ae2wtlib-19.6.1.jar |
| AEInfinityBooster | 2.1.2 | aeinfinitybooster-neoforge-2.1.2-mc1.21.1.jar |
| AI-Improvements | 0.5.3 | AI-Improvements-1.21-0.5.3.jar |
| Akashic Tome | 1.8-30 | AkashicTome-1.8-30.jar |
| All The Arcanist Gear | 1.21.1-21.3.2 | allthearcanistgear-1.21.1-21.3.2.jar |
| All The Leaks | 1.1.16+1.21.1-neoforge | alltheleaks-1.1.16-1.21.1-neoforge.jar |
| All the Wizard Gear | 1.21.1-1.2.0 | allthewizardgear-1.21.1-1.2.0.jar |
| AllTheCompressed | 4.4.0 | allthecompressed-1.21.1-4.4.0.jar |
| Allthemodium | 3.2.1 | allthemodium-3.2.1_mc_1.21.1.jar |
| AllTheOres | 3.2.0 | alltheores-3.2.0_neoforge_1.21.1.jar |
| AllTheTweaks | 2.12.1 | allthetweaks-1.21.1-2.12.1.jar |
| AlmostUnified | 1.21.1-1.4.2 | almostunified-neoforge-1.21.1-1.4.2.jar |
| Amendments | 1.21-2.3.7 | amendments-1.21-2.3.7-neoforge.jar |
| Apotheosis | 8.9.0 | Apotheosis-1.21.1-8.9.0.jar |
| Apothic Attributes | 2.11.0 | ApothicAttributes-1.21.1-2.11.0.jar |
| Apothic Enchanting | 1.6.4 | ApothicEnchanting-1.21.1-1.6.4.jar |
| Apothic Spawners | 1.4.0 | ApothicSpawners-1.21.1-1.4.0.jar |
| AppleSkin | 3.0.9+mc1.21 | appleskin-neoforge-mc1.21-3.0.9.jar |
| Applied Energistics 2 | 19.2.20 | appliedenergistics2-19.2.20.jar |
| Applied Mekanistics | 1.6.3 | Applied-Mekanistics-1.6.3.jar |
| AppliedFlux | 1.21-2.2.1-neoforge | AppliedFlux-1.21-2.2.1-neoforge.jar |
| Aquaculture 2 | 2.7.22 | Aquaculture-1.21.1-2.7.22.jar |
| Architectury | 13.0.12 | architectury-13.0.12-neoforge.jar |
| Ars Additions | 1.21.1-21.4.0 | ars_additions-1.21.1-21.4.0.jar |
| Ars Controle | 1.21.1-1.6.16 | ars_controle-1.21.1-1.6.16.jar |
| Ars Creo | 5.4.0 | ars_creo-1.21.1-5.4.0.jar |
| Ars Elemancy | 1.18.3 | ars_elemancy-1.21.1-1.18.3.jar |
| Ars Elemental | 0.7.12.4 | ars_elemental-1.21.1-0.7.12.4.jar |
| Ars Nouveau | 5.14.0 | ars_nouveau-1.21.1-5.14.0.jar |
| Ars Ocultas | 2.6.2 | ars_ocultas-1.21.1-2.6.2.jar |
| Ars Technica | 2.7.6 | ars_technica-1.21.1-2.7.6.jar |
| Ars Unification | 1.2.23 | ars_unification-1.2.23.jar |
| Ars Énergistique | 2.1.1-beta | arseng-2.1.1-beta.jar |
| Artifacts | 13.2.5 | artifacts-neoforge-13.2.5.jar |
| Astral Sorcery | 2.0.3 | AstralSorcery-2.0.3.59.jar |
| Athena | 4.0.6 | athena-neoforge-1.21.1-4.0.6.jar |
| Atlas API | 1.21.1-1.2.0 | atlas_api-1.21.1-1.2.0.jar |
| ATM: Compat | 1.21.1-1.0.0 | atmcompat-1.21.1-1.0.0.jar |
| AttributeFix | 21.1.3 | attributefix-neoforge-1.21.1-21.1.3.jar |
| Auroral | 1.21.1-1.1.6 | auroral-1.21.1-1.1.6.jar |
| Auroras | 1.6.2 | Auroras-1.21-1.6.2.jar |
| Bad Wither No Cookie Reloaded | 3.20.4 | bwncr-neoforge-1.21.1-3.20.4.jar |
| Balm | 21.0.68 | balm-neoforge-1.21.1-21.0.68.jar |
| Baubley Heart Canisters | 1.21.1-1.6.0 | baubley-heart-canisters-1.21.1-1.6.0.jar |
| Better Advanced Tooltips | 2101.1.0-build.5 | better-advanced-tooltips-2101.1.0-build.5.jar |
| Better Advancements | 0.4.3.21 | BetterAdvancements-NeoForge-1.21.1-0.4.3.21.jar |
| Better Compatibility Checker | 21.1.8 | better-compatability-checker-neoforge-21.1.8.jar |
| Bibliobiomes Legacy | 1.6.1 | bibliobiomes-1.21.1-1.6.1.jar |
| Bibliocraft Legacy | 1.6.5 | bibliocraft-1.21.1-1.6.5.jar |
| Bibliowoods Legacy | 1.6.2 | bibliowoods-1.21.1-1.6.2.jar |
| Blue Flame Burning | 1.21.1-1.1.1 | blueflame-1.21.1-1.1.1.jar |
| Bookshelf | 21.1.81 | bookshelf-neoforge-1.21.1-21.1.81.jar |
| Borderless Window | 1.21.1-1.7.5_1 | borderless-neoforge-1.21.1-1.7.5_1-all.jar |
| BotanyPots | 21.1.44 | botanypots-neoforge-1.21.1-21.1.44.jar |
| BotanyPots-Mystical | 21.1.12 | botanypotsmystical-neoforge-1.21.1-21.1.12.jar |
| BotanyTrees | 21.1.7 | botanytrees-neoforge-1.21.1-21.1.7.jar |
| Brandon's Core | 3.2.1.309 | BrandonsCore-1.21.1-3.2.1.309.jar |
| Bridging Mod | 2.6.2+1.21.1 | BridgingMod-2.6.2+1.21.1.neoforge-release.jar |
| Building Gadgets 2 | 21.1.1 | buildinggadgets2-21.1.1.jar |
| Byzantine | 51.1 | Byzantine-1.21.1-51.1.jar |
| Cable Tiers | 1.21.1-0.7.1 | cabletiers-neoforge-1.21.1-0.7.1.jar |
| Caelus API | 7.0.1+1.21.1 | caelus-neoforge-7.0.1+1.21.1.jar |
| Camol | 1.21.1-0.4.0 | camol-1.21.1-0.4.0.jar |
| CatJammies | 1.21-1.7.1 | catjammies-1.21-1.7.1.jar |
| CC: Tweaked | 1.113.1 | cc-tweaked-1.21.1-forge-1.113.1.jar |
| CC: Tweaked | 1.120.0 | cc-tweaked-1.21.1-forge-1.120.0.jar |
| CC: Tweaked | 1.120.2 | cc-tweaked-1.21.1-forge-1.120.2.jar |
| Charging Gadgets | 1.14.1 | charginggadgets-1.14.1.jar |
| Chipped | 4.0.2 | chipped-neoforge-1.21.1-4.0.2.jar |
| Chisel Reborn | 2.0.1+mc1.21.1 | chisel-neoforge-2.0.1+mc1.21.1.jar |
| ChoiceTheorem's Overhauled Village | 3.6.4 | neoforge-ctov-1.21.1-3.6.4.jar |
| Chroma Carvings | 1.21.1-0.2.0 | chromacarvings-1.21.1-0.2.0.jar |
| Clean Swing | 1.10 | cleanswing-1.10-1.21.jar |
| Cloth Config v15 API | 15.0.166 | cloth-config-15.0.166-neoforge.jar |
| Cloud Glass | 1.1.0 | CloudGlass-1.21.1-1.1.0.jar |
| Clumps | 19.0.0.1 | Clumps-neoforge-1.21.1-19.0.0.1.jar |
| Cobblegen Galore | 1.21.1-0.2.9 | cobblegengalore-1.21.1-0.2.9.jar |
| Cobweb | 1.4.0 | cobweb-neoforge-1.21-1.4.0.jar |
| CodeChicken Lib | 4.6.1.529 | CodeChickenLib-1.21.1-4.6.1.529.jar |
| Colorful Hearts | 10.5.9 | colorfulhearts-neoforge-1.21.1-10.5.9.jar |
| Colorwheel | 1.3.3+mc1.21.1 | colorwheel-neoforge-1.3.3-mc1.21.1.jar |
| Colorwheel Patcher | 1.0.5+mc1.21.1 | colorwheel_patcher-neoforge-1.0.5+mc1.21.1.jar |
| Comforts | 9.0.5+1.21.1 | comforts-neoforge-9.0.5+1.21.1.jar |
| Common Storage Lib: Core | 0.0.10 | common-storage-lib-neoforge-1.21.1-0.0.10.jar |
| CommonCapabilities | 2.11.6 | commoncapabilities-1.21.1-neoforge-2.11.6.jar |
| Compact Machines | 7.0.89 | compactmachines-neoforge-7.0.89.jar |
| Connected Glass | 1.1.14 | connectedglass-1.1.14-neoforge-mc1.21.jar |
| ConnectedTexturesMod | 1.21-1.2.1+3 | CTM-1.21-1.2.1+3.jar |
| Connectivity Mod | 7.7 | connectivity-1.21.1-7.7.jar |
| Construction Sticks | 1.5.1 | ConstructionSticks-1.21.1-1.5.1.jar |
| Controlling | 19.0.7 | Controlling-neoforge-1.21.1-19.0.7.jar |
| Cooking for Blockheads | 21.1.26 | cookingforblockheads-neoforge-1.21.1-21.1.26.jar |
| Corail Tombstone | 9.5.6 | tombstone-neoforge-1.21.1-9.5.6.jar |
| CorgiLib | 5.0.0.10 | Corgilib-NeoForge-1.21.1-5.0.0.10.jar |
| CosmeticArmorReworked | 1.21.1-v1-neoforge | cosmeticarmorreworked-1.21.1-v1-neoforge.jar |
| Crafting On A Stick | 1.21.0.6 | crafting_on_a_stick-1.21.0.6.jar |
| Crafting Tweaks | 21.1.11 | craftingtweaks-neoforge-1.21.1-21.1.11.jar |
| Crash Assistant | 1.11.12 | CrashAssistant-neoforge-1.20.6-1.21.4-1.11.12.jar |
| Crash Utilities | 9.0.4 | crashutilities-9.0.4.jar |
| Create | 6.0.10 | create-1.21.1-6.0.10.jar |
| Create Aquatic Ambitions | 2.0.4 | create_aquatic_ambitions-1.21.1-2.0.4.jar |
| Create Crafts & Additions | 1.7.2 | createaddition-1.7.2.jar |
| Create Hypertube | 0.6.1 | create_hypertube-0.6.1-NEOFORGE.jar |
| Create Slice & Dice | 4.3.4 | sliceanddice-4.3.4-neoforge.jar |
| Create: Bells & Whistles | 0.4.7-1.21.1 | bellsandwhistles-0.4.7-1.21.1.jar |
| Create: Copycats+ | 3.0.11+mc.1.21.1-neoforge | copycats-3.0.11-mc.1.21.1-neoforge.jar |
| Create: Dragons Plus | 1.11.9 | CreateDragonsPlus-1.11.9.jar |
| Create: Enchantment Industry | 2.5.4b | create-enchantment-industry-2.5.4b.jar |
| Creeper Overhaul | 4.0.6 | CreeperOverhaul-neoforge-1.21.1-4.0.6.jar |
| Cristel Lib | 3.1.7 | cristellib-neoforge-1.21.1-3.1.7.jar |
| Cryonic Config | 1.0.0+mc1.21.11 | cryonicconfig-neoforge-1.0.0+mc1.21.11.jar |
| Crystalix | 3.0.3 | crystalix-3.0.3.jar |
| Cucumber Library | 8.0.16 | Cucumber-1.21.1-8.0.16.jar |
| Cupboard mod | 4.4 | cupboard-1.21.1-4.4.jar |
| Curios API | 9.6.1+1.21.1 | curios-neoforge-9.6.1-1.21.1.jar |
| Cyclops Core | 1.30.4 | cyclopscore-1.21.1-neoforge-1.30.4-1307.jar |
| Dark Mode Everywhere | 1.21.1-1.4.0 | darkmodeeverywhere-neoforge-1.21.1-1.4.0.jar |
| Deeper and Darker | 1.4.1 | deeperdarker-neoforge-1.21.1-1.4.1.jar |
| Deimos | 2.9 | deimos-1.21.1-neoforge-2.9.jar |
| DimStorage | 9.1.1 | DimStorage-1.21.1-9.1.1.jar |
| Dis-Enchanting Table | 5.0.2 | disenchanting_table-merged-1.21.1-5.0.2.jar |
| Domum Ornamentum | 1.0.237-snapshot | domum-ornamentum-1.0.237-snapshot-main.jar |
| Draconic Evolution | 3.1.4.633 | Draconic-Evolution-1.21.1-3.1.4.633.jar |
| Drippy Loading Screen | 3.2.1 | drippyloadingscreen_neoforge_3.2.1_MC_1.21.1.jar |
| Dungeon Crawl | 2.3.17 | DungeonCrawl-NeoForge-1.21-2.3.17.jar |
| DurabilityDisplay | 2.1.1 | duradisplay-1.21.1-NeoForge-2.1.1.jar |
| Dyenamics | 1.21.1-3.5.0 | dyenamics-1.21.1-3.5.0.jar |
| Dyenamics and Friends | 1.21.1-2.2.2 | dyenamicsandfriends-1.21.1-2.2.2.jar |
| Dyson Cube Project | 1.0.5 | dysoncubeproject-1.0.5.jar |
| Easy Villagers | 1.21.1-1.1.49 | easy-villagers-neoforge-1.21.1-1.1.49.jar |
| EdivadLib | 3.0.0 | EdivadLib-1.21-3.0.0.jar |
| ElevatorMod | 1.21.1-1.11.4 | elevatorid-neoforge-1.21.1-1.11.4.jar |
| EnchantmentDescriptions | 21.1.11 | enchdesc-neoforge-1.21.1-21.1.11.jar |
| Ender Drives | 1.5.23 | enderdrives-neoforge-1.21.1-1.5.23.jar |
| Ender IO | 8.2.15-beta | enderio-8.2.15-beta.jar |
| Enderman Overhaul | 2.0.3 | endermanoverhaul-neoforge-1.21.1-2.0.3.jar |
| EnderStorage | 2.13.0.191 | EnderStorage-1.21.1-2.13.0.191.jar |
| Energy Meter | 1.21.1-0.6.0 | energymeter-neoforge-1.21.1-0.6.0.jar |
| Entangled | 1.3.22 | entangled-1.3.22-neoforge-mc1.21.jar |
| Environmental Core | 3.2.2 | envirocore-neoforge-1.21.1-3.2.2.jar |
| Environmental Tech | 3.3.2 | envirotech-neoforge-1.21.1-3.3.2.jar |
| Eternal Starlight | 0.9.2-hotfix+1.21.1-neoforge | eternalstarlight-0.9.2-hotfix-1.21.1-neoforge.jar |
| Euphoria Patcher | 1.11.7-r5.10.1-neoforge | EuphoriaPatcher-1.11.7-r5.10.1-neoforge.jar |
| Everything is Copper | 1.21.1-2.4.5 | everythingcopper-1.21.1-2.4.5.jar |
| EvilCraft | 1.2.103 | evilcraft-1.21.1-neoforge-1.2.103.jar |
| Expanded AE | 2.1.4 | expandedae-2.1.4.jar |
| ExperienceLib | 1.2.1 | experiencelib-1.21.1-1.2.1.jar |
| Explorer's Compass | 1.21.1-3.4.0-neoforge | ExplorersCompass-1.21.1-3.4.0-neoforge.jar |
| Explorify | 1.6.6 | Explorify-v1.6.6.mod.jar |
| Extended Industrialization | 1.16.5-1.21.1 | extended-industrialization-1.16.5-1.21.1.jar |
| ExtendedAE | 1.21-2.2.44-neoforge | ExtendedAE-1.21-2.2.44-neoforge.jar |
| Extra Disks | 1.21.1-4.0.15 | ExtraDisks-1.21.1-4.0.15.jar |
| ExtraStorage | 5.1.0 | ExtraStorage-1.21.1-5.1.0.jar |
| Extreme Reactors | 1.21.1-2.4.28 | ExtremeReactors2-1.21.1-2.4.28.jar |
| Extreme Sound Muffler | 4.07 | ExtremeSoundMuffler-4.07_NeoForge-1.21.1.jar |
| Factory Blocks | 1.4.0+mc1.21.1 | factory_blocks-neoforge-1.4.0+mc1.21.1.jar |
| FancyMenu | 3.11.2 | fancymenu_neoforge_3.11.2_MC_1.21.1.jar |
| Farmer's Delight | 1.3.4 | FarmersDelight-1.21.1-1.3.4.jar |
| Farming for Blockheads | 21.1.14 | farmingforblockheads-neoforge-1.21.1-21.1.14.jar |
| Fast Suite | 6.0.7 | FastSuite-1.21.1-6.0.7.jar |
| Fast Workbench | 9.1.3 | FastWorkbench-1.21.1-9.1.3.jar |
| FastFurnace | 9.0.1 | FastFurnace-1.21.1-9.0.1.jar |
| Ferrite Core | 7.0.3 | ferritecore-7.0.3-neoforge.jar |
| Fireproof Boats | 1.21.1-1.0.4 | fireproofboats-1.21.1-1.0.4.jar |
| FlickerFix | 6.1.0 | flickerfix-1.21.1-6.1.0.jar |
| Flux Networks | 8.0.0 | FluxNetworks-1.21.1-8.0.0.jar |
| Forbidden Arcanus | 2.6.2 | forbidden_arcanus-1.21.1-2.6.2.jar |
| Formations | 1.0.4 | formations-1.0.4-neoforge-mc1.21.jar |
| Formations Nether | 1.0.5+b | formationsnether-1.0.5b-mc1.21+.jar |
| Formations Overworld | 1.0.5+c | formationsoverworld-1.0.5c-mc1.21+.jar |
| FramedBlocks | 10.6.3 | FramedBlocks-10.6.3.jar |
| Framework | 0.13.11 | framework-neoforge-1.21.1-0.13.11.jar |
| FTB Chunks | 2101.1.25 | ftb-chunks-neoforge-2101.1.25.jar |
| FTB Essentials | 2101.1.10 | ftb-essentials-neoforge-2101.1.10.jar |
| FTB Filter System | 21.1.5 | ftb-filter-system-neoforge-21.1.5.jar |
| FTB Jei Extras | 21.1.7 | ftb-jei-extras-21.1.7.jar |
| FTB Library | 2101.1.41 | ftb-library-neoforge-2101.1.41.jar |
| FTB Quests | 2101.1.42 | ftb-quests-neoforge-2101.1.42.jar |
| FTB Quests Lang Splitter | 1.0.7 | ftbquestslangsplitter-1.0.7.jar |
| FTB Ranks | 2101.1.5 | ftb-ranks-neoforge-2101.1.5.jar |
| FTB Teams | 2101.1.12 | ftb-teams-neoforge-2101.1.12.jar |
| FTB Ultimine | 2101.1.16 | ftb-ultimine-neoforge-2101.1.16.jar |
| FTB XMod Compat | 21.1.15 | ftb-xmod-compat-neoforge-21.1.15.jar |
| Fuel Goes Here | 1.21.1-1.2.0 | fuelgoeshere-1.21.1-1.2.0.jar |
| Functional Storage | 1.21.1-1.5.8 | functionalstorage-1.21.1-1.5.8.jar |
| Fusion | 1.3.18 | fusion-1.3.18-neoforge-mc1.21.1.jar |
| Fzzy Config | 0.7.7+fix1+1.21+neoforge | fzzy_config-0.7.7+fix1+1.21+neoforge.jar |
| Gateways To Eternity | 5.1.0 | GatewaysToEternity-1.21.1-5.1.0.jar |
| GeckoLib 4 | 4.9.6 | geckolib-neoforge-1.21.1-4.9.6.jar |
| Generator Galore | 1.21.1-1.7.0 | generatorgalore-1.21.1-1.7.0.jar |
| Get It Together, Drops! | 1.4 | getittogetherdrops-neoforge-1.21.5-1.4.jar |
| Glassential-renewed | 3.4.8 | Glassential-renewed-1.21.1-3.4.8.jar |
| Glodium | 1.21-2.2-neoforge | Glodium-1.21-2.2-neoforge.jar |
| Gravitational Modulating Additional Unit | 6.4 | GravitationalModulatingAdditionalUnit-1.21.1-6.4.jar |
| GuideME | 21.1.22 | guideme-21.1.22.jar |
| Handcrafted | 4.0.3 | handcrafted-neoforge-1.21.1-4.0.3.jar |
| Hardened Armadillos | 1.21.1-0.2.0 | hardenedarmadillos-1.21.1-0.2.0.jar |
| Hellish Trials | 1.0.5 | HellishTrials-neoforge-1.0.5.jar |
| Hey Berry! SHUT UP | 1.21.0-2.0.4 | heyberryshutup-1.21.0-2.0.4.jar |
| Hostile Neural Networks | 6.6.0 | HostileNeuralNetworks-1.21.1-6.6.0.jar |
| I'm Fast | 1.0.3 | imfast-NEOFORGE-1.21.1-1.0.3.jar |
| Ice And Fire Community Edition | 2.0-beta.17 | iceandfire-2.0-beta.17.jar |
| Iceberg | 1.3.3 | Iceberg-1.21.1-neoforge-1.3.3.jar |
| Illager-Warship | 1.0.1 | illagerwarship-1.0.1-neoforge-1.21.1.jar |
| ImmediatelyFast | 1.6.15+1.21.1 | ImmediatelyFast-NeoForge-1.6.15+1.21.1.jar |
| Immersive Energistics | 1.1.0-beta | Immersive-Energistics-1.1.0-beta.jar |
| Immersive Engineering | 12.4.2-194 | ImmersiveEngineering-1.21.1-12.4.2-194.jar |
| InControl | 1.21-10.4.0 | incontrol-1.21-10.4.0.jar |
| Industrial Foregoing | 1.21-3.6.40 | industrialforegoing-1.21-3.6.40.jar |
| Industrial Foregoing Souls | 1.10.7 | industrial-foregoing-souls-1.21.1-1.10.7.jar |
| Industrialization Overdrive | 1.15.3+1.21.1 | industrialization_overdrive-1.15.3-1.21.1.jar |
| IntegratedCrafting | 1.8.3 | integratedcrafting-1.21.1-neoforge-1.8.3-946.jar |
| IntegratedDynamics | 1.39.3 | integrateddynamics-1.21.1-neoforge-1.39.3-2537.jar |
| IntegratedScripting | 1.1.1 | integratedscripting-1.21.1-neoforge-1.1.1.jar |
| IntegratedTerminals | 1.11.4 | integratedterminals-1.21.1-neoforge-1.11.4-1161.jar |
| IntegratedTunnels | 1.13.2 | integratedtunnels-1.21.1-neoforge-1.13.2-877.jar |
| Interdimensional Wireless Transmitter | 1.21.1-0.1.5 | interdimensionalwirelesstransmitter-neoforge-1.21.1-0.1.5.jar |
| Invasive Optimizations | 1.0.27 | invasiveopts-1.0.27.jar |
| Inventory Tweaks Refoxed | 1.21.1-1.4.0 | invtweaks-1.21.1-1.4.0.jar |
| Iris | 1.8.14-beta.1+mc1.21.1 | iris-neoforge-1.8.14-beta.1+mc1.21.1.jar |
| IrisSearch | 1.9.0-neoforge | IrisSearch-1.9.0-neoforge.jar |
| Iron Furnaces | 4.3.2 | ironfurnaces-neoforge-1.21.1-4.3.2.jar |
| Iron Jetpacks | 8.0.12 | IronJetpacks-1.21.1-8.0.12.jar |
| Iron's Gems 'n Jewelry | 1.21.1-2.0.2 | irons_jewelry-1.21.1-2.0.2.jar |
| Iron's Lib | 1.21.1-2.5.0 | irons_lib-1.21.1-2.5.0.jar |
| Iron's Spells 'n Spellbooks | 1.21.1-3.16.5 | irons_spellbooks-1.21.1-3.16.5.jar |
| Item Collectors | 1.1.13 | itemcollectors-1.1.13-neoforge-mc1.21.jar |
| Jade | 15.11.0+neoforge | Jade-1.21.1-NeoForge-15.11.0.jar |
| Jonn's Trophies | 1.21.1-3.1.1 | trophymanager-1.21.1-3.1.1.jar |
| Journeymap | 1.21.1-6.0.11 | journeymap-neoforge-1.21.1-6.0.11.jar |
| Jumpy Boats | 1.21.0-1.0.5 | jumpboat-1.21.0-1.0.5.jar |
| Jupiter | 2.3.7 | jupiter-2.3.7-1.21.1-neoforge.jar |
| Just Dire Things | 1.5.7 | justdirethings-1.5.7.jar |
| Just Enough Archaeology | 1.21.1-1.2.0 | jearchaeology-1.21.1-1.2.0.jar |
| Just Enough Breeding | 3.3.1 | justenoughbreeding-neoforge-1.21.1-3.3.1.jar |
| Just Enough Items | 19.76.1.484 | jei-1.21.1-neoforge-19.76.1.484.jar |
| Just Enough Mekanism Multiblocks | 7.23 | JustEnoughMekanismMultiblocks-1.21.1-7.23.jar |
| Just Enough Stuff | 1.21.1-1.4.0 | jeistuff-1.21.1-1.4.0.jar |
| Just Zoom | 3.1.0 | justzoom_neoforge_3.1.0_MC_1.21.1.jar |
| KeyBind Bundles | 1.5.0 | keybindbundles-1.5.0.jar |
| KeybindsPurger | 1.4.0 | KeybindsPurger-1.4.0-neoforge-1.21.1.jar |
| Konkrete | 1.9.9 | konkrete_neoforge_1.9.9_MC_1.21.jar |
| kotlinforforge |  | kotlinforforge-5.13.0-all.jar |
| KubeJS | 2101.7.2-build.381 | kubejs-neoforge-2101.7.2-build.381.jar |
| KubeJS Tweaks | 1.0.7 | kubejstweaks-1.0.7.jar |
| L_Ender's Cataclysm 1.21.1 | 3.33 | L_Ender's Cataclysm 1.21.1-3.33.jar |
| Laser Bridges | 6.3 | laserbridges-1.21.1-neoforge-6.3.jar |
| LaserIO | 1.9.11 | laserio-1.9.11.jar |
| lionfishapi | 3.1 | lionfishapi-3.1.jar |
| Lithostitched | 1.8.1 | lithostitched-1.8.1-neoforge-21.1.jar |
| Little Big Redstone | 1.9.15-1.21.1 | little-big-redstone-1.9.15-1.21.1.jar |
| Living Things | 1.21.1-2.3.2 | livingthings-neoforge-1.21.1-2.3.2.jar |
| Load My F***ing Tags | 1.1.1+1.21.9 | lmft-1.1.1+1.21.9-neoforge.jar |
| LogisticsNetworks | 1.18.1 | logisticsnetworks-1.21.1-1.18.1.jar |
| Lootr | 1.21.1-1.11.38.128 | lootr-neoforge-1.21.1-1.11.38.128.jar |
| Lucky Block | 0.5.0 | luckyblock-1.21.1-neoforge-0.5.0.jar |
| Luminax | 1.3.1 | luminax-1.3.1_neoforge_1.21.1.jar |
| Macaw's Bridges | 3.1.2 | mcw-bridges-3.1.2-mc1.21.1neoforge.jar |
| Macaw's Doors | 1.1.5 | mcw-doors-1.1.5-mc1.21.1neoforge.jar |
| Macaw's Fences and Walls | 1.2.1 | mcw-mcwfences-1.2.1-mc1.21.1neoforge.jar |
| Macaw's Furniture | 3.4.1 | mcw-furniture-3.4.1-mc1.21.1neoforge.jar |
| Macaw's Holidays | 1.1.2 | mcw-holidays-1.1.2-mc1.21.1neoforge.jar |
| Macaw's Lights and Lamps | 1.1.5 | mcw-lights-1.1.5-mc1.21.1neoforge.jar |
| Macaw's Paths and Pavings | 1.1.1 | mcw-mcwpaths-1.1.1-mc1.21.1neoforge.jar |
| Macaw's Roofs | 2.3.2 | mcw-roofs-2.3.2-mc1.21.1neoforge.jar |
| Macaw's Stairs and Balconies | 1.0.2 | mcw-mcwstairs-1.0.2-mc1.21.1neoforge.jar |
| Macaw's Trapdoors | 1.1.5 | mcw-trapdoors-1.1.5-mc1.21.1neoforge.jar |
| Macaw's Windows | 2.4.2 | mcw-mcwwindows-2.4.2-mc1.21.1neoforge.jar |
| Mahou Tsukai | 1.21.1-v1.36.31 | mahoutsukai-1.21.1-v1.36.31.jar |
| Mama's Herbs and Harvest | 1.21.1-30 | herbsandharvest-1.21.1-30.jar |
| Mama's MerryMaking | 1.21.1-20 | merrymaking-1.21.1-20.jar |
| McJtyLib | 1.21-9.0.23 | mcjtylib-1.21-9.0.23.jar |
| ME Requester | 1.21.1-1.5.1 | merequester-neoforge-1.21.1-1.5.1.jar |
| Measurements | 3.0.3 | Measurements-neoforge-1.21.1-3.0.3.jar |
| MEGA Cells | 4.11.0 | megacells-4.11.0.jar |
| Mekanism | 10.7.19 | Mekanism-1.21.1-10.7.19.85.jar |
| Mekanism Covers | 1.3-BETA+1.21 | mekanismcovers-1.3-BETA+1.21.jar |
| Mekanism: Generators | 10.7.19 | MekanismGenerators-1.21.1-10.7.19.85.jar |
| Mekanism: MoreMachine | 1.4.2 | mekmm-1.21.1-1.4.2.jar |
| Mekanism: Tools | 10.7.19 | MekanismTools-1.21.1-10.7.19.85.jar |
| Mekanistic Routers | 1.2.0 | mekanisticrouters-1.2.0.jar |
| Melody | 1.0.10 | melody_neoforge_1.0.10_MC_1.21.jar |
| memorysettings mod | 6.0 | memorysettings-1.21-6.0.jar |
| mezz_config |  | mezz_config-1.21.1-neoforge-0.7.5-standalone.jar |
| MineColonies | 1.1.1446-1.21.1-snapshot | minecolonies-1.1.1446-1.21.1-snapshot.jar |
| Mining Gadgets | 1.18.8 | mininggadgets-1.18.8.jar |
| MmmMmmMmmMmm | 1.21-2.1.2 | dummmmmmy-1.21-2.1.2-neoforge.jar |
| Mo' Structures | 1.6.0+1.21.1 | mostructures-neoforge-1.6.0+1.21.1.jar |
| Mob Grinding Utils | 1.1.10+mc1.21.1 | mob_grinding_utils-1.1.10+mc1.21.1.jar |
| Model Gap Fix | 1.21-1.10 | modelfix-1.21-1.10.jar |
| Modern Dynamics | 0.9.6 | Modern-Dynamics-0.9.6.jar |
| Modern Industrialization | 2.5.14 | Modern-Industrialization-2.5.14.jar |
| ModernFix | 5.28.0+mc1.21.1 | modernfix-neoforge-5.28.0-mc1.21.1.jar |
| Modonomicon | 1.123.4 | modonomicon-1.21.1-neoforge-1.123.4.jar |
| Modular Force Field System | 5.4.44 | mffs-5.4.44.jar |
| Modular Routers | 13.2.7 | modular-routers-13.2.7+mc1.21.1.jar |
| ModularBees | 1.21.1-3.4-neoforge | ModularBees-1.21.1-3.4-neoforge.jar |
| MonoLib | 4.1.2 | monolib-neoforge-1.21.1-4.1.2.jar |
| Moog's Structure Lib | 4.1.1 | MoogsStructureLib-neoforge-1.21.1-4.1.1.jar |
| MoogsEndStructures-universal |  | MoogsEndStructures-universal-1.21-2.2.1.jar |
| MoogsNetherStructures-universal |  | MoogsNetherStructures-universal-1.21-3.2.1.jar |
| MoogsSoaringStructures-universal |  | MoogsSoaringStructures-universal-1.21-2.3.1.jar |
| MoogsVoyagerStructures-universal |  | MoogsVoyagerStructures-universal-1.21-5.2.1.jar |
| Moonlight Lib | 1.21.1-3.9.6 | moonlight-1.21.1-3.9.6-neoforge.jar |
| More Dragon Eggs | 5.0 | moredragoneggs-5.0.jar |
| More Industrial Foregoing Addons | 2.1.0 | mifa-neoforge-1.21.x-2.1.0.jar |
| More Overlays Updated | 1.24.2 | moreoverlays-1.24.2-mc1.21.1-neoforge.jar |
| More Red | 6.0.0.3 | morered-1.21.1-6.0.0.3.jar |
| More Red x CC:Tweaked Compat | 1.21.1-1.3.0 | MoreRed-CCT-Compat-1.21.1-1.3.0.jar |
| Mouse Tweaks | 2.26.1 | MouseTweaks-neoforge-mc1.21-2.26.1.jar |
| MrCrayfish's Furniture Mod: Refurbished | 1.0.22 | refurbished_furniture-neoforge-1.21.1-1.0.22.jar |
| Multi-Piston | 1.2.58-1.21.1 | multipiston-1.2.58-1.21.1.jar |
| Mystical Agradditions | 8.0.16 | MysticalAgradditions-1.21.1-8.0.16.jar |
| Mystical Agriculture | 8.0.30 | MysticalAgriculture-1.21.1-8.0.30.jar |
| Mystical Customization | 6.0.2 | MysticalCustomization-1.21.1-6.0.2.jar |
| Nature's Compass | 1.21.1-3.4.0-neoforge | NaturesCompass-1.21.1-3.4.0-neoforge.jar |
| NaturesAura | 41.10 | NaturesAura-41.10.jar |
| Neo Vitae | 1.1.60 | neovitae-1.21.1-1.1.60.jar |
| NeoAuth | 1.0.1 | NeoAuth-1.21.1-1.0.1.jar |
| NetherPortalFix | 21.1.1 | netherportalfix-neoforge-1.21.1-21.1.1.jar |
| No Villager Death Messages | 6.0.0 | novillagerdm-1.21.1-6.0.0.jar |
| Not Enough Glyphs | 4.6.4 | not_enough_glyphs-1.21.1-4.6.4.jar |
| NotEnoughAnimations | 1.12.8 | notenoughanimations-neoforge-1.12.8-mc1.21.1.jar |
| Nullscape | 1.2.14 | Nullscape_1.21.x_v1.2.14.jar |
| Observable | 5.4.4 | observable-5.4.4.jar |
| ObserverLib | 1.10.3 | observerlib-1.10.3.jar |
| Occultism | 1.228.0 | occultism-1.21.1-neoforge-1.228.0.jar |
| Occultism KubeJS | 1.11.0 | occultism_kubejs-1.21.1-neoforge-1.11.0.jar |
| OctoLib | 0.6.3.3 | OctoLib-NEOFORGE-0.6.3.3-1.21.jar |
| Oh The Biomes We've Gone | 2.6.4 | Oh-The-Biomes-Weve-Gone-NeoForge-2.6.4.jar |
| Oh The Trees You'll Grow | 5.3.6 | Oh-The-Trees-Youll-Grow-neoforge-1.21.1-5.3.6.jar |
| Omega Config Architectury | 1.5.1 | omegaconfig-neoforge-1.5.1.jar |
| OpenLoader | 21.1.5 | OpenLoader-neoforge-1.21.1-21.1.5.jar |
| Oracle Index | 1.4.1 | oracle_index-neoforge-1.4.1.jar |
| Oritech | 1.2.14 | oritech-neoforge-1.21.1-1.2.14.jar |
| Overlapless | 1.21.1-1.5.0 | overlapless-1.21.1-1.5.0.jar |
| OverloadedArmorBar | 2 | overloadedarmorbar-neoforge-1.21-2.jar |
| oωo | 0.12.15.6-beta.1+1.21 | owo-lib-neoforge-0.12.15.6-beta.1+1.21.jar |
| Pam's HarvestCraft - Crops | 1.0.9 | pamhc2crops-NEOFORGE-1.21.1-1.0.9.jar |
| Pam's HarvestCraft - Food Core | 1.0.4 | pamhc2foodcore-NEOFORGE-1.21.1-1.0.4.jar |
| Pam's HarvestCraft - Food Extended | 1.0.0 | pamhc2foodextended-NEOFORGE-1.21.1-1.0.0.jar |
| Pam's HarvestCraft - Trees | 1.0.9 | pamhc2trees-NEOFORGE-1.21.1-1.0.9.jar |
| Patchouli | 1.21.1-93-NEOFORGE | Patchouli-1.21.1-93-NEOFORGE.jar |
| Pipez | 1.21.1-1.2.31 | pipez-neoforge-1.21.1-1.2.31.jar |
| Placebo | 9.9.4 | Placebo-1.21.1-9.9.4.jar |
| Player Animator | 2.0.4+1.21.1 | player-animation-lib-forge-2.0.4+1.21.1.jar |
| PneumaticCraft: Repressurized | 8.2.24 | pneumaticcraft-repressurized-8.2.24-mc1.21.1.jar |
| Pocket Storage | 1.2.5 | pocketstorage-1.2.5+1.21.1-b3.jar |
| PolyLib | 2100.1.0-build.183 | polylib-2100.1.0-build.183-neoforge.jar |
| PonderJS | 1.21.1-2.4.0 | ponderjs-neoforge-1.21.1-2.4.0.jar |
| PotionsMaster | 1.0.1 | potionsmaster-21.1.113-1.0.1.jar |
| Powah | 6.2.10 | Powah-6.2.10.jar |
| PrickleMC | 21.1.11 | prickle-neoforge-1.21.1-21.1.11.jar |
| Prism | 1.0.11 | Prism-1.21.1-neoforge-1.0.11.jar |
| Productive Bees | 1.21.1-13.14.0 | productivebees-1.21.1-13.14.0.jar |
| Productive Metalworks | 1.21.1-1.15.1 | productivemetalworks-1.21.1-1.15.1.jar |
| Productive Trees | 1.21.1-1.1.1 | productivetrees-1.21.1-1.1.1.jar |
| Pufferfish's Attributes | 0.8.4 | puffish_attributes-0.8.4-1.21-neoforge.jar |
| Pufferfish's Skills | 0.19.2 | puffish_skills-0.19.2-1.21-neoforge.jar |
| Pylons | 5.4.2 | pylons-1.21.1-5.4.2.jar |
| QuarryPlus | 21.1.171 | AdditionalEnchantedMiner-1.21.1-neoforge-21.1.171.jar |
| Railcraft Reborn | 1.2.19 | railcraft-reborn-1.21.1-1.2.19.jar |
| Ranged Pumps | 1.3.0 | rangedpumps-1.3.0.jar |
| Rebind Narrator | 2026.08.31 | rebind_narrator-1.21.1-neoforge-2026.08.31.jar |
| Rechiseled | 1.3.0 | rechiseled-1.3.0-neoforge-mc1.21.jar |
| Rechiseled: Chipped | 1.3 | rechiseled_chipped-2.0-1.21.1.jar |
| Rechiseled: Create | 1.1.1 | rechiseledcreate-1.1.1-neoforge-mc1.21.jar |
| Redstone Pen | 1.11.42 | redstonepen-1.21-neoforge-1.11.42.jar |
| Refined Fluid Substitution | 1.21.1-2.0.1 | refinedfluidsubstitution-neoforge-1.21.1-2.0.1.jar |
| Refined Storage | 2.0.9 | refinedstorage-neoforge-2.0.9.jar |
| Refined Storage - Curios Integration | 1.0.0 | refinedstorage-curios-integration-1.0.0.jar |
| Refined Storage - JEI Integration | 1.0.0 | refinedstorage-jei-integration-neoforge-1.0.0.jar |
| Refined Storage - Mekanism Integration | 1.2.0 | refinedstorage-mekanism-integration-1.2.0.jar |
| Refined Storage - Quartz Arsenal | 1.0.8 | refinedstorage-quartz-arsenal-neoforge-1.0.8.jar |
| Refined Types | 1.21.1-0.3.2 | refined-types-1.21.1-0.3.2.jar |
| Refined Wireless Upgrades | 1.21.1-2.1.3 | refinedwirelessupgrades-neoforge-1.21.1-2.1.3.jar |
| Regions Unexplored | 0.5.9 | regions_unexplored-neoforge-1.21.1-0.5.9.jar |
| Relics | 0.12.14 | relics-1.21.1-0.12.14.jar |
| Reliquary Reincarnations | 2.0.87 | reliquary-1.21.1-2.0.87.1606.jar |
| reliquified_artifacts | 1.0.13 | reliquified_artifacts-1.21.1-1.0.13.jar |
| Repeatable Trial Vaults | 1.0.3 | repeatable_trial_vaults-neoforge-1.21-1.0.3.jar |
| Repurposed Structures | 7.5.22+1.21.1-neoforge | repurposed_structures-7.5.22+1.21.1-neoforge.jar |
| Resourceful Lib | 3.0.12 | resourcefullib-neoforge-1.21-3.0.12.jar |
| Resourcefulconfig | 3.0.11 | resourcefulconfig-neoforge-1.21-3.0.11.jar |
| Restrictions | 1.21-7.0.3 | restrictions-1.21-7.0.3.jar |
| RFToolsBase | 1.21-6.0.14 | rftoolsbase-1.21-6.0.14.jar |
| RFToolsBuilder | 1.21-7.0.11 | rftoolsbuilder-1.21-7.0.11.jar |
| RFToolsPower | 1.21-7.0.9 | rftoolspower-1.21-7.0.9.jar |
| RFToolsStorage | 1.21-6.0.6 | rftoolsstorage-1.21-6.0.6.jar |
| RFToolsUtility | 1.21-7.0.16 | rftoolsutility-1.21-7.0.16.jar |
| Rhino | 2101.2.8-build.91 | rhino-2101.2.8-build.91.jar |
| Roots Classic | 1.21.1-1.5.10 | RootsClassic-1.21.1-1.5.10.jar |
| ScalableCatsForce |  | ScalableCatsForce-NeoForge-3.7.1-build-11-with-library.jar |
| Searchables | 1.0.2 | Searchables-neoforge-1.21.1-1.0.2.jar |
| SecurityCraft | 1.10.2.1 | [1.21.1] SecurityCraft v1.10.2.1.jar |
| Shiny! | 1.21.1-1.3.0 | shiny-1.21.1-1.3.0.jar |
| Shrink | 2.0.1.47 | shrink-2.0.1.47-neoforge.jar |
| Silent Gear | 4.2.7 | silent-gear-1.21.1-neoforge-4.2.7.jar |
| Silent Gear Metalworks | 1.21.1-1.5.0 | sgearmetalworks-1.21.1-1.5.0.jar |
| Silent Lib | 10.6.0 | silent-lib-1.21.1-neoforge-10.6.0.jar |
| Silent's Gems | 5.1.3 | silentgems-1.21.1-neoforge-5.1.3.jar |
| Simple Backups | 1.21-4.0.30 | SimpleBackups-1.21-4.0.30.jar |
| Simple Magnets | 1.1.13 | simplemagnets-1.1.13-neoforge-mc1.21.jar |
| Simple Weather | 1.0.13-hotfix | simple_weather-1.0.13-hotfix.jar |
| Simply Light | 1.5.3 | simplylight-1.5.3+1.21.1-b4.jar |
| SmartBrainLib | 1.16.11 | SmartBrainLib-neoforge-1.21.1-1.16.11.jar |
| SmithingTemplateViewer | 1.0.4 | smithingtemplateviewer-1.0.4.jar |
| Sodium | 0.8.13+mc1.21.1 | sodium-neoforge-0.8.13+mc1.21.1.jar |
| Sodium Extra | 0.9.5+mc1.21.1 | sodium-extra-neoforge-0.9.5+mc1.21.1.jar |
| Sophisticated Backpacks | 3.26.27 | sophisticatedbackpacks-1.21.1-3.26.27.2292.jar |
| Sophisticated Backpacks Create Integration | 0.2.3 | sophisticatedbackpackscreateintegration-1.21.1-0.2.3.194.jar |
| Sophisticated Core | 1.5.51 | sophisticatedcore-1.21.1-1.5.51.2541.jar |
| Sophisticated Storage | 1.6.30 | sophisticatedstorage-1.21.1-1.6.30.2280.jar |
| Sophisticated Storage Create Integration | 0.1.25 | sophisticatedstoragecreateintegration-1.21.1-0.1.25.260.jar |
| Sophisticated Storage In Motion | 0.10.40 | sophisticatedstorageinmotion-1.21.1-0.10.40.413.jar |
| Soulplied Energistics | 1.0.3 | soulplied_energistics-1.0.3.jar |
| spark | 1.10.124 | spark-1.10.124-neoforge.jar |
| Spice of Life: Carrot Edition | 1.16.6 | solcarrot-1.21.1-1.16.6.jar |
| Starbunclemania | 1.5.9 | starbunclemania-1.21.1-1.5.9.jar |
| Step Crafter | 1.21.1-0.1.12 | stepcrafter-neoforge-1.21.1-0.1.12.jar |
| StevesCarts2 | 1.2.18 | stevescarts-1.21-1.2.18-neoforge.jar |
| Storage Delight | 26.09.17-1.21-neoforge | storagedelight-26.09.17-1.21-neoforge.jar |
| Structory | 1.3.17 | Structory_26.2_v1.3.7.jar |
| Structory: Towers | 1.0.16 | Structory_Towers_26.1_v1.0.16.jar |
| Structurize | 1.0.840-1.21.1 | structurize-1.0.840-1.21.1.jar |
| Stylecolonies | 1.15.68-1.21.1 | stylecolonies-1.15.68-1.21.1.jar |
| Super Factory Manager (SFM) | 4.34.0 | Super Factory Manager (SFM)-MC1.21.1-4.34.0.jar |
| SuperMartijn642's Config Library | 1.1.8 | supermartijn642configlib-1.1.8-neoforge-mc1.21.jar |
| SuperMartijn642's Core Lib | 1.1.29 | supermartijn642corelib-1.1.29-neoforge-mc1.21.jar |
| Supplementaries | 1.21.1-4.1.7 | supplementaries-1.21.1-4.1.7-neoforge.jar |
| Sushi Go Crafting | 0.6.7 | sushigocrafting-1.21-0.6.7.jar |
| Sussy Sniffers | 1.21.1-0.1.3 | sussysniffers-1.21.1-0.1.3.jar |
| Tempad | 3.0.4 | tempad-1.21.1-3.0.4-all.jar |
| TerraBlender | 4.1.0.8 | TerraBlender-neoforge-1.21.1-4.1.0.8.jar |
| Tesseract API | 1.12.24-1.21.1 | tesseract-api-neoforge-1.12.24-1.21.1.jar |
| The Aether | 1.5.10 | aether-1.21.1-1.5.10-neoforge.jar |
| The Bumblezone | 7.20.2+1.21.1-neoforge | the_bumblezone-7.20.2-1.21.1-neoforge.jar |
| The Twilight Forest | 4.8.3345 | twilightforest-1.21.1-4.8.3345-universal.jar |
| The Undergarden | 0.9.7 | The_Undergarden-1.21.1-0.9.7.jar |
| Theurgy | 1.80.1 | theurgy-1.21.1-neoforge-1.80.1.jar |
| Theurgy KubeJS | 1.6.0 | theurgy_kubejs-1.21.1-neoforge-1.6.0.jar |
| Time In A Bottle | 6.5.4 | tiab-neoforge-6.5.4.jar |
| Titanium | 4.0.57 | titanium-1.21-4.0.57.jar |
| Toast Control | 9.0.1 | ToastControl-1.21.1-9.0.1.jar |
| Tool Belt | 2.2.10 | ToolBelt-1.21.1-2.2.10.jar |
| Torchmaster | 21.1.13 | torchmaster-neoforge-1.21.1-21.1.13.jar |
| ToroHealth-Continued | 1.4.0-beta | torohealth-continued-neoforge-1.21.1-1.4.0-beta.jar |
| Towns and Towers | 1.13.11 | t_and_t-fabric-neoforge-1.13.11.jar |
| Towntalk | 1.2.0 | towntalk-1.2.0.jar |
| Transfer Labels | 0.1.9 | transfer_labels-0.1.9.jar |
| Trash Cans | 1.1.3 | trashcans-1.1.3-neoforge-mc1.21.jar |
| TrashSlot | 21.1.11 | trashslot-neoforge-1.21.1-21.1.11.jar |
| Tree Tap | 1.21.1-0.4.6 | treetap-1.21.1-0.4.6.jar |
| UI Library Mod | 1.0.212-1.21.1-snapshot | blockui-1.0.212-1.21.1-snapshot.jar |
| Underground Villages Mod | 4.0.3 | UndergroundVillages-neoforge-1.21.1-4.0.3.jar |
| Universal Grid | 1.21.1-0.3.3 | universalgrid-neoforge-1.21.1-0.3.3.jar |
| Universal Sawmill | 1.21-1.9.3 | sawmill-1.21-1.9.3-neoforge.jar |
| Unrestricted | 1.21.1-1.0.0 | unrestricted-1.21.1-1.0.0.jar |
| Uranus | 2.4.1-bugfix | uranus-2.4.1-bugfix-1.21.1-neoforge.jar |
| Utilitarian | 1.21.1-0.20.0 | utilitarian-1.21.1-0.20.0.jar |
| Utility vest | 1.3.1 | utilityvest-1.3.1.jar |
| Valhelsia Core | 1.1.6 | valhelsia_core-neoforge-1.21.1-1.1.6.jar |
| ValkyrieLib | 3.2.2 | valkyrielib-neoforge-1.21.1-3.2.2.jar |
| Variants&Ventures | 1.0.31 | variantsandventures-neoforge-1.0.31-mc1.21.1.jar |
| Villages&Pillages | 2.0.0 | villagesandpillages-neoforge-2.0.0+mc1.21.1.jar |
| Waystones | 21.1.48 | waystones-neoforge-1.21.1-21.1.48.jar |
| When Dungeons Arise | 2.1.68 | DungeonsArise-1.21.1-2.1.68-release.jar |
| Wireless Chargers | 1.0.9+a | wirelesschargers-1.0.9a-neoforge-mc1.21.jar |
| Wither Skeleton Tweaks | 10.1.1 | WitherSkeletonTweaks-1.21.1-10.1.1.jar |
| Wits | 1.3.1 | wits-neoforge-1.3.1.jar |
| XNet | 1.21-7.0.10 | xnet-1.21-7.0.10.jar |
| XTones Reworked | 1.1.1-1.21.1 | xtonesreworked-1.1.1-1.21.1.jar |
| XyCraft Core | 0.7.53 | xycraft_core-0.7.53-all.jar |
| XyCraft Machines | 0.7.53 | xycraft_machines-0.7.53.jar |
| XyCraft Override | 0.7.53 | xycraft_override-0.7.53.jar |
| XyCraft World | 0.7.53 | xycraft_world-0.7.53.jar |
| Yeetus Experimentus | 87.0.0 | yeetusexperimentus-neoforge-87.0.0.jar |
| YetAnotherConfigLib | 3.8.2+1.21.1-neoforge | yet_another_config_lib_v3-3.8.2+1.21.1-neoforge.jar |
| YUNG's API | 1.21.1-NeoForge-5.1.9 | YungsApi-1.21.1-NeoForge-5.1.9.jar |
| YUNG's Better Desert Temples | 1.21.1-NeoForge-4.1.5 | YungsBetterDesertTemples-1.21.1-NeoForge-4.1.5.jar |
| YUNG's Better Dungeons | 1.21.1-NeoForge-5.1.4 | YungsBetterDungeons-1.21.1-NeoForge-5.1.4.jar |
| YUNG's Better End Island | 1.21.1-NeoForge-3.1.2 | YungsBetterEndIsland-1.21.1-NeoForge-3.1.2.jar |
| YUNG's Better Jungle Temples | 1.21.1-NeoForge-3.1.2 | YungsBetterJungleTemples-1.21.1-NeoForge-3.1.2.jar |
| YUNG's Better Mineshafts | 1.21.1-NeoForge-5.1.1 | YungsBetterMineshafts-1.21.1-NeoForge-5.1.1.jar |
| YUNG's Better Nether Fortresses | 1.21.1-NeoForge-3.1.5 | YungsBetterNetherFortresses-1.21.1-NeoForge-3.1.5.jar |
| YUNG's Better Ocean Monuments | 1.21.1-NeoForge-4.1.2 | YungsBetterOceanMonuments-1.21.1-NeoForge-4.1.2.jar |
| YUNG's Better Strongholds | 1.21.1-NeoForge-5.1.3 | YungsBetterStrongholds-1.21.1-NeoForge-5.1.3.jar |
| YUNG's Better Witch Huts | 1.21.1-NeoForge-4.1.1 | YungsBetterWitchHuts-1.21.1-NeoForge-4.1.1.jar |
| YUNG's Extras | 1.21.1-NeoForge-5.1.1 | YungsExtras-1.21.1-NeoForge-5.1.1.jar |
| Zero CORE 2 | 1.21.1-2.4.21 | ZeroCore2-1.21.1-2.4.21.jar |
