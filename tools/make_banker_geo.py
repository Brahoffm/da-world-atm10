"""Exports Nyx and Orion (the models in banker_mod_mock.py) as GeckoLib files for the mod.

  vault-mod/src/main/resources/assets/dwvault/{geo,animations}/entity/<nyx|orion>.*.json, textures/entity/<nyx|orion>.png (+ _glowmask)
Same conventions as make_merchant_geo.py. Animations: idle (6 s loop), blink (7 s loop), greet.
"""
import json, math, os, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import numpy as np
from PIL import Image
import banker_mod_mock as BM
import merchant_mod_mock as M

RES = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "vault-mod", "src", "main", "resources", "assets", "dwvault")
SIZE, IDLE_LEN, N = 256, 6.0, 48
NAMES = {(-1, 0, 0): "west", (1, 0, 0): "east", (0, -1, 0): "down", (0, 1, 0): "up", (0, 0, -1): "north", (0, 0, 1): "south"}


def r4(v): return round(float(v), 4)
def brot(r): return [r4(-r[0]), r4(r[1]), r4(-r[2])]


def texel(col, kind, i, j, seed):
    n = M.hsh(np.float64(i + seed * 3), np.float64(j + seed * 5), np.float64(seed * 1.7)); c = np.array(col, float)
    if kind == "cloth": c = c * (0.86 + 0.24 * n)
    elif kind == "metal": c = c * (0.8 + 0.4 * (n > 0.5) * n + 0.15 * ((i + j) % 3 == 0))
    elif kind == "wood": c = c * (0.8 + 0.25 * ((j + (n > 0.7)) % 2) + 0.1 * n)
    elif kind == "void": c = np.array((200, 215, 255.0)) if n > 0.985 else np.array((60, 30, 110.0)) if n > 0.94 else c
    elif kind == "sigil": c = c * (0.75 + 0.35 * n)
    return tuple(int(max(0, min(255, v))) for v in c)


def export(who):
    BM.use(who)
    tex = Image.new("RGBA", (SIZE, SIZE)); glow = Image.new("RGBA", (SIZE, SIZE)); tp, gp = tex.load(), glow.load()
    cur, seed, bones = [0, 0, 0], [0], []
    def alloc(w, h):
        if cur[0] + w > SIZE: cur[0] = 0; cur[1] += cur[2]; cur[2] = 0
        x, y = cur[0], cur[1]; cur[0] += w; cur[2] = max(cur[2], h); assert y + h <= SIZE, "atlas full"; return x, y
    def cube(frm, to, col, gl, kind, al, origin):
        d, faces = to - frm, {}
        assert (d > 0).all(), (who, frm, to)
        for n, name in NAMES.items():
            fw, fh = (d[0], d[2]) if name in ("up", "down") else (d[0], d[1]) if name in ("north", "south") else (d[2], d[1])
            aw, ah = max(1, math.ceil(fw - 1e-6)), max(1, math.ceil(fh - 1e-6)); x, y = alloc(aw, ah); seed[0] += 1
            for i in range(aw):
                for j in range(ah):
                    c = texel(col, kind, i, j, seed[0]) + (int(255 * al),); tp[x + i, y + j] = c
                    if gl or (kind == "void" and c[2] == 255): gp[x + i, y + j] = c          # the helmet's stars shine too
            faces[name] = {"uv": [x, y], "uv_size": [r4(max(fw, .01)), r4(max(fh, .01))]}
        return {"origin": [r4(v) for v in frm + origin], "size": [r4(v) for v in d], "uv": faces}
    order = []
    def walk(b, parent, at):
        piv = at + b.pivot; e = {"name": b.name, "pivot": [r4(v) for v in piv]}; order.append(b.name)
        if parent: e["parent"] = parent
        if any(b.rest): e["rotation"] = brot(b.rest)
        cs = [cube(f, t, c, g, k, al, piv) for f, t, c, g, k, al in b.boxes]
        if cs: e["cubes"] = cs
        bones.append(e); [walk(k, b.name, piv) for k in b.kids]
    walk(M.ROOT, None, np.zeros(3)); assert len(set(order)) == len(order), "duplicate bone names"

    idle = {}
    for name in order:
        rots, poss = {}, {}
        for k in range(N + 1):
            t = k / N; r, off = BM.anim(name, t, False)
            if name == "wheel" and k == N: r = (0, 0, 180)       # ends where the loop starts (the wheel is symmetric)
            key = "%.4f" % (t * IDLE_LEN); rots[key] = [r4(v * (.5 if name == "head" else 1)) for v in brot(r)]; poss[key] = [r4(v) for v in off]
        ch = {}
        if any(abs(v) > 1e-4 for r in rots.values() for v in r): ch["rotation"] = rots
        if any(abs(v) > 1e-4 for p in poss.values() for v in p): ch["position"] = poss
        if ch: idle[name] = ch
    ease = lambda keys: {k: {"post": v, "lerp_mode": "catmullrom"} for k, v in keys.items()}
    hold = lambda r: ease({"0.0": [0, 0, 0], "0.35": brot(r), "1.2": brot(r), "1.7": [0, 0, 0]})
    greet = {"root": {"rotation": hold((-8, 0, 0))}}               # leans in; Nyx lifts her key, Orion his little world
    greet["key" if who == "nyx" else "world"] = {"position": ease({"0.0": [0, 0, 0], "0.35": [0, 3.5, 0], "1.2": [0, 3.5, 0], "1.7": [0, 0, 0]})}
    anims = {"idle": {"loop": True, "animation_length": IDLE_LEN, "bones": idle}, "greet": {"animation_length": 1.7, "bones": greet},
             "blink": {"loop": True, "animation_length": 7.0, "bones": {"eyes": {"scale": {"0.0": [1, 1, 1], "3.1": [1, 1, 1], "3.15": [1, .1, 1], "3.25": [1, .1, 1], "3.3": [1, 1, 1], "7.0": [1, 1, 1]}}}}}
    for sub in ("geo", "animations", "textures"): os.makedirs(os.path.join(RES, sub, "entity"), exist_ok=True)
    geo = {"format_version": "1.12.0", "minecraft:geometry": [{"description": {"identifier": "geometry." + who, "texture_width": SIZE, "texture_height": SIZE,
           "visible_bounds_width": 4, "visible_bounds_height": 4, "visible_bounds_offset": [0, 1.5, 0]}, "bones": bones}]}
    json.dump(geo, open(os.path.join(RES, "geo", "entity", who + ".geo.json"), "w"), separators=(",", ":"))
    json.dump({"format_version": "1.8.0", "animations": anims}, open(os.path.join(RES, "animations", "entity", who + ".animation.json"), "w"), separators=(",", ":"))
    tex.save(os.path.join(RES, "textures", "entity", who + ".png")); glow.save(os.path.join(RES, "textures", "entity", who + "_glowmask.png"))
    print(who, len(bones), "bones", sum(len(b.get("cubes", [])) for b in bones), "cubes, atlas to y =", cur[1] + cur[2])


for w in ("nyx", "orion"): export(w)
