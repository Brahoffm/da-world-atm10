"""Generates the SpawnHub datapack (v2) for Minecraft 1.21.1 / All the Mods 10.

A main glass dome with four smaller themed hub domes around it, joined by glass tunnels,
all on white quartz bases with dark ribs, floating high above spawn on stepped legs.

  Main dome (centre) - meadow garden, the random-teleport portal, the spawn waystone, an antenna spire
  Frost Hub  (north) - snow, spruces, ice spikes, frozen pond
  Mushroom Hub (east) - mycelium, giant mushrooms
  End Hub    (south) - end stone, purpur, chorus, end rods
  Nether Hub (west)  - crimson / warped forest, basalt, lava under glass

Run:  python make_spawnhub.py   ->  SpawnHub.zip + preview_blocks.json next to this script.
Then, standing at the existing spawn point (on the old platform's centre block):  /function spawnhub:build
The build clears the old single dome and its legs first.
"""
import json, math, os, random, zipfile

MAIN_R = 20            # main dome radius
HUB_R = 12             # hub dome radius
HUB_D = 38             # distance from spawn to each hub's centre
SPAWN_Y = 251          # Y you stand at when running /function spawnhub:build
LEG_BOTTOM_Y = 40
RTP_RADIUS = 500
RTP_MIN = 64
PORTAL_Z = -12
OLD_R = 24             # v1 platform radius (for clearing its legs)

random.seed(7)
DEPTH = SPAWN_Y - LEG_BOTTOM_Y
cmds = []
add = cmds.append
vox = {}

HUBS = {  # name: (centre x, centre z, theme)
    "frost": (0, -HUB_D), "mushroom": (HUB_D, 0), "end": (0, HUB_D), "nether": (-HUB_D, 0)}
THEME_GROUND = {"main": ("grass_block", "dirt"), "frost": ("snow_block", "dirt"), "mushroom": ("mycelium", "dirt"),
                "end": ("end_stone", "end_stone"), "nether": ("netherrack", "netherrack")}
ACCENT = {"main": "lime_concrete", "frost": "light_blue_concrete", "mushroom": "red_concrete",
          "end": "purpur_block", "nether": "crimson_planks"}


def put(x, y, z, b): vox[(x, y, z)] = b
def get(x, y, z): return vox.get((x, y, z))
def clear(x, y, z): vox.pop((x, y, z), None)


DOMES = [("main", 0, 0, MAIN_R)] + [(n, cx, cz, HUB_R) for n, (cx, cz) in HUBS.items()]


def which(x, z):
    for n, cx, cz, r in DOMES:
        if (x - cx) ** 2 + (z - cz) ** 2 <= r * r:
            return n, cx, cz, r
    return None


# ---------------- platforms ----------------
for n, cx, cz, r in DOMES:
    top, under = THEME_GROUND[n]
    for x in range(cx - r - 1, cx + r + 2):
        for z in range(cz - r - 1, cz + r + 2):
            d = math.hypot(x - cx, z - cz)
            if d <= r - 1:
                put(x, -1, z, top); put(x, -2, z, under); put(x, -3, z, "smooth_stone"); put(x, -4, z, "smooth_quartz")
            elif d <= r + 1:
                band = "polished_blackstone" if int(math.degrees(math.atan2(z - cz, x - cx)) // 8) % 2 else "quartz_pillar"
                put(x, -1, z, "smooth_quartz"); put(x, -2, z, band); put(x, -3, z, band); put(x, -4, z, "smooth_quartz")

# main plaza and paths
for x in range(-7, 8):
    for z in range(-7, 8):
        d = math.hypot(x, z)
        if d <= 6.5: put(x, -1, z, "polished_andesite" if d <= 3.5 else "stone_bricks")
put(0, -1, 0, "chiseled_stone_bricks")
for (dx, dz) in ((0, -1), (1, 0), (0, 1), (-1, 0)):         # paths from the plaza to each tunnel
    for s in range(7, MAIN_R + 1):
        for w in (-1, 0, 1):
            x, z = dx * s + (w if dz else 0), dz * s + (w if dx else 0)
            put(x, -1, z, "mossy_stone_bricks" if w == 0 else "stone_bricks")

# ---------------- drums (white walls) and ribbed glass domes ----------------
def dome(n, cx, cz, r):
    for x in range(cx - r - 1, cx + r + 2):
        for z in range(cz - r - 1, cz + r + 2):
            d = math.hypot(x - cx, z - cz)
            ang = math.degrees(math.atan2(z - cz, x - cx)) % 360
            if r <= d <= r + 1:                       # drum, 3 high, with dark windows between quartz pillars
                for y in range(0, 3):
                    pillar = int(ang // 15) % 2 == 0
                    put(x, y, z, "quartz_pillar" if pillar or y == 0 else ("black_stained_glass" if y == 1 else "smooth_quartz"))
                put(x, 3, z, ACCENT[n] if int(ang // 15) % 2 else "smooth_quartz")
            for y in range(4, r + 4):                 # dome: sphere centred 3 above the floor
                dist = math.sqrt((x - cx) ** 2 + (y - 3) ** 2 + (z - cz) ** 2)
                if r < dist <= r + 1:
                    lat = (y - 3) / (r + 1)
                    rib = min(ang % 30, 30 - ang % 30) < (1.6 if lat < 0.6 else 3.2) or any(abs(lat - b) < 0.05 for b in (0.35, 0.7))
                    if lat > (0.975 if r > 15 else 0.95): put(x, y, z, "smooth_quartz")          # small cap
                    elif rib: put(x, y, z, "polished_blackstone")
                    else: put(x, y, z, "light_blue_stained_glass" if random.random() < 0.7 else "glass")


for dm in DOMES:
    dome(*dm)

# antenna spire on the main dome, like the reference picture
TOP = MAIN_R + 4
for y in range(TOP, TOP + 8): put(0, y, 0, "polished_blackstone_wall" if y < TOP + 6 else "lightning_rod")
for y, w in ((TOP + 2, 2), (TOP + 4, 1)):
    for d in range(-w, w + 1):
        put(d, y, 0, "iron_bars"); put(0, y, d, "iron_bars")
put(0, TOP + 8, 0, "end_rod")

# ---------------- tunnels ----------------
def tunnel(dx, dz):
    def at(s, w): return dx * s + (w if dz else 0), dz * s + (w if dx else 0)
    for s in range(MAIN_R + 2, HUB_D - HUB_R - 1):          # the gap between the two drums
        frame = s == MAIN_R + 2 or s == HUB_D - HUB_R - 2
        for w in range(-3, 4):
            x, z = at(s, w)
            if abs(w) == 3:
                put(x, -1, z, "smooth_quartz"); put(x, -2, z, "quartz_pillar"); put(x, -3, z, "smooth_quartz"); continue
            put(x, -1, z, "mossy_stone_bricks" if w == 0 else "stone_bricks"); put(x, -2, z, "smooth_quartz"); put(x, -3, z, "smooth_quartz")
            if abs(w) == 2:
                for y in range(0, 4): put(x, y, z, "polished_blackstone" if frame or y == 0 else "light_blue_stained_glass")
            put(x, 4, z, "polished_blackstone" if frame or abs(w) == 2 else "light_blue_stained_glass")
    for s in range(MAIN_R - 1, HUB_D - HUB_R + 2):          # doorways through both drums
        for w in (-1, 0, 1):
            x, z = at(s, w)
            for y in range(0, 4): clear(x, y, z)
            if get(x, -1, z) is None: put(x, -1, z, "stone_bricks")


for (dx, dz) in ((0, -1), (1, 0), (0, 1), (-1, 0)):
    tunnel(dx, dz)

# ---------------- decorations ----------------
def free(x, z, r=0):
    return all(get(x + a, y, z + b) is None for a in range(-r, r + 1) for b in range(-r, r + 1) for y in range(0, 3))


def tree(x, z, log, leaves, h):
    for dx in range(-2, 3):
        for dz in range(-2, 3):
            for dy in (h - 2, h - 1):
                if abs(dx) + abs(dz) < 4: put(x + dx, dy, z + dz, leaves + "[persistent=true]")
    for dx, dz in ((0, 0), (1, 0), (-1, 0), (0, 1), (0, -1)): put(x + dx, h, z + dz, leaves + "[persistent=true]")
    for y in range(0, h): put(x, y, z, log)


def spruce(x, z):
    for y in range(1, 7):
        rad = 2 if y in (2, 4) else (0 if y == 6 else 1)
        for dx in range(-rad, rad + 1):
            for dz in range(-rad, rad + 1):
                if abs(dx) + abs(dz) <= rad + (1 if rad == 2 else 0): put(x + dx, y, z + dz, "spruce_leaves[persistent=true]")
    for y in range(0, 6): put(x, y, z, "spruce_log")
    put(x, 7, z, "snow[layers=2]")


def huge_mushroom(x, z, h, r, kind):
    for dx in range(-r, r + 1):
        for dz in range(-r, r + 1):
            if abs(dx) == r and abs(dz) == r: continue
            put(x + dx, h, z + dz, kind)
            if kind == "red_mushroom_block" and (abs(dx) == r or abs(dz) == r): put(x + dx, h - 1, z + dz, kind)
    for y in range(0, h): put(x, y, z, "mushroom_stem")


def fungus(x, z, h, kind):
    stem, wart = ("crimson_stem", "nether_wart_block") if kind == "crimson" else ("warped_stem", "warped_wart_block")
    for dx in range(-2, 3):
        for dz in range(-2, 3):
            if abs(dx) + abs(dz) <= 3:
                put(x + dx, h, z + dz, wart)
                if abs(dx) == 2 or abs(dz) == 2:
                    if random.random() < 0.6: put(x + dx, h - 1, z + dz, wart)
    put(x, h + 1, z, wart)
    put(x + 1, h - 1, z, "shroomlight")
    for y in range(0, h): put(x, y, z, stem)


def chorus(x, z, h):
    for y in range(0, h):
        put(x, y, z, "chorus_plant[down=true,up=true,north=false,south=false,east=false,west=false]" if y else "chorus_plant[down=true,up=true]")
    put(x, h, z, "chorus_flower[age=5]")
    put(x + 1, h - 2, z, "chorus_plant[west=true,up=true]"); put(x + 1, h - 1, z, "chorus_flower[age=5]")


# main meadow garden
for (x, z, log, lv) in [(-12, 8, "oak_log", "oak_leaves"), (-8, 14, "birch_log", "birch_leaves"), (9, 13, "oak_log", "oak_leaves"),
                        (13, 6, "birch_log", "birch_leaves"), (-14, -7, "oak_log", "oak_leaves"), (12, -9, "birch_log", "birch_leaves")]:
    tree(x, z, log, lv, 5)
for x in range(5, 12):
    for z in range(-16, -9):
        if math.hypot(x - 8, z + 13) <= 2.8: put(x, -1, z, "water"); put(x, -2, z, "sand")
for x in range(-11, -4):
    for z in range(10, 16):
        if x == -8: put(x, -1, z, "water")
        else: put(x, -1, z, "farmland[moisture=7]"); put(x, 0, z, "wheat[age=7]")

# frost hub
fx, fz = HUBS["frost"]
for (a, b) in [(-5, -4), (4, -6), (-7, 3), (6, 4), (0, -8)]: spruce(fx + a, fz + b)
for (a, b, h) in [(-3, 6, 5), (7, -1, 6), (-8, -2, 4)]:
    for y in range(h):
        put(fx + a, y, fz + b, "packed_ice")
        if y < h // 2:
            for p, q in ((1, 0), (-1, 0), (0, 1), (0, -1)): put(fx + a + p, y, fz + b + q, "packed_ice")
for x in range(fx - 3, fx + 4):
    for z in range(fz + 0, fz + 5):
        if math.hypot(x - fx, z - fz - 2) <= 2.6: put(x, -1, z, "ice")

# mushroom hub
mx, mz = HUBS["mushroom"]
for (a, b, h, r, k) in [(4, -5, 6, 2, "red_mushroom_block"), (-4, -6, 7, 3, "brown_mushroom_block"), (5, 5, 5, 2, "red_mushroom_block"), (-5, 5, 8, 3, "red_mushroom_block")]:
    huge_mushroom(mx + a, mz + b, h, r, k)

# end hub
ex, ez = HUBS["end"]
for (a, b, h) in [(-6, 3, 6), (6, 2, 5), (0, 8, 7)]:
    for y in range(0, h): put(ex + a, y, ez + b, "purpur_pillar")
    put(ex + a, h, ez + b, "end_rod")
for (a, b, h) in [(-4, -5, 4), (5, -4, 5), (-7, -1, 3), (3, 6, 4)]: chorus(ex + a, ez + b, h)
for y in range(0, 4): put(ex + 7, y, ez - 6, "obsidian")
put(ex + 7, 4, ez - 6, "crying_obsidian")

# nether hub
nx, nz = HUBS["nether"]
for x in range(nx - HUB_R, nx + HUB_R + 1):
    for z in range(nz - HUB_R, nz + HUB_R + 1):
        if get(x, -1, z) == "netherrack":
            put(x, -1, z, "crimson_nylium" if z < nz - 1 else ("warped_nylium" if z > nz + 1 else "netherrack"))
fungus(nx - 4, nz - 6, 6, "crimson"); fungus(nx + 5, nz - 5, 5, "crimson")
fungus(nx - 5, nz + 6, 6, "warped"); fungus(nx + 4, nz + 6, 5, "warped")
for (a, b, h) in [(-8, 0, 4), (7, 1, 5), (-7, 3, 3)]:
    for y in range(0, h): put(nx + a, y, nz + b, "basalt[axis=y]")
for x in range(nx - 2, nx + 3):            # lava pool under a glass floor
    for z in range(nz - 2, nz + 3):
        if abs(x - nx) == 2 or abs(z - nz) == 2: put(x, -1, z, "polished_blackstone_bricks")
        else: put(x, -1, z, "glass"); put(x, -2, z, "lava"); put(x, -3, z, "blackstone")
put(nx - 2, 0, nz + 2, "soul_campfire[lit=true]"); put(nx + 2, 0, nz - 2, "soul_lantern")

# ground cover
flowers = ["poppy", "dandelion", "cornflower", "azure_bluet", "oxeye_daisy", "short_grass"]
for (x, y, z), b in list(vox.items()):
    if y != -1 or get(x, 0, z) is not None: continue
    r = random.random()
    if b == "grass_block" and r < 0.15: put(x, 0, z, random.choice(flowers))
    elif b == "snow_block" and r < 0.5: put(x, 0, z, "snow[layers=1]")
    elif b == "mycelium" and r < 0.07: put(x, 0, z, random.choice(["red_mushroom", "brown_mushroom"]))
    elif b in ("crimson_nylium", "warped_nylium") and r < 0.15: put(x, 0, z, "crimson_roots" if b[0] == "c" else "warped_roots")

# lights so mobs can't spawn (hidden light blocks), lanterns around each drum
for n, cx, cz, r in DOMES:
    for x in range(cx - r + 3, cx + r - 2, 6):
        for z in range(cz - r + 3, cz + r - 2, 6):
            if math.hypot(x - cx, z - cz) <= r - 2 and get(x, 7, z) is None: put(x, 7, z, "light[level=15]")
    for a in range(0, 360, 30 if r > 15 else 45):
        x, z = cx + round((r - 1) * math.cos(math.radians(a))), cz + round((r - 1) * math.sin(math.radians(a)))
        if get(x, 0, z) is None and get(x, -1, z) not in (None, "water"): put(x, 0, z, "soul_lantern" if n == "nether" else "lantern")

# portal (main dome, north of the plaza)
pz = PORTAL_Z
for x in range(-3, 4): put(x, -1, pz, "crying_obsidian")
for y in range(0, 5): put(-2, y, pz, "obsidian"); put(2, y, pz, "obsidian")
for x in range(-2, 3): put(x, 5, pz, "crying_obsidian")
put(-2, 2, pz, "crying_obsidian"); put(2, 2, pz, "crying_obsidian")
for x in range(-1, 2):
    for y in range(0, 5): clear(x, y, pz)
put(-3, 0, pz, "lantern"); put(3, 0, pz, "lantern"); put(0, 6, pz, "end_rod")
for z in range(pz + 1, -5):
    for x in range(-1, 2):
        for y in range(0, 8): clear(x, y, z)
# walkways around the portal to the north tunnel
for z in range(pz - 1, pz + 2):
    for x in (-5, -4, 4, 5):
        put(x, -1, z, "stone_bricks")
        for y in range(0, 4): clear(x, y, z)
for (dx, dz) in ((0, -1), (1, 0), (0, 1), (-1, 0)):     # keep the tunnel walkways clear of decorations
    for s in range(7, HUB_D - HUB_R + 3):
        for w in (-1, 0, 1):
            x, z = dx * s + (w if dz else 0), dz * s + (w if dx else 0)
            if (x, z) != (0, pz) and not (abs(x) <= 2 and z == pz):
                for y in range(0, 4): clear(x, y, z)

# the Hollow Merchant's standing spots (one per hub, matches SPOTS in dw_hollow_merchant.js): keep clear
for (sx, sz) in ((-2, -41), (40, 1), (1, 41), (-34, -3)):
    for a in (-1, 0, 1):
        for b in (-1, 0, 1):
            for y in range(0, 3): clear(sx + a, y, sz + b)

# ---------------- emit ----------------
EXT = HUB_D + HUB_R + 4
add("# SpawnHub v2 build: run standing on the spawn point")
add("kill @e[type=marker,tag=spawnhub]")
add("summon marker ~ ~ ~ {Tags:[\"spawnhub\",\"spawnhub_center\"]}")
add("summon marker ~ 0 ~ {Tags:[\"spawnhub\",\"spawnhub_ground\"]}")
add("forceload add ~ ~")
for (cx, cz) in HUBS.values(): add(f"forceload add ~{cx} ~{cz}")
add("setworldspawn ~ ~ ~")
# clear the v1 build's legs (only its own blocks, never terrain)
TIERS = 12
for leg in range(4):
    sx = 1 if leg in (0, 3) else -1
    sz = 1 if leg in (0, 1) else -1
    for t in range(TIERS):
        f = t / (TIERS - 1)
        y1 = round(-DEPTH + (-5 + DEPTH) * t / TIERS)
        y2 = round(-DEPTH + (-5 + DEPTH) * (t + 1) / TIERS) - 1 if t < TIERS - 1 else -5
        h = round(6 - 4 * f)
        off = (OLD_R + 6) - 12 * f
        cx, cz = round(sx * off / math.sqrt(2)), round(sz * off / math.sqrt(2))
        for b in ("quartz_bricks", "polished_blackstone_bricks", "smooth_quartz"):
            add(f"fill ~{cx-h} ~{y1} ~{cz-h} ~{cx+h} ~{y2} ~{cz+h} air replace {b}")
for y in range(-6, MAIN_R + 14):          # clear the build area layer by layer (fill size limit)
    for qx in (-EXT, 0):
        add(f"fill ~{qx} ~{y} ~-{EXT} ~{qx + EXT} ~{y} ~{EXT} air")

late = ("snow", "poppy", "dandelion", "cornflower", "azure_bluet", "oxeye_daisy", "short_grass", "red_mushroom[", "brown_mushroom[",
        "wheat", "lantern", "soul_lantern", "end_rod", "light", "water", "lava", "crimson_roots", "warped_roots", "chorus", "soul_campfire",
        "lightning_rod", "iron_bars")


def is_late(b):
    name = b.split("[")[0]
    return name in ("red_mushroom", "brown_mushroom") or any(name.startswith(l.rstrip("[")) for l in late if l not in ("red_mushroom[", "brown_mushroom["))


def emit(want_late):
    keys = sorted((k for k, b in vox.items() if is_late(b) == want_late), key=lambda k: (k[1], k[2], k[0]))
    i = 0
    while i < len(keys):
        x, y, z = keys[i]; b = vox[keys[i]]; j = i
        while j + 1 < len(keys) and keys[j + 1] == (keys[j][0] + 1, y, z) and vox[keys[j + 1]] == b: j += 1
        x2 = keys[j][0]
        add(f"fill ~{x} ~{y} ~{z} ~{x2} ~{y} ~{z} {b}" if x2 != x else f"setblock ~{x} ~{y} ~{z} {b}")
        i = j + 1


emit(False)
emit(True)

# legs: the central tube under the main dome, one stepped leg under each hub
REPL = "replace #minecraft:replaceable"
add(f"fill ~-1 ~{-DEPTH} ~-1 ~1 ~-5 ~1 light_blue_stained_glass {REPL}")
add(f"fill ~ ~{-DEPTH} ~ ~ ~-5 ~ sea_lantern")
for (cx, cz) in HUBS.values():
    for t in range(TIERS):
        f = t / (TIERS - 1)
        y1 = round(-DEPTH + (-5 + DEPTH) * t / TIERS)
        y2 = round(-DEPTH + (-5 + DEPTH) * (t + 1) / TIERS) - 1 if t < TIERS - 1 else -5
        h = round(6 - 3 * f)
        add(f"fill ~{cx-h} ~{y1} ~{cz-h} ~{cx+h} ~{y2} ~{cz+h} quartz_bricks {REPL}")
        for ax, az in ((cx - h, cz - h), (cx + h, cz - h), (cx - h, cz + h), (cx + h, cz + h)):
            add(f"fill ~{ax} ~{y1} ~{az} ~{ax} ~{y2} ~{az} polished_blackstone_bricks {REPL}")
        add(f"fill ~{cx-h} ~{y2} ~{cz-h} ~{cx+h} ~{y2} ~{cz+h} smooth_quartz {REPL}")

add("setblock ~ ~ ~4 waystones:waystone[facing=north,half=lower]")
add("setblock ~ ~1 ~4 waystones:waystone[facing=north,half=upper]")
add(f"tellraw @s {{\"text\":\"SpawnHub v2 built. Claim it with: /ftbchunks admin claim_as Spawn {EXT + 4}\",\"color\":\"green\"}}")
build = cmds

# ---------------- runtime functions (unchanged behaviour) ----------------
C = "@e[type=marker,tag=spawnhub_center,limit=1]"
W = EXT + 16
load = ["scoreboard objectives add spawnhub.tries dummy"]
tick = [
    f"execute at {C} align xyz positioned ~0.5 ~2.5 ~{pz}.5 run particle minecraft:portal ~ ~ ~ 0.8 1.3 0.1 0.4 10",
    f"execute at {C} align xyz positioned ~0.5 ~2.5 ~{pz}.5 run particle minecraft:reverse_portal ~ ~ ~ 0.8 1.3 0.1 0.01 3",
    f"execute at {C} align xyz positioned ~0.5 ~ ~{pz+3}.5 as @a[distance=..3.5] run title @s actionbar {{\"text\":\"Walk into the portal to go to a random spot in the wild\",\"color\":\"light_purple\"}}",
    f"execute at {C} align xyz positioned ~-1 ~ ~{pz} as @a[gamemode=!spectator,dx=2,dy=4,dz=0] run function spawnhub:enter",
    f"execute at {C} align xyz positioned ~-{W} ~-34 ~-{W} as @a[dx={2*W},dy=29,dz={2*W}] run effect give @s slow_falling 3 0 true",
    f"execute at {C} align xyz positioned ~-{W} ~-70 ~-{W} as @a[dx={2*W},dy=35,dz={2*W}] at {C} run tp @s ~ ~ ~",
]
enter = ["scoreboard players set @s spawnhub.tries 0", "function spawnhub:rtp", "effect give @s resistance 5 4 true",
         "effect give @s slow_falling 3 0 true", "playsound minecraft:entity.enderman.teleport player @s ~ ~ ~ 1 1",
         "title @s title {\"text\":\"Into the wild!\",\"color\":\"light_purple\"}"]
rtp = ["scoreboard players add @s spawnhub.tries 1",
       f"execute at {C} run spreadplayers ~ ~ 0 {RTP_RADIUS} false @s",
       f"execute if score @s spawnhub.tries matches ..30 at @s positioned ~ 0 ~ unless entity @e[type=marker,tag=spawnhub_ground,distance={RTP_MIN}..{RTP_RADIUS},limit=1] run function spawnhub:rtp"]
remove = [f"execute at {C} run forceload remove ~ ~"] + [f"execute at {C} run forceload remove ~{cx} ~{cz}" for (cx, cz) in HUBS.values()] + [
    "kill @e[type=marker,tag=spawnhub]", "tellraw @s {\"text\":\"SpawnHub portal disabled (blocks left in place).\",\"color\":\"yellow\"}"]

mcmeta = {"pack": {"description": "SpawnHub v2: domed hub spawn + random teleport portal", "pack_format": 48}}
funcs = {"build": build, "load": load, "tick": tick, "enter": enter, "rtp": rtp, "remove": remove}
here = os.path.dirname(os.path.abspath(__file__))
out = os.path.join(here, "SpawnHub.zip")
with zipfile.ZipFile(out, "w", zipfile.ZIP_DEFLATED) as z:
    z.writestr("pack.mcmeta", json.dumps(mcmeta, indent=2))
    for name, lines in funcs.items():
        z.writestr(f"data/spawnhub/function/{name}.mcfunction", "\n".join(lines) + "\n")
    z.writestr("data/minecraft/tags/function/load.json", json.dumps({"values": ["spawnhub:load"]}))
    z.writestr("data/minecraft/tags/function/tick.json", json.dumps({"values": ["spawnhub:tick"]}))
with open(os.path.join(here, "preview_blocks.json"), "w") as f:
    json.dump({"vox": [[x, y, z, b.split("[")[0]] for (x, y, z), b in vox.items()], "hubs": HUBS}, f)
print(f"wrote {out}  ({len(build)} build commands, {len(vox)} blocks)")
