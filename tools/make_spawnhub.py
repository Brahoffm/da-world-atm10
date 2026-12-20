"""Generates the SpawnHub datapack for Minecraft 1.21.1 / All the Mods 10.

A glass biodome on a round platform high above spawn, held up by four stepped legs,
with a portal that sends players to a random spot within RTP_RADIUS of spawn.

Run:  python make_spawnhub.py   ->  writes SpawnHub.zip next to this script.
Tweak the settings below and re-run to change the build or the teleport radius.
"""
import json, math, os, random, zipfile

R = 24                 # platform radius (blocks)
DOME_R = 25            # glass dome radius, centred on the platform surface
SPAWN_Y = 251          # Y you stand at when running /function spawnhub:build
LEG_BOTTOM_Y = 40      # legs and tube reach down to this Y (they don't replace terrain)
RTP_RADIUS = 500       # max distance from spawn (circle) players can land
RTP_MIN = 48           # don't land directly under the dome
PORTAL_Z = -12         # portal sits this many blocks north of the spawn point
CLAIM_RADIUS = 48      # blocks around spawn claimed by FTB Chunks

random.seed(7)  # same build every time
DEPTH = SPAWN_Y - LEG_BOTTOM_Y   # how far below the spawn point the legs go
cmds = []
add = cmds.append
vox = {}  # (x, y, z) relative to the spawn point -> block


def put(x, y, z, block):
    vox[(x, y, z)] = block


def in_disc(x, z, r):
    return x * x + z * z <= r * r


def zone(x, z):
    """Which biome area a top-surface block belongs to."""
    if in_disc(x, z, 6.5):
        return "plaza"
    if abs(x) <= 1 and PORTAL_Z <= z <= -6:
        return "path"
    if z < 0 and x < 0:
        return "snow"
    if z < 0 and x > 0:
        return "mushroom"
    return "meadow"


# ---------------- platform ----------------
for x in range(-R - 1, R + 2):
    for z in range(-R - 1, R + 2):
        d = math.hypot(x, z)
        if d <= R:
            zn = zone(x, z)
            top = {"plaza": "stone_bricks", "path": "stone_bricks", "snow": "snow_block",
                   "mushroom": "mycelium", "meadow": "grass_block"}[zn]
            if zn == "plaza" and d <= 3.5:
                top = "polished_andesite"
            put(x, -1, z, top)
            put(x, -2, z, "dirt")
            put(x, -3, z, "smooth_stone")
            put(x, -4, z, "smooth_quartz")
        elif d <= R + 1:
            # rim: black and white band around the edge, white lip on top
            band = "polished_blackstone" if (int(math.degrees(math.atan2(z, x)) // 6) % 2) else "quartz_pillar"
            put(x, -1, z, "smooth_quartz")
            put(x, -2, z, band)
            put(x, -3, z, band)
            put(x, -4, z, "smooth_quartz")
            put(x, 0, z, "smooth_quartz_slab")
put(0, -1, 0, "chiseled_stone_bricks")
for z in range(PORTAL_Z + 1, -5):
    put(0, -1, z, "mossy_stone_bricks")

# ---------------- glass dome ----------------
for x in range(-DOME_R, DOME_R + 1):
    for z in range(-DOME_R, DOME_R + 1):
        for y in range(1, DOME_R + 1):
            d = math.sqrt(x * x + y * y + z * z)
            if DOME_R - 1 < d <= DOME_R and math.hypot(x, z) <= R + 1:
                put(x, y, z, "glass")
# close the gap between the dome's base and the rim lip
for x in range(-R - 1, R + 2):
    for z in range(-R - 1, R + 2):
        if R < math.hypot(x, z) <= R + 1 and (x, 1, z) not in vox:
            put(x, 1, z, "glass")

# ---------------- decorations ----------------
def tree(x, z, log, leaves, h):
    for dx in range(-2, 3):
        for dz in range(-2, 3):
            for dy in (h - 2, h - 1):
                if abs(dx) + abs(dz) < 4:
                    put(x + dx, dy, z + dz, leaves + "[persistent=true]")
    for dx, dz in ((0, 0), (1, 0), (-1, 0), (0, 1), (0, -1)):
        put(x + dx, h, z + dz, leaves + "[persistent=true]")
    for y in range(0, h):
        put(x, y, z, log)


def spruce(x, z):
    for y in range(1, 7):
        rad = 2 if y in (2, 4) else 1
        if y == 6:
            rad = 0
        for dx in range(-rad, rad + 1):
            for dz in range(-rad, rad + 1):
                if abs(dx) + abs(dz) <= rad + (1 if rad == 2 else 0):
                    put(x + dx, y, z + dz, "spruce_leaves[persistent=true]")
    for y in range(0, 6):
        put(x, y, z, "spruce_log")
    put(x, 7, z, "snow[layers=2]")


def huge_mushroom(x, z, h, r):
    for dx in range(-r, r + 1):
        for dz in range(-r, r + 1):
            if abs(dx) == r and abs(dz) == r:
                continue
            put(x + dx, h, z + dz, "red_mushroom_block")
            if (abs(dx) == r or abs(dz) == r):
                put(x + dx, h - 1, z + dz, "red_mushroom_block")
    for y in range(0, h):
        put(x, y, z, "mushroom_stem")


# snowy north-west: spruces, ice spikes, snow cover
for (x, z) in [(-8, -14), (-15, -8), (-12, -16), (-18, -3), (-5, -19), (-17, -12)]:
    spruce(x, z)
for (x, z, h) in [(-10, -6, 5), (-14, -14, 7), (-20, -8, 4)]:
    for y in range(h):
        put(x, y, z, "packed_ice")
        if y < h // 2:
            for dx, dz in ((1, 0), (-1, 0), (0, 1), (0, -1)):
                put(x + dx, y, z + dz, "packed_ice")
# mushroom north-east
for (x, z, h, r) in [(9, -10, 6, 2), (16, -6, 8, 3), (12, -17, 7, 2), (5, -18, 5, 1)]:
    huge_mushroom(x, z, h, r)
# meadow south: oak and birch trees, a pond and a small farm
for (x, z, log, lv) in [(-12, 8, "oak_log", "oak_leaves"), (-6, 16, "birch_log", "birch_leaves"),
                        (8, 14, "oak_log", "oak_leaves"), (17, 5, "birch_log", "birch_leaves"),
                        (-18, 4, "oak_log", "oak_leaves"), (2, 20, "oak_log", "oak_leaves")]:
    tree(x, z, log, lv, 5)
for x in range(10, 17):
    for z in range(14, 20):
        if in_disc(x - 13, z - 17, 3.2) and in_disc(x, z, R - 2):
            put(x, -1, z, "water")
            put(x, -2, z, "sand")
for x in range(-16, -8):
    for z in range(13, 19):
        if not in_disc(x, z, R - 2):
            continue
        if x == -12:
            put(x, -1, z, "water")
        else:
            put(x, -1, z, "farmland[moisture=7]")
            put(x, 0, z, "wheat[age=7]")

flowers = ["poppy", "dandelion", "cornflower", "azure_bluet", "oxeye_daisy", "short_grass"]
for x in range(-R + 2, R - 1):
    for z in range(-R + 2, R - 1):
        if not in_disc(x, z, R - 2) or (x, 0, z) in vox or (x, -1, z) not in vox:
            continue
        zn, ground = zone(x, z), vox[(x, -1, z)]
        r = random.random()
        if zn == "snow" and ground == "snow_block" and r < 0.5:
            put(x, 0, z, "snow[layers=1]")
        elif zn == "mushroom" and ground == "mycelium" and r < 0.06:
            put(x, 0, z, random.choice(["red_mushroom", "brown_mushroom"]))
        elif zn == "meadow" and ground == "grass_block" and r < 0.15:
            put(x, 0, z, random.choice(flowers))

# hidden light blocks so mobs can't spawn inside the dome at night
for x in range(-R + 4, R - 3, 7):
    for z in range(-R + 4, R - 3, 7):
        if in_disc(x, z, R - 3) and (x, 8, z) not in vox:
            put(x, 8, z, "light[level=15]")
for a in range(0, 360, 30):
    x, z = round((R - 1) * math.cos(math.radians(a))), round((R - 1) * math.sin(math.radians(a)))
    put(x, 0, z, "lantern")

# portal frame (5 wide, 6 tall, 3x5 walk-through opening)
pz = PORTAL_Z
for x in range(-3, 4):
    put(x, -1, pz, "crying_obsidian")
for y in range(0, 5):
    put(-2, y, pz, "obsidian")
    put(2, y, pz, "obsidian")
for x in range(-2, 3):
    put(x, 5, pz, "crying_obsidian")
put(-2, 2, pz, "crying_obsidian")
put(2, 2, pz, "crying_obsidian")
for x in range(-1, 2):
    for y in range(0, 5):
        vox.pop((x, y, pz), None)
put(-3, 0, pz, "lantern")
put(3, 0, pz, "lantern")
put(0, 6, pz, "end_rod")
# keep the walkway clear
for z in range(pz + 1, -5):
    for x in range(-1, 2):
        for y in range(0, 8):
            vox.pop((x, y, z), None)

# ---------------- emit the voxels as fill runs ----------------
add("# SpawnHub build: run standing where players should spawn (e.g. /tp @s SX 251 SZ)")
add("kill @e[type=marker,tag=spawnhub]")
add("summon marker ~ ~ ~ {Tags:[\"spawnhub\",\"spawnhub_center\"]}")
add("summon marker ~ 0 ~ {Tags:[\"spawnhub\",\"spawnhub_ground\"]}")
add("forceload add ~ ~")
add("setworldspawn ~ ~ ~")
C2 = DOME_R + 2
for y in range(-6, DOME_R + 2):   # clear the area, one layer at a time (fill size limit)
    add(f"fill ~-{C2} ~{y} ~-{C2} ~{C2} ~{y} ~{C2} air")

# solid blocks first, plants and lights last so they have something to sit on
late = ("snow", "poppy", "dandelion", "cornflower", "azure_bluet", "oxeye_daisy", "short_grass",
        "red_mushroom", "brown_mushroom", "wheat", "lantern", "end_rod", "light", "water")


def emit(filter_late):
    keys = sorted(k for k, b in vox.items() if b.split("[")[0].startswith(late) == filter_late)
    keys.sort(key=lambda k: (k[1], k[2], k[0]))
    i = 0
    while i < len(keys):
        x, y, z = keys[i]
        b = vox[keys[i]]
        j = i
        while j + 1 < len(keys) and keys[j + 1] == (keys[j][0] + 1, y, z) and vox[keys[j + 1]] == b:
            j += 1
        x2 = keys[j][0]
        add(f"fill ~{x} ~{y} ~{z} ~{x2} ~{y} ~{z} {b}" if x2 != x else f"setblock ~{x} ~{y} ~{z} {b}")
        i = j + 1


emit(False)
emit(True)

# ---------------- legs and central tube (down to LEG_BOTTOM_Y, never replacing terrain) ----------------
REPL = "replace #minecraft:replaceable"
TIERS = 12
top_y, bot_y = -5, -DEPTH
for leg in range(4):
    sx = 1 if leg in (0, 3) else -1
    sz = 1 if leg in (0, 1) else -1
    for t in range(TIERS):
        f = t / (TIERS - 1)                     # 0 = bottom tier, 1 = top tier
        y1 = round(bot_y + (top_y - bot_y) * t / TIERS)
        y2 = round(bot_y + (top_y - bot_y) * (t + 1) / TIERS) - 1 if t < TIERS - 1 else top_y
        h = round(6 - 4 * f)                    # half width: 6 at the bottom, 2 at the top
        off = (R + 6) - (R + 6 - (R - 6)) * f   # legs lean outward toward the ground
        cx, cz = round(sx * off / math.sqrt(2)), round(sz * off / math.sqrt(2))
        add(f"fill ~{cx-h} ~{y1} ~{cz-h} ~{cx+h} ~{y2} ~{cz+h} quartz_bricks {REPL}")
        for ex, ez in ((cx - h, cz - h), (cx + h, cz - h), (cx - h, cz + h), (cx + h, cz + h)):
            add(f"fill ~{ex} ~{y1} ~{ez} ~{ex} ~{y2} ~{ez} polished_blackstone_bricks {REPL}")
        add(f"fill ~{cx-h} ~{y2} ~{cz-h} ~{cx+h} ~{y2} ~{cz+h} smooth_quartz {REPL}")
add(f"fill ~-1 ~{bot_y} ~-1 ~1 ~-5 ~1 light_blue_stained_glass {REPL}")
add(f"fill ~ ~{bot_y} ~ ~ ~-5 ~ sea_lantern")

# spawn waystone on the plaza, facing the spawn point (Waystones mod)
add("setblock ~ ~ ~4 waystones:waystone[facing=north,half=lower]")
add("setblock ~ ~1 ~4 waystones:waystone[facing=north,half=upper]")
add("tellraw @s {\"text\":\"SpawnHub built here. World spawn set to this spot. Now run /ftbteams server create Spawn and /ftbchunks admin claim_as Spawn 48 standing here.\",\"color\":\"green\"}")
build = cmds

# ---------------- runtime functions ----------------
C = "@e[type=marker,tag=spawnhub_center,limit=1]"
W = R + 20  # half-size of the area under the dome watched for falling players
load = [
    "scoreboard objectives add spawnhub.tries dummy",
]
tick = [
    # portal particles
    f"execute at {C} align xyz positioned ~0.5 ~2.5 ~{pz}.5 run particle minecraft:portal ~ ~ ~ 0.8 1.3 0.1 0.4 10",
    f"execute at {C} align xyz positioned ~0.5 ~2.5 ~{pz}.5 run particle minecraft:reverse_portal ~ ~ ~ 0.8 1.3 0.1 0.01 3",
    # hint when close to the portal
    f"execute at {C} align xyz positioned ~0.5 ~ ~{pz+3}.5 as @a[distance=..3.5] run title @s actionbar {{\"text\":\"Walk into the portal to go to a random spot in the wild\",\"color\":\"light_purple\"}}",
    # walk-through detection: 3 wide x 5 tall opening, 1 block deep
    f"execute at {C} align xyz positioned ~-1 ~ ~{pz} as @a[gamemode=!spectator,dx=2,dy=4,dz=0] run function spawnhub:enter",
    # slow falling for anyone who falls off the platform (like FTB Evolution 2's pyramid)
    f"execute at {C} align xyz positioned ~-{W} ~-34 ~-{W} as @a[dx={2*W},dy=29,dz={2*W}] run effect give @s slow_falling 3 0 true",
    # safety net: anyone who drifts far below the platform goes back to spawn
    f"execute at {C} align xyz positioned ~-{W} ~-70 ~-{W} as @a[dx={2*W},dy=35,dz={2*W}] at {C} run tp @s ~ ~ ~",
]
enter = [
    "scoreboard players set @s spawnhub.tries 0",
    "function spawnhub:rtp",
    "effect give @s resistance 5 4 true",
    "effect give @s slow_falling 3 0 true",
    "playsound minecraft:entity.enderman.teleport player @s ~ ~ ~ 1 1",
    "title @s title {\"text\":\"Into the wild!\",\"color\":\"light_purple\"}",
]
rtp = [
    "scoreboard players add @s spawnhub.tries 1",
    f"execute at {C} run spreadplayers ~ ~ 0 {RTP_RADIUS} false @s",
    # spreadplayers uses a square; retry until inside the circle and not under the dome
    f"execute if score @s spawnhub.tries matches ..30 at @s positioned ~ 0 ~ unless entity @e[type=marker,tag=spawnhub_ground,distance={RTP_MIN}..{RTP_RADIUS},limit=1] run function spawnhub:rtp",
]
# Grief protection (FTB Teams + FTB Chunks) can't live in a function: those mods' commands
# fail to load inside datapack functions. Run these two in chat after building instead:
#   /ftbteams server create Spawn
#   /execute positioned <spawn x> 251 <spawn z> run ftbchunks admin claim_as Spawn 48
remove = [
    f"execute at {C} run forceload remove ~ ~",
    "kill @e[type=marker,tag=spawnhub]",
    "tellraw @s {\"text\":\"SpawnHub portal disabled (blocks left in place).\",\"color\":\"yellow\"}",
]

# ---------------- write the zip ----------------
mcmeta = {"pack": {
    "description": "SpawnHub: glass biodome spawn + random teleport portal",
    "pack_format": 48,  # Minecraft 1.21.1 (ATM10 / NeoForge)
}}
funcs = {"build": build, "load": load, "tick": tick, "enter": enter, "rtp": rtp,
         "remove": remove}
here = os.path.dirname(os.path.abspath(__file__))
out = os.path.join(here, "SpawnHub.zip")
with zipfile.ZipFile(out, "w", zipfile.ZIP_DEFLATED) as z:
    z.writestr("pack.mcmeta", json.dumps(mcmeta, indent=2))
    for name, lines in funcs.items():
        z.writestr(f"data/spawnhub/function/{name}.mcfunction", "\n".join(lines) + "\n")
    z.writestr("data/minecraft/tags/function/load.json", json.dumps({"values": ["spawnhub:load"]}))
    z.writestr("data/minecraft/tags/function/tick.json", json.dumps({"values": ["spawnhub:tick"]}))

# block list for the 3D preview (legs/tube shortened)
with open(os.path.join(here, "preview_blocks.json"), "w") as f:
    json.dump({"vox": [[x, y, z, b.split("[")[0]] for (x, y, z), b in vox.items()]}, f)
print(f"wrote {out}  ({len(build)} build commands, {len(vox)} placed blocks + legs)")
