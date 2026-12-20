"""Spawn island lighting: places invisible light blocks (level 15) so every spot a mob could
stand on the spawn island has block light 1 or more. In 1.21 hostile mobs only spawn at block
light 0, so nothing hostile spawns on the island.

Reads preview_blocks_v3.json (written by make_spawnhub.py) and writes SpawnLights.zip, a datapack:
  /function spawnlights:place   light up the island (run from the console or in game)
  /function spawnlights:remove  take the light blocks away again
Light blocks are invisible, have no hitbox and are replaced by anything a player places there.
Placing uses "keep", so it never replaces a block that is already there.
"""
import json, sys, zipfile, collections, os

SRC = sys.argv[1] if len(sys.argv) > 1 else "preview_blocks_v3.json"
OUT = sys.argv[2] if len(sys.argv) > 2 else "SpawnLights.zip"
LEVEL = 15
C = "@e[type=marker,tag=spawnhub_center,limit=1]"

solid = {(x, y, z) for x, y, z, _ in json.load(open(SRC))["vox"]}
xs = [p[0] for p in solid]; ys = [p[1] for p in solid]; zs = [p[2] for p in solid]
lo = (min(xs) - 1, min(ys) - 1, min(zs) - 1); hi = (max(xs) + 1, max(ys) + 2, max(zs) + 1)
inside = lambda p: all(lo[i] <= p[i] <= hi[i] for i in range(3))
air = lambda p: p not in solid and inside(p)

# Every air cell with a block under it counts as a place a mob could spawn (conservative:
# slabs, glass and the like are counted too, and every block is treated as blocking light).
spawnable = sorted({(x, y + 1, z) for x, y, z in solid if air((x, y + 1, z))}, key=lambda p: (p[1], p[0], p[2]))

SP = set(spawnable)
lit = {}  # cell -> brightest block light from our lights
def shine(src):
    best = {src: LEVEL}; q = collections.deque([src])
    while q:
        p = q.popleft(); l = best[p] - 1
        if l < 1: continue
        for d in ((1,0,0),(-1,0,0),(0,1,0),(0,-1,0),(0,0,1),(0,0,-1)):
            n = (p[0]+d[0], p[1]+d[1], p[2]+d[2])
            if air(n) and best.get(n, 0) < l:
                best[n] = l; q.append(n)
    for p, l in best.items():
        if lit.get(p, 0) < l: lit[p] = l

lights = []
for p in spawnable:
    if p in lit: continue
    # put the light a few blocks further along the row (still on a lit-able floor spot) so each
    # one covers fresh ground instead of the edge it was found at
    cand = p
    for k in range(7, 0, -1):
        for q in ((p[0]+k, p[1], p[2]+k), (p[0]+k, p[1], p[2]), (p[0], p[1], p[2]+k)):
            if q in SP:
                cand = q; break
        if cand != p: break
    lights.append(cand); shine(cand)
    if p not in lit:  # the chosen spot could not reach it: light the spot itself
        lights.append(p); shine(p)

missing = [p for p in spawnable if p not in lit]
assert not missing, missing[:5]

def sb(p, block, mode=""):
    return f"execute at {C} run setblock ~{p[0]} ~{p[1]} ~{p[2]} {block}{mode}"

place = [sb(p, f"minecraft:light[level={LEVEL}]", " keep") for p in lights]
remove = [f"execute at {C} if block ~{p[0]} ~{p[1]} ~{p[2]} minecraft:light run setblock ~{p[0]} ~{p[1]} ~{p[2]} minecraft:air" for p in lights]
fl_add = f"execute at {C} run forceload add ~-80 ~-80 ~80 ~80"
fl_rem = f"execute at {C} run forceload remove ~-80 ~-80 ~80 ~80"
nomark = 'execute unless entity ' + C + ' run tellraw @a {"text":"No spawnhub marker found, so the spawn island could not be lit.","color":"red"}'

files = {
    "pack.mcmeta": json.dumps({"pack": {"pack_format": 48, "description": "Da World: spawn island lighting"}}, indent=1),
    "data/spawnlights/function/place.mcfunction": "\n".join([nomark, fl_add, "schedule function spawnlights:place_go 40t"]),
    "data/spawnlights/function/place_go.mcfunction": "\n".join(place + [fl_rem,
        'tellraw @a [{"text":"Spawn island lit: ","color":"gold"},{"text":"%d light blocks placed","color":"yellow"}]' % len(lights)]),
    "data/spawnlights/function/remove.mcfunction": "\n".join([nomark, fl_add, "schedule function spawnlights:remove_go 40t"]),
    "data/spawnlights/function/remove_go.mcfunction": "\n".join(remove + [fl_rem,
        'tellraw @a {"text":"Spawn island light blocks removed","color":"gold"}']),
}
with zipfile.ZipFile(OUT, "w", zipfile.ZIP_DEFLATED) as z:
    for n, t in files.items(): z.writestr(n, t + "\n")
json.dump({"lights": lights}, open(os.path.splitext(OUT)[0] + "_points.json", "w"))
print(f"{len(spawnable)} spawnable spots, {len(lights)} light blocks, all covered -> {OUT}")
