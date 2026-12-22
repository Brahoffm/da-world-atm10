"""Exports the Hollow Merchant (the model in merchant_mod_mock.py) as GeckoLib files for the mod.

  mod/src/main/resources/assets/dwquests/geo/entity/hollow_merchant.geo.json
  mod/src/main/resources/assets/dwquests/textures/entity/hollow_merchant.png (+ _glowmask.png)
  mod/src/main/resources/assets/dwquests/animations/entity/hollow_merchant.animation.json

Conventions (same as the scythe): bedrock coordinates are the mock's own; a rotation (rx, ry, rz) in the mock
is written as (-rx, ry, -rz). Pivots and cube origins are absolute (parent rotations ignored), as bedrock wants.
Animations: idle (6 s loop), face (8 s loop, the wink), bow, arrive, depart.
"""
import json, math, os, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import numpy as np
from PIL import Image
import merchant_mod_mock as M

HERE = os.path.dirname(os.path.abspath(__file__))
RES = os.path.join(HERE, "..", "mod", "src", "main", "resources", "assets", "dwquests")
TW = TH = 256


def r4(v): return round(float(v), 4)
def brot(r): return [r4(-r[0]), r4(r[1]), r4(-r[2])]


# ---------------- texture atlas: every face gets its own little patch ----------------
tex = Image.new("RGBA", (TW, TH), (0, 0, 0, 0)); glow = Image.new("RGBA", (TW, TH), (0, 0, 0, 0))
tp, gp = tex.load(), glow.load()
cur = [0, 0, 0]                                   # shelf packer: x, y, shelf height
rnd = np.random.default_rng(5)


def alloc(w, h):
    if cur[0] + w > TW: cur[0] = 0; cur[1] += cur[2]; cur[2] = 0
    x, y = cur[0], cur[1]
    cur[0] += w; cur[2] = max(cur[2], h)
    assert y + h <= TH, "atlas full"
    return x, y


def texel(col, kind, i, j, seed):
    n = M.hsh(np.float64(i + seed * 3), np.float64(j + seed * 5), np.float64(seed * 1.7))
    c = np.array(col, float)
    if kind == "cloth": c = c * (0.86 + 0.24 * n)
    elif kind == "metal": c = c * (0.8 + 0.4 * (n > 0.5) * n + 0.15 * ((i + j) % 3 == 0))
    elif kind == "wood": c = c * (0.8 + 0.25 * ((j + (n > 0.7)) % 2) + 0.1 * n)
    elif kind == "void": c = np.array((60, 30, 110.0)) if n > 0.95 else c
    elif kind == "sigil": c = c * (0.75 + 0.35 * n)
    elif kind == "core": c = c * 0.3
    return tuple(int(max(0, min(255, v))) for v in c)


NAMES = {(-1, 0, 0): "west", (1, 0, 0): "east", (0, -1, 0): "down", (0, 1, 0): "up", (0, 0, -1): "north", (0, 0, 1): "south"}
seed = [0]


def cube(frm, to, col, glow_on, kind, alpha, origin):
    d = to - frm
    faces = {}
    for n, name in NAMES.items():
        axes = [i for i in range(3) if n[i] == 0]
        fw, fh = d[axes[0]], d[axes[1]]
        if name in ("up", "down"): fw, fh = d[0], d[2]
        elif name in ("north", "south"): fw, fh = d[0], d[1]
        else: fw, fh = d[2], d[1]
        aw, ah = max(1, math.ceil(fw - 1e-6)), max(1, math.ceil(fh - 1e-6))
        x, y = alloc(aw, ah)
        seed[0] += 1
        for i in range(aw):
            for j in range(ah):
                c = texel(col, kind, i, j, seed[0])
                a = int(255 * alpha)
                tp[x + i, y + j] = c + (a,)
                if glow_on: gp[x + i, y + j] = c + (a,)
        faces[name] = {"uv": [x, y], "uv_size": [r4(max(fw, 0.01)), r4(max(fh, 0.01))]}
    return {"origin": [r4(v) for v in frm + origin], "size": [r4(v) for v in d], "uv": faces}


# ---------------- bones ----------------
bones = []


def walk(b, parent, abs_pivot):
    piv = abs_pivot + b.pivot
    e = {"name": b.name, "pivot": [r4(v) for v in piv]}
    if parent: e["parent"] = parent
    if any(b.rest): e["rotation"] = brot(b.rest)
    cubes = [cube(frm, to, col, gl, kind, al, piv) for frm, to, col, gl, kind, al in b.boxes]
    if cubes: e["cubes"] = cubes
    bones.append(e)
    for k in b.kids: walk(k, b.name, piv)


walk(M.ROOT, None, np.zeros(3))
os.makedirs(os.path.join(RES, "geo", "entity"), exist_ok=True)
os.makedirs(os.path.join(RES, "textures", "entity"), exist_ok=True)
os.makedirs(os.path.join(RES, "animations", "entity"), exist_ok=True)
geo = {"format_version": "1.12.0", "minecraft:geometry": [{
    "description": {"identifier": "geometry.hollow_merchant", "texture_width": TW, "texture_height": TH,
                    "visible_bounds_width": 3, "visible_bounds_height": 4, "visible_bounds_offset": [0, 1.5, 0]},
    "bones": bones}]}
json.dump(geo, open(os.path.join(RES, "geo", "entity", "hollow_merchant.geo.json"), "w"), separators=(",", ":"))
tex.save(os.path.join(RES, "textures", "entity", "hollow_merchant.png"))
glow.save(os.path.join(RES, "textures", "entity", "hollow_merchant_glowmask.png"))
print("atlas used up to y =", cur[1] + cur[2], "of", TH, "|", len(bones), "bones,", sum(len(b.get("cubes", [])) for b in bones), "cubes")

# ---------------- animations ----------------
def names(root):
    out = []
    def w(b): out.append(b.name); [w(k) for k in b.kids]
    w(root); return out


IDLE_LEN, N = 6.0, 32
idle = {}
for name in names(M.ROOT):
    if name in ("eye_r", "eye_wink", "root"): continue
    rots, poss = {}, {}
    for k in range(N + 1):
        t = k / N
        r, off = M.anim(name, t % 1.0, False)
        key = "%.4f" % (t * IDLE_LEN)
        rots[key] = brot(r); poss[key] = [r4(v) for v in off]
    ch = {}
    if any(any(abs(v) > 1e-4 for v in r) for r in rots.values()): ch["rotation"] = rots
    if any(any(abs(v) > 1e-4 for v in p) for p in poss.values()): ch["position"] = poss
    if ch: idle[name] = ch

# the head's idle sway is gentle: it also turns to look at players (done in code)
for key, v in idle["head"]["rotation"].items(): idle["head"]["rotation"][key] = [r4(x * 0.5) for x in v]

face = {"eye_r": {"scale": {"0.0": [1, 1, 1], "5.0": [1, 1, 1], "5.05": [0, 0, 0], "5.75": [0, 0, 0], "5.8": [1, 1, 1]}},
        "eye_wink": {"scale": {"0.0": [0, 0, 0], "5.0": [0, 0, 0], "5.05": [1, 1, 1], "5.75": [1, 1, 1], "5.8": [0, 0, 0]}},
        "eyes": {"scale": {"0.0": [1, 1, 1], "2.4": [1, 1, 1], "2.45": [1, 0.1, 1], "2.55": [1, 0.1, 1], "2.6": [1, 1, 1]}}}   # a blink

def ease(keys):  # smooth keyframes
    return {k: {"post": v, "lerp_mode": "catmullrom"} for k, v in keys.items()}

bow = {
    "body": {"rotation": ease({"0.0": [0, 0, 0], "0.35": brot((-20, 0, 0)), "1.05": brot((-20, 0, 0)), "1.6": [0, 0, 0]})},
    "head": {"rotation": ease({"0.0": [0, 0, 0], "0.35": brot((-14, 0, 0)), "1.05": brot((-14, 0, 0)), "1.6": [0, 0, 0]})},
    "arm_l": {"rotation": ease({"0.0": [0, 0, 0], "0.3": brot((40, 0, 22)), "1.05": brot((40, 0, 22)), "1.6": [0, 0, 0]})},
}
arrive = {"root": {
    "scale": ease({"0.0": [0.04, 2.8, 0.04], "0.5": [0.12, 2.0, 0.12], "1.0": [1.18, 0.82, 1.18], "1.3": [0.94, 1.06, 0.94], "1.6": [1, 1, 1], "2.0": [1, 1, 1]}),
    "rotation": ease({"0.0": [0, 720, 0], "0.6": [0, 240, 0], "1.1": [0, 0, 0], "2.0": [0, 0, 0]})}}
depart = {"root": {
    "scale": ease({"0.0": [1, 1, 1], "0.4": [1.16, 0.8, 1.16], "0.9": [0.45, 1.6, 0.45], "1.35": [0.07, 2.6, 0.07], "1.6": [0, 3.2, 0], "2.0": [0, 0, 0]}),
    "rotation": ease({"0.0": [0, 0, 0], "0.5": [0, -60, 0], "1.0": [0, -300, 0], "1.6": [0, -720, 0], "2.0": [0, -720, 0]})}}

anim = {"format_version": "1.8.0", "animations": {
    "idle": {"loop": True, "animation_length": IDLE_LEN, "bones": idle},
    "face": {"loop": True, "animation_length": 8.0, "bones": face},
    "bow": {"animation_length": 1.6, "bones": bow},
    "arrive": {"animation_length": 2.0, "bones": arrive},
    "depart": {"loop": "hold_on_last_frame", "animation_length": 2.0, "bones": depart}}}
json.dump(anim, open(os.path.join(RES, "animations", "entity", "hollow_merchant.animation.json"), "w"), separators=(",", ":"))

# where the caged black hole sits at rest (model texels), for the particles in code
for frm, to, Mx, T, col, gl, kind, al, bn in M.world_boxes(M.ROOT, 0.0, False):
    if kind == "core": print("lantern core at", [r4(v) for v in Mx @ ((frm + to) / 2) + T])
