"""The Hollow Rift: a void boss arena in its own dimension, and the Rift shrine on the spawn island's SW pad.

arena()  -> {(x, y, z): block}  around the arena centre (0, 0, 0) = the floor's top layer; the dimension places it at y 64
shrine() -> {(x, y, z): block}  relative to the SW pad centre, y -1 = the island's floor layer (same as the pad)
Blocks are full ids ("ns:name", vanilla without a namespace).
"""
import math, random

VS = "eternal_starlight:"; CA = "cataclysm:"
R = 21                       # arena floor radius
ENTRY = (0, -37)             # arrival platform centre
ENTRY_R = 5.5
PORTAL_Z = -41               # exit gate on the far side of the arrival platform


def blob(v, cx, cy, cz, r, mats, rng):
    for x in range(int(cx - r - 1), int(cx + r + 2)):
        for y in range(int(cy - r - 1), int(cy + r + 2)):
            for z in range(int(cz - r - 1), int(cz + r + 2)):
                if math.dist((x, y, z), (cx, cy, cz)) <= r + rng.uniform(-0.4, 0.3):
                    v[(x, y, z)] = rng.choice(mats)


def underside(v, cx, cz, r, depth, rng):
    """an inverted rocky cone hanging under a round platform, veined with glowing void stone"""
    for x in range(int(cx - r - 1), int(cx + r + 2)):
        for z in range(int(cz - r - 1), int(cz + r + 2)):
            d = math.hypot(x - cx, z - cz)
            if d > r: continue
            k = 1 - d / r
            h = int(1 + depth * (k ** 0.8) + rng.uniform(-1.2, 1.2) * k * 3)
            for y in range(-1, -h - 1, -1):
                roll = rng.random()
                if roll < 0.04: b = CA + "void_stone"
                elif roll < 0.10: b = "crying_obsidian"
                elif roll < 0.40: b = VS + "cobbled_voidstone"
                elif roll < 0.55: b = "obsidian"
                else: b = VS + "voidstone"
                v[(x, y, z)] = b


def gate(v, cx, cz, axis, base_y, r=3.6):
    """a round gate in a vertical plane: axis 'x' = the ring spans x (you walk through it along z).
    Returns the opening's cells (where the script draws the vortex and catches players)."""
    open_cells = []
    cy = base_y + r + 0.5
    ring = {}
    for a in range(-8, 9):
        for y in range(base_y - 1, int(base_y + 2 * r + 4)):
            d = math.hypot(a, y - cy)
            if r - 0.45 <= d <= r + 0.95: ring[(a, y)] = d
            elif d < r - 0.45 and y >= base_y: open_cells.append((cx + a, y, cz) if axis == 'x' else (cx, y, cz + a))
    for (a, y), d in list(ring.items()):                            # close corner-only joins so the ring reads solid
        for da, dy in ((1, 1), (1, -1)):
            if (a + da, y + dy) in ring and (a + da, y) not in ring and (a, y + dy) not in ring:
                ring[(a + da, y)] = math.hypot(a + da, y - cy)
    for (a, y), d in ring.items():
        x, z = (cx + a, cz) if axis == 'x' else (cx, cz + a)
        ang = math.degrees(math.atan2(y - cy, a)) % 360
        cardinal = min(abs(ang - c) for c in (0, 90, 180, 270, 360)) < 12
        if d <= r + 0.2: b = CA + "void_stone"                       # the glowing inner band
        elif cardinal: b = CA + "chiseled_obsidian_bricks"
        else: b = CA + "obsidian_bricks"
        v[(x, y, z)] = b
        if (x, y, z) in open_cells: open_cells.remove((x, y, z))
    for a in (-3, -2, -1, 0, 1, 2, 3):                                # plinth
        x, z = (cx + a, cz) if axis == 'x' else (cx, cz + a)
        v[(x, base_y - 1, z)] = CA + "chiseled_obsidian_bricks"
    return open_cells


def arena(seed=11):
    rng = random.Random(seed)
    v = {}
    # ---- main floor ----
    for x in range(-R - 1, R + 2):
        for z in range(-R - 1, R + 2):
            d = math.hypot(x, z)
            if d > R + 0.3: continue
            ang = math.degrees(math.atan2(z, x)) % 360
            spoke = min(abs((ang - 22.5) % 45 - 22.5), 45) * math.pi / 180 * d < 0.6 and 5 <= d <= 17
            if d < 1.6: b = CA + "void_stone"
            elif d < 3.6: b = "crying_obsidian"
            elif d < 4.6: b = CA + "obsidian_bricks"
            elif spoke: b = VS + "glowing_voidstone"
            elif d < 9: b = VS + "polished_voidstone"
            elif d < 10: b = "amethyst_block"
            elif d < 17: b = VS + ("voidstone_tiles" if int(ang // 22.5) % 2 else "voidstone_bricks")
            elif d < 18: b = VS + "glowing_voidstone"
            elif d < 20.4: b = CA + "obsidian_bricks"
            else: b = CA + "chiseled_obsidian_bricks"
            v[(x, 0, z)] = b
    underside(v, 0, 0, R + 0.3, 22, rng)
    # ---- rim, pillars, lanterns ----
    for x in range(-R - 1, R + 2):
        for z in range(-R - 1, R + 2):
            d = math.hypot(x, z)
            if 20.4 <= d <= R + 0.3 and not (abs(x) <= 2 and z < 0):
                v[(x, 1, z)] = CA + "polished_obsidian"
    for k in range(8):
        a = math.radians(22.5 + 45 * k)
        px, pz = round(19.2 * math.cos(a)), round(19.2 * math.sin(a))
        v[(px, 1, pz)] = CA + "chiseled_obsidian_bricks"
        for y in range(2, 9): v[(px, y, pz)] = CA + "obsidian_pillar"
        v[(px, 9, pz)] = CA + "void_lantern_block"
        hx, hz = round(21.5 * math.cos(a + 0.39)), round(21.5 * math.sin(a + 0.39))
        for y in range(-1, -5, -1):                                       # chains with lanterns under the rim
            if (hx, y, hz) in v: continue
            v[(hx, y, hz)] = "chain"
        v[(hx, -5, hz)] = CA + "void_lantern_block"
    # ---- bridge ----
    for z in range(-32, -19):
        for x in range(-2, 3):
            if math.hypot(x, z) <= R - 0.5 and z > -20: continue
            v[(x, 0, z)] = VS + ("glowing_voidstone" if x == 0 and z % 3 == 0 else "voidstone_bricks") if abs(x) < 2 else CA + "polished_obsidian"
            if abs(x) == 2: v[(x, 1, z)] = CA + "polished_obsidian_slab"
            v[(x, -1, z)] = VS + "voidstone"
            if abs(x) < 2 and z % 4 == 0: v[(x, -2, z)] = "obsidian"
    # ---- arrival platform and the way home ----
    ex, ez = ENTRY
    for x in range(int(ex - ENTRY_R - 1), int(ex + ENTRY_R + 2)):
        for z in range(int(ez - ENTRY_R - 1), int(ez + ENTRY_R + 2)):
            d = math.hypot(x - ex, z - ez)
            if d > ENTRY_R: continue
            v[(x, 0, z)] = CA + "obsidian_bricks" if d > ENTRY_R - 1.2 else (VS + "glowing_voidstone" if d < 1.2 else VS + "polished_voidstone")
    underside(v, ex, ez, ENTRY_R, 9, rng)
    exit_cells = gate(v, 0, PORTAL_Z, 'x', 1, r=2.6)
    # ---- drifting debris ----
    for _ in range(16):
        a = rng.uniform(0, math.tau); d = rng.uniform(29, 52)
        blob(v, d * math.cos(a), rng.uniform(-14, 12), d * math.sin(a), rng.uniform(1.2, 2.8),
             [VS + "voidstone", VS + "cobbled_voidstone", "obsidian", "crying_obsidian", CA + "void_stone"], rng)
    return v, exit_cells


SHRINE_R = 11
def shrine():
    """the Rift on the SW pad (pad centre = 0, 0). The gate faces north (-z), towards the path from spawn."""
    v = {}
    for x in range(-SHRINE_R - 4, SHRINE_R + 5):
        for z in range(-SHRINE_R - 4, SHRINE_R + 5):
            d = math.hypot(x, z)
            if SHRINE_R - 1 < d <= SHRINE_R + 2.2:                      # the pad's outer band: void instead of quartz
                v[(x, -1, z)] = CA + "polished_obsidian"
                v[(x, 0, z)] = "air"
                if int(math.degrees(math.atan2(z, x)) // 15) % 2 == 0 and d > SHRINE_R + 0.4: v[(x, 0, z)] = CA + "obsidian_brick_slab"
                continue
            if d > SHRINE_R - 1: continue
            ang = math.degrees(math.atan2(z, x)) % 360
            spoke = min(abs((ang - 22.5) % 45 - 22.5), 45) * math.pi / 180 * d < 0.6 and 3 <= d <= 8
            if d < 2.6: b = "crying_obsidian"
            elif d < 3.6: b = CA + "obsidian_bricks"
            elif spoke: b = VS + "glowing_voidstone"
            elif d < 8: b = VS + ("polished_voidstone" if int(d) % 2 else "voidstone_bricks")
            elif d < 9: b = "amethyst_block"
            else: b = CA + "obsidian_bricks"
            v[(x, -1, z)] = b
    for k in range(6):                                                   # six short pillars round the edge
        a = math.radians(30 + 60 * k)
        px, pz = round(9.6 * math.cos(a)), round(9.6 * math.sin(a))
        if pz < -6: continue                                             # keep the north side open
        v[(px, 0, pz)] = CA + "chiseled_obsidian_bricks"
        for y in (1, 2, 3): v[(px, y, pz)] = CA + "obsidian_pillar"
        v[(px, 4, pz)] = CA + "void_lantern_block"
    cells = gate(v, 0, 1, 'x', 1, r=4.4)
    return v, cells


if __name__ == "__main__":
    a, ec = arena(); s, sc = shrine()
    print("arena", len(a), "exit cells", len(ec), "shrine", len(s), "rift cells", len(sc))


# ---------------- the Rift on the island's outer edge (west of the SW pad), in spawnhub-relative coordinates ----------------
LEDGE = (-74, 34)            # ledge centre, floating past the rim (the rim's stone edge is at x -59 here)
LEDGE_R = 9.5
RIM_X = -59
PATH_FROM_X = -47            # just short of the SW pad's outer band (its posts stay)
LEDGE_GATE_X = -81           # the gate stands on the ledge's far (west) side; you walk west into it


def ledge(seed=5):
    rng = random.Random(seed)
    v = {}
    lx, lz = LEDGE
    # void path across the grass from the SW pad to the rim (3 wide), glowing every 3rd block
    for x in range(RIM_X + 1, PATH_FROM_X + 1):
        for z in (33, 34, 35):
            v[(x, -1, z)] = VS + "glowing_voidstone" if z == 34 and x % 3 == 0 else VS + ("polished_voidstone" if z == 34 else "voidstone_bricks")
            v[(x, 0, z)] = "air"                                       # clears flowers
    # bridge over the edge
    for x in range(int(lx + LEDGE_R) - 1, RIM_X + 1):
        for z in range(32, 37):
            if abs(z - 34) <= 1:
                v[(x, -1, z)] = VS + ("glowing_voidstone" if z == 34 and x % 3 == 0 else "voidstone_bricks")
                v[(x, 0, z)] = "air"
            else:
                v[(x, -1, z)] = CA + "polished_obsidian"; v[(x, 0, z)] = CA + "polished_obsidian_slab"
            v[(x, -2, z)] = VS + "voidstone"
            if abs(z - 34) <= 1 and x % 3 == 0: v[(x, -3, z)] = "obsidian"
    # the ledge
    for x in range(int(lx - LEDGE_R - 1), int(lx + LEDGE_R + 2)):
        for z in range(int(lz - LEDGE_R - 1), int(lz + LEDGE_R + 2)):
            d = math.hypot(x - lx, z - lz)
            if d > LEDGE_R: continue
            ang = math.degrees(math.atan2(z - lz, x - lx)) % 360
            spoke = min(abs((ang - 22.5) % 45 - 22.5), 45) * math.pi / 180 * d < 0.6 and 3 <= d <= 7.5
            if d < 2.1: b = "crying_obsidian"
            elif d < 3.1: b = CA + "obsidian_bricks"
            elif spoke: b = VS + "glowing_voidstone"
            elif d < 7.5: b = VS + ("polished_voidstone" if int(d) % 2 else "voidstone_bricks")
            elif d < 8.5: b = "amethyst_block"
            else: b = CA + "obsidian_bricks"
            v[(x, -1, z)] = b
    sub = {}
    underside(sub, lx, lz, LEDGE_R, 14, rng)
    for (x, y, z), b in sub.items(): v[(x, y - 1, z)] = b
    # rim of slabs, with gaps for the bridge (east) and the gate (west)
    for x in range(int(lx - LEDGE_R - 1), int(lx + LEDGE_R + 2)):
        for z in range(int(lz - LEDGE_R - 1), int(lz + LEDGE_R + 2)):
            d = math.hypot(x - lx, z - lz)
            if LEDGE_R - 0.9 <= d <= LEDGE_R and abs(z - lz) > 2:
                v[(x, 0, z)] = CA + "polished_obsidian_slab"
    # pillars with lanterns, and chains with lanterns hanging under the ledge
    for k, deg in enumerate((60, 120, 240, 300)):
        a = math.radians(deg)
        px, pz = round(lx + 8.2 * math.cos(a)), round(lz + 8.2 * math.sin(a))
        v[(px, 0, pz)] = CA + "chiseled_obsidian_bricks"
        for y in range(1, 5): v[(px, y, pz)] = CA + "obsidian_pillar"
        v[(px, 5, pz)] = CA + "void_lantern_block"
    for deg in (30, 150, 210, 330):
        a = math.radians(deg)
        hx, hz = round(lx + 9.6 * math.cos(a)), round(lz + 9.6 * math.sin(a))
        top = -2
        while (hx, top, hz) in v: top -= 1
        for y in range(top, top - 4, -1): v[(hx, y, hz)] = "chain"
        v[(hx, top - 4, hz)] = CA + "void_lantern_block"
    cells = gate(v, LEDGE_GATE_X + 3, lz, 'z', 0, r=4.4)
    return v, cells
