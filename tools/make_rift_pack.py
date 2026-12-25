"""Builds the HollowRift datapack and the coordinates block for dw_hollow_rift.js.

Datapack (datapacks/HollowRift.zip):
  dimension dwquests:the_hollow  - an empty void under the End's sky (needs one server restart to appear)
  function dwrift:build_ledge    - the Rift ledge, bridge and path on the spawn island (relative to the spawnhub_center marker)
  function dwrift:remove_ledge   - puts the island back exactly as it was
  function dwrift:build_arena    - the whole arena with its drifting debris, in the Hollow
  function dwrift:reset_arena    - re-lays the arena itself (no debris) after a fight; the script calls it
"""
import json, math, os, zipfile
import make_hollow_rift as M

C = "@e[type=marker,tag=spawnhub_center,limit=1]"
DIM = "dwquests:the_hollow"
ARENA_Y = 64
OFF = (-4, 186, 3)            # spawnhub rel -> world blocks (marker at -3.625, 186.98, 3.644: ~x floors to x - 4, ~y to y + 186, ~z to z + 3)
LATE = ("chain", "cataclysm:void_lantern_block")   # placed after their supports


def bid(b):
    if b == "chain": return "chain[axis=y]"
    if b.endswith("obsidian_pillar"): return b + "[axis=y]"
    if b.endswith("_slab"): return b + "[type=bottom]"
    return b


def emit(vox, rel=True):
    """fill/setblock lines, runs merged along x; supports first, hanging things after"""
    out = []
    for late in (False, True):
        keys = sorted((k for k, b in vox.items() if (b in LATE) == late), key=lambda k: (k[1], k[2], k[0]))
        i = 0
        while i < len(keys):
            x, y, z = keys[i]; b = vox[keys[i]]; j = i
            while j + 1 < len(keys) and keys[j + 1] == (keys[j][0] + 1, y, z) and vox[keys[j + 1]] == b: j += 1
            x2 = keys[j][0]; p = "~" if rel else ""
            out.append(f"fill {p}{x} {p}{y} {p}{z} {p}{x2} {p}{y} {p}{z} {bid(b)}" if x2 != x else f"setblock {p}{x} {p}{y} {p}{z} {bid(b)}")
            i = j + 1
    return out


def disc(cells, axis, tag, rel_pos):
    """block_display rows of black concrete filling a gate's opening (walk-through void surface).
    rel_pos(x, y, z) -> the coordinate text used in the summon."""
    rows = {}
    for x, y, z in cells: rows.setdefault(y, []).append(z if axis == 'z' else x)
    out = []
    for y, s in sorted(rows.items()):
        a, b = min(s), max(s); w = b - a + 1
        x, z = cells[0][0], cells[0][2]
        if axis == 'z':      # ring spans z, plane at block x
            pos = rel_pos(x + 0.5 - 0.03, y, a); sc = f"[0.06f,1f,{w}f]"
        else:                # ring spans x, plane at block z
            pos = rel_pos(a, y, z + 0.5 - 0.03); sc = f"[{w}f,1f,0.06f]"
        out.append(f"summon block_display {pos} {{Tags:[\"dw_rift\",\"{tag}\"],block_state:{{Name:\"minecraft:black_concrete\"}},"
                   f"brightness:{{sky:15,block:15}},transformation:{{left_rotation:[0f,0f,0f,1f],right_rotation:[0f,0f,0f,1f],"
                   f"translation:[0f,0f,0f],scale:{sc}}}}}")
    return out


def staged(name, prefix_cmds, body, suffix_cmds, run_ctx, chunk=3000, delay="5t"):
    """function `name` runs prefix, then the body in chunks (each a tick or so apart, under run_ctx), then suffix"""
    F = {}
    parts = [body[i:i + chunk] for i in range(0, len(body), chunk)] or [[]]
    for k, part in enumerate(parts, 1):
        F[f"{name}_{k}_blocks"] = part
        nxt = [f"schedule function dwrift:{name}_{k + 1} {delay}"] if k < len(parts) else suffix_cmds
        F[f"{name}_{k}"] = [f"{run_ctx} run function dwrift:{name}_{k}_blocks"] + nxt
    F[name] = prefix_cmds + [f"schedule function dwrift:{name}_1 40t"]
    return F


def main():
    ledge, lcells = M.ledge()
    arena, ecells = M.arena()
    F = {}

    # ---------- the ledge on the spawn island ----------
    xs = [k[0] for k in ledge]; zs = [k[2] for k in ledge]
    area = f"~{min(xs) - 2} ~{min(zs) - 2} ~{max(xs) + 2} ~{max(zs) + 2}"
    lbody = emit(ledge)
    ldisc = disc(lcells, 'z', "dw_rift_disc_island", lambda x, y, z: f"~{x} ~{y} ~{z}")
    F.update(staged("build_ledge",
        [f"execute unless entity {C} run tellraw @a {{\"text\":\"No spawnhub marker found.\",\"color\":\"red\"}}",
         f"execute at {C} run forceload add {area}",
         "tellraw @a {\"text\":\"Opening the Hollow Rift...\",\"color\":\"light_purple\"}"],
        lbody,
        [f"execute at {C} run kill @e[type=block_display,tag=dw_rift_disc_island,distance=..150]",
         *[f"execute at {C} align xyz run {c}" for c in ldisc],
         f"execute at {C} run forceload remove {area}",
         "tellraw @a {\"text\":\"The Hollow Rift has opened on the island's west edge.\",\"color\":\"light_purple\"}"],
        f"execute at {C}"))
    # undo: every touched spot back to what the island had there (air where it had nothing)
    isl = {(x, y, z): b for x, y, z, b in json.load(open("preview_blocks_v3.json"))["vox"]}
    undo = {}
    for k in ledge:
        undo[k] = isl.get(k, "air")
    rm = [c for c in emit({k: b for k, b in undo.items() if b == "air"})] + emit({k: b for k, b in undo.items() if b != "air"})
    F.update(staged("remove_ledge",
        [f"execute at {C} run forceload add {area}", f"execute at {C} run kill @e[type=block_display,tag=dw_rift_disc_island,distance=..150]"],
        rm, [f"execute at {C} run forceload remove {area}", "tellraw @a {\"text\":\"The Hollow Rift ledge was removed.\",\"color\":\"gray\"}"],
        f"execute at {C}"))

    # ---------- the arena in the Hollow ----------
    core = {k: b for k, b in arena.items() if math.hypot(k[0], k[2]) <= M.R + 2 or (abs(k[0]) <= 8 and -48 <= k[2] <= 0)}
    edisc = disc(ecells, 'x', "dw_rift_disc_hollow", lambda x, y, z: f"{x} {ARENA_Y + y} {z}")
    ctx = f"execute in {DIM} positioned 0 {ARENA_Y} 0"
    fl = f"execute in {DIM} run forceload"
    F.update(staged("build_arena",
        [f"{fl} add -64 -64 64 64", "tellraw @a[tag=dw_admin_build] {\"text\":\"Building the Hollow...\",\"color\":\"light_purple\"}"],
        emit(arena),
        [f"execute in {DIM} run kill @e[type=block_display,tag=dw_rift_disc_hollow]",
         *[f"execute in {DIM} run {c}" for c in edisc],
         f"{fl} remove -64 -64 64 64",
         "tellraw @a {\"text\":\"The Hollow is built.\",\"color\":\"light_purple\"}"],
        ctx))
    # reset: clear the arena's space first (what the boss broke or players placed), then re-lay it
    clear = []
    for y in range(-24, 16, 1):
        clear.append(f"fill ~-24 ~{y} ~-24 ~24 ~{y} ~24 air")
    clear.append("fill ~-8 ~-6 ~-48 ~8 ~12 ~-25 air")
    F.update(staged("reset_arena",
        [f"{fl} add -32 -52 32 32"],
        clear + emit(core),
        [f"execute in {DIM} run kill @e[type=item,x=-40,y=20,z=-60,dx=80,dy=100,dz=100]",
         f"execute in {DIM} run kill @e[type=experience_orb,x=-40,y=20,z=-60,dx=80,dy=100,dz=100]",
         f"{fl} remove -32 -52 32 32"],
        ctx, chunk=2500, delay="2t"))

    # ---------- the dimension ----------
    dim_type = {"ultrawarm": False, "natural": False, "coordinate_scale": 1.0, "has_skylight": False, "has_ceiling": False,
                "ambient_light": 0.08, "fixed_time": 18000, "monster_spawn_light_level": 0, "monster_spawn_block_light_limit": 0,
                "piglin_safe": False, "bed_works": False, "respawn_anchor_works": False, "has_raids": False,
                "logical_height": 256, "min_y": 0, "height": 256, "infiniburn": "#minecraft:infiniburn_end", "effects": "minecraft:the_end"}
    dim = {"type": DIM, "generator": {"type": "minecraft:flat", "settings": {"biome": "minecraft:the_void", "layers": [],
           "lakes": False, "features": False, "structure_overrides": []}}}

    os.makedirs("da-world-atm10/server/datapacks", exist_ok=True)
    out = "da-world-atm10/server/datapacks/HollowRift.zip"
    with zipfile.ZipFile(out, "w", zipfile.ZIP_DEFLATED) as z:
        z.writestr("pack.mcmeta", json.dumps({"pack": {"pack_format": 48, "description": "Event Horizon - The Hollow Rift: a void boss arena in its own dimension"}}, indent=2))
        z.writestr("data/dwquests/dimension_type/the_hollow.json", json.dumps(dim_type, indent=2))
        z.writestr("data/dwquests/dimension/the_hollow.json", json.dumps(dim, indent=2))
        for n, lines in F.items():
            z.writestr(f"data/dwrift/function/{n}.mcfunction", "\n".join(lines) + "\n")
    total = sum(len(v) for v in F.values())
    print(out, os.path.getsize(out), "bytes,", len(F), "functions,", total, "lines")

    # ---------- coordinates for the script ----------
    def rows(cells, along):            # y -> [lo, hi] of the opening
        r = {}
        for c in cells:
            r.setdefault(c[1], []).append(c[along])
        return {y: [min(v), max(v)] for y, v in r.items()}
    w = lambda x, y, z: (x + OFF[0], y + OFF[1], z + OFF[2])
    lw = [w(*c) for c in lcells]
    ew = [(x, y + ARENA_Y, z) for x, y, z in ecells]
    js = {
        "island": {"plane_x": lw[0][0], "rows": rows(lw, 2),
                   "centre": [lw[0][0] + 0.5, sum(c[1] for c in lw) / len(lw) + 0.5, sum(c[2] for c in lw) / len(lw) + 0.5],
                   "back": [M.LEDGE[0] + 3 + OFF[0] + 0.5, OFF[1], M.LEDGE[1] + OFF[2] + 0.5]},
        "hollow": {"plane_z": ew[0][2], "rows": rows(ew, 0),
                   "centre": [sum(c[0] for c in ew) / len(ew) + 0.5, sum(c[1] for c in ew) / len(ew) + 0.5, ew[0][2] + 0.5],
                   "arrive": [M.ENTRY[0] + 0.5, ARENA_Y + 1, M.ENTRY[1] + 2.5]},
        "arena": {"y": ARENA_Y, "r": M.R},
    }
    json.dump(js, open("rift_coords.json", "w"), indent=1)
    print(json.dumps(js)[:600])


if __name__ == "__main__":
    main()
