"""Exports the Hollow bosses (the models in unmade_mock.py and devourer_echo_mock.py) as GeckoLib files for the mod.

  geo/entity/<name>.geo.json, textures/entity/<name>.png (+ _glowmask.png), animations/entity/<name>.animation.json

  unmade_tentacle  one of the eight edge tentacles (posed in code: bones t_s0..t_s13, t_hook, t_hook2)
  unmade_body      the Unmade: trunk, head, eye, maw, crown and beard (trunk and tentacles posed in code)
  unmade_arm       one of its two arms (posed in code: a_s0..a_s13, a_hook, a_hook2)
  devourer         the wyrm: d_head (with d_jaw, d_maw) and d_seg1..d_seg19, each placed along its path in code
  echo             the reaper-knight, with keyframed animations (idle, walk, step, reap, parry, slash, hurt, death)

Same conventions as make_merchant_geo.py: bedrock coordinates are the mock's own; a mock rotation (rx, ry, rz)
is written (-rx, ry, -rz); pivots and cube origins are absolute.
"""
import json, math, os, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import numpy as np
from PIL import Image
import merchant_mod_mock as M
import unmade_mock as um
import devourer_echo_mock as de
import round_parts as rp
um.ROUND = True       # the detail pass: rounder, tapered, more detailed parts
from merchant_mod_mock import Bone

HERE = os.path.dirname(os.path.abspath(__file__))
RES = os.path.join(HERE, "..", "mod", "src", "main", "resources", "assets", "dwquests")


def r4(v): return round(float(v), 4)
def brot(r): return [r4(-r[0]), r4(r[1]), r4(-r[2])]


NAMES = {(-1, 0, 0): "west", (1, 0, 0): "east", (0, -1, 0): "down", (0, 1, 0): "up", (0, 0, -1): "north", (0, 0, 1): "south"}


def texel(col, kind, i, j, seed):
    n = M.hsh(np.float64(i + seed * 3), np.float64(j + seed * 5), np.float64(seed * 1.7))
    c = np.array(col, float)
    if kind == "cloth": c = c * (0.86 + 0.24 * n)
    elif kind == "metal": c = c * (0.8 + 0.4 * (n > 0.5) * n + 0.15 * ((i + j) % 3 == 0))
    elif kind == "wood": c = c * (0.8 + 0.25 * ((j + (n > 0.7)) % 2) + 0.1 * n)
    elif kind == "void": c = np.array((60, 30, 110.0)) if n > 0.95 else c
    elif kind == "core": c = c * 0.3
    return tuple(int(max(0, min(255, v))) for v in c)


class Atlas:
    def __init__(self, size):
        self.W = self.H = size
        self.tex = Image.new("RGBA", (size, size), (0, 0, 0, 0)); self.glow = Image.new("RGBA", (size, size), (0, 0, 0, 0))
        self.tp, self.gp = self.tex.load(), self.glow.load()
        self.cur = [0, 0, 0]; self.seed = 0

    def alloc(self, w, h):
        c = self.cur
        if c[0] + w > self.W: c[0] = 0; c[1] += c[2]; c[2] = 0
        x, y = c[0], c[1]
        c[0] += w; c[2] = max(c[2], h)
        if y + h > self.H: raise OverflowError
        return x, y

    def cube(self, frm, to, col, glow_on, kind, alpha, origin):
        d = to - frm
        faces = {}
        for n, name in NAMES.items():
            if name in ("up", "down"): fw, fh = d[0], d[2]
            elif name in ("north", "south"): fw, fh = d[0], d[1]
            else: fw, fh = d[2], d[1]
            # big faces share a small patch of texels, stretched (keeps the atlas small; the noise stays fine)
            aw, ah = max(1, min(16, math.ceil(fw - 1e-6))), max(1, min(16, math.ceil(fh - 1e-6)))
            x, y = self.alloc(aw, ah)
            self.seed += 1
            for i in range(aw):
                for j in range(ah):
                    c = texel(col, kind, i, j, self.seed)
                    a = int(255 * alpha)
                    self.tp[x + i, y + j] = c + (a,)
                    if glow_on: self.gp[x + i, y + j] = c + (a,)
            faces[name] = {"uv": [x, y], "uv_size": [aw, ah]}
        return {"origin": [r4(v) for v in frm + origin], "size": [r4(v) for v in d], "uv": faces}


def export(name, root, bounds=(4, 6), offset=(0, 2, 0), animations=None):
    for size in (256, 512, 1024, 2048):
        try:
            at = Atlas(size); bones = []

            def walk(b, parent, abs_pivot):
                piv = abs_pivot + b.pivot
                e = {"name": b.name, "pivot": [r4(v) for v in piv]}
                if parent: e["parent"] = parent
                if any(abs(v) > 1e-6 for v in b.rest): e["rotation"] = brot(b.rest)
                cubes = [at.cube(frm, to, col, gl, kind, al, piv) for frm, to, col, gl, kind, al in b.boxes]
                if cubes: e["cubes"] = cubes
                bones.append(e)
                for k in b.kids: walk(k, b.name, piv)

            walk(root, None, np.zeros(3))
            break
        except OverflowError:
            continue
    for d in ("geo/entity", "textures/entity", "animations/entity"): os.makedirs(os.path.join(RES, d), exist_ok=True)
    geo = {"format_version": "1.12.0", "minecraft:geometry": [{
        "description": {"identifier": "geometry." + name, "texture_width": at.W, "texture_height": at.H,
                        "visible_bounds_width": bounds[0], "visible_bounds_height": bounds[1], "visible_bounds_offset": list(offset)},
        "bones": bones}]}
    json.dump(geo, open(os.path.join(RES, "geo", "entity", name + ".geo.json"), "w"), separators=(",", ":"))
    at.tex.save(os.path.join(RES, "textures", "entity", name + ".png"))
    at.glow.save(os.path.join(RES, "textures", "entity", name + "_glowmask.png"))
    anim = {"format_version": "1.8.0", "animations": animations or {"idle": {"loop": True, "animation_length": 1.0, "bones": {}}}}
    json.dump(anim, open(os.path.join(RES, "animations", "entity", name + ".animation.json"), "w"), separators=(",", ":"))
    print(f"{name}: {len(bones)} bones, {sum(len(b.get('cubes', [])) for b in bones)} cubes, atlas {at.W}")


def ease(keys): return {k: {"post": v, "lerp_mode": "catmullrom"} for k, v in keys.items()}


# ---------------- the Unmade ----------------
um.SB.k = 1.0
um.CFG.clear()
r = Bone("root", (0, 0, 0)); um.tentacle(r, "t", (0, 0, 0), (0, 0, 0), 14, 15, 2.6, 13, eye_at=10)
rp.taper(r.kids[0], (0, -96, 0), 17, 15, 96, um.SKIN2, steps=3, tex="cloth")            # the stalk down into the void
for y in (-20, -44, -70): rp.octo(r.kids[0], (-16.6, y, -16.6), (16.6, y + 3, 16.6), um.RIDGE, tex="metal")
export("unmade_tentacle", r, bounds=(10, 14), offset=(0, 6, 0))

r = Bone("root", (0, 0, 0)); um.tentacle(r, "a", (0, 0, 0), (0, 0, 0), 14, 9, 2, 11.5, eye_at=11, eye_size=1.3)
rp.taper(r.kids[0], (0, -60, 0), 10, 9, 60, um.SKIN2, steps=2, tex="cloth")             # the stalk down through the floor
export("unmade_arm", r, bounds=(12, 14), offset=(0, 6, 0))

r = Bone("root", (0, 0, 0)); um.unmade_body(r)
r.kids = [k for k in r.kids if not (k.name.startswith("al_") or k.name.startswith("ar_"))]   # the arms are their own entities
export("unmade_body", r, bounds=(14, 26), offset=(0, 10, 0))

# ---------------- the Devourer ----------------
de.SCENE["name"] = "head"
de.use_sleek(True)                 # the redesign: a sleek eel that is all mouth
r = Bone("root", (0, 0, 0)); de.devourer(r)
export("devourer", r, bounds=(60, 60), offset=(0, 0, 0))

# ---------------- the Echo ----------------
r = Bone("root", (0, 0, 0)); de.knight(r, "k")
Z = [0, 0, 0]
# the Echo's keyframes were written as if it faced +z; it faces -z (its visor), so x and z turn the other way
def rot(x=0, y=0, z=0): return brot((-x, y, -z))
echo_anims = {
    "idle": {"loop": True, "animation_length": 3.0, "bones": {
        "k_body": {"position": ease({"0.0": [0, 0, 0], "1.5": [0, 0.8, 0], "3.0": [0, 0, 0]})},
        "k_head": {"rotation": ease({"0.0": rot(3, -8), "1.5": rot(-2, 8), "3.0": rot(3, -8)})},
        "k_arm_r": {"rotation": ease({"0.0": rot(-35, 0, -10), "1.5": rot(-30, 0, -12), "3.0": rot(-35, 0, -10)})},
        "k_arm_l": {"rotation": ease({"0.0": rot(-30, 0, 25), "1.5": rot(-26, 0, 22), "3.0": rot(-30, 0, 25)})},
        "k_scythe": {"rotation": ease({"0.0": rot(90, 0, -6), "3.0": rot(90, 0, -6)})}}},
    "walk": {"loop": True, "animation_length": 1.0, "bones": {
        "k_leg_l": {"rotation": ease({"0.0": rot(30), "0.5": rot(-30), "1.0": rot(30)})},
        "k_leg_r": {"rotation": ease({"0.0": rot(-30), "0.5": rot(30), "1.0": rot(-30)})},
        "k_arm_r": {"rotation": ease({"0.0": rot(-40, 0, -10), "0.5": rot(-30, 0, -10), "1.0": rot(-40, 0, -10)})},
        "k_arm_l": {"rotation": ease({"0.0": rot(-20, 0, 15), "0.5": rot(-35, 0, 15), "1.0": rot(-20, 0, 15)})},
        "k_scythe": {"rotation": ease({"0.0": rot(90, 0, -6), "1.0": rot(90, 0, -6)})},
        "k_body": {"position": ease({"0.0": [0, 0, 0], "0.25": [0, 1, 0], "0.5": [0, 0, 0], "0.75": [0, 1, 0], "1.0": [0, 0, 0]})}}},
    # Rift Step: a low lunge, scythe swept back (the dash itself is the entity moving)
    "step": {"loop": "hold_on_last_frame", "animation_length": 0.5, "bones": {
        "k_body": {"position": ease({"0.0": [0, 0, 0], "0.15": [0, -2, 0], "0.5": [0, -2, 0]})},
        "k_leg_l": {"rotation": ease({"0.0": rot(0), "0.15": rot(-40), "0.5": rot(-40)})},
        "k_leg_r": {"rotation": ease({"0.0": rot(0), "0.15": rot(30), "0.5": rot(30)})},
        "k_arm_r": {"rotation": ease({"0.0": rot(-35, 0, -10), "0.15": rot(-100, 0, -30), "0.5": rot(-100, 0, -30)})},
        "k_scythe": {"rotation": ease({"0.0": rot(90, 0, -6), "0.15": rot(110), "0.5": rot(110)})}}},
    # Reap: wind up 1.2 s, then two full spins with the scythe held out flat
    "reap": {"animation_length": 2.6, "bones": {
        "k_body": {"rotation": ease({"0.0": rot(0, 0), "1.0": rot(0, 50), "1.2": rot(0, 60), "1.7": rot(0, -300), "2.2": rot(0, -660), "2.6": rot(0, -720)}),
                   "position": ease({"0.0": [0, 0, 0], "1.2": [0, -1.5, 0], "1.5": [0, 5, 0], "2.2": [0, 4, 0], "2.6": [0, 0, 0]})},
        "k_arm_r": {"rotation": ease({"0.0": rot(-35, 0, -10), "1.2": rot(-80, 0, -60), "1.4": rot(-90, 0, -90), "2.3": rot(-90, 0, -90), "2.6": rot(-35, 0, -10)})},
        "k_arm_l": {"rotation": ease({"0.0": rot(-30, 0, 25), "1.2": rot(-50, 0, 40), "2.6": rot(-30, 0, 25)})},
        "k_scythe": {"rotation": ease({"0.0": rot(90, 0, -6), "1.4": rot(175), "2.3": rot(175), "2.6": rot(90, 0, -6)})}}},
    # Parry: blade lowered across the body, visor flares (the flare is particles in code)
    "parry": {"loop": True, "animation_length": 1.0, "bones": {
        "k_arm_r": {"rotation": ease({"0.0": rot(-70, 30, -20), "1.0": rot(-70, 30, -20)})},
        "k_arm_l": {"rotation": ease({"0.0": rot(-70, -30, 20), "1.0": rot(-70, -30, 20)})},
        "k_scythe": {"rotation": ease({"0.0": rot(160, 90, 0), "1.0": rot(160, 90, 0)})},
        "k_leg_l": {"rotation": ease({"0.0": rot(-15), "1.0": rot(-15)})}, "k_leg_r": {"rotation": ease({"0.0": rot(15), "1.0": rot(15)})}}},
    # a plain overhead slash (also what the mirror clones replay)
    "slash": {"animation_length": 0.9, "bones": {
        # a big diagonal reap: raised high over its right shoulder, the body wound back, then torn down across to its left
        "k_body": {"rotation": ease({"0.0": rot(0), "0.3": rot(0, -35), "0.45": rot(0, 40), "0.6": rot(0, 45), "0.9": rot(0)}),
                   "position": ease({"0.0": [0, 0, 0], "0.3": [0, 0.6, 0], "0.45": [0, -1.5, 0], "0.6": [0, -1.5, 0], "0.9": [0, 0, 0]})},
        "k_arm_r": {"rotation": ease({"0.0": rot(-35, 0, -10), "0.3": rot(-160, 0, -35), "0.45": rot(-40, 0, 30), "0.6": rot(-20, 0, 40), "0.9": rot(-35, 0, -10)})},
        "k_arm_l": {"rotation": ease({"0.0": rot(-30, 0, 25), "0.3": rot(-140, 0, -10), "0.45": rot(-50, 0, 35), "0.6": rot(-35, 0, 40), "0.9": rot(-30, 0, 25)})},
        "k_head": {"rotation": ease({"0.0": rot(0), "0.3": rot(-8, -15), "0.45": rot(10, 20), "0.9": rot(0)})},
        "k_scythe": {"rotation": ease({"0.0": rot(90, 0, -6), "0.3": rot(160, 0, 10), "0.45": rot(160, 0, -10), "0.6": rot(150), "0.9": rot(90, 0, -6)})}}},
    "death": {"loop": "hold_on_last_frame", "animation_length": 2.0, "bones": {
        "k_body": {"rotation": ease({"0.0": rot(0), "0.6": rot(20), "1.4": rot(35), "2.0": rot(35)}),
                   "position": ease({"0.0": [0, 0, 0], "0.6": [0, -6, 0], "2.0": [0, -9, 0]})},
        "k_leg_l": {"rotation": ease({"0.0": rot(0), "0.6": rot(80), "2.0": rot(80)})},
        "k_leg_r": {"rotation": ease({"0.0": rot(0), "0.6": rot(80), "2.0": rot(80)})},      # kneeling: legs fold back
        "k_head": {"rotation": ease({"0.0": rot(0), "1.4": rot(40), "2.0": rot(40)})},
        "k_arm_r": {"rotation": ease({"0.0": rot(-35, 0, -10), "0.6": rot(-10, 0, 0), "2.0": rot(-5, 0, 0)})}}},
}
# the cape: it sways at rest, streams back when he moves, and whips round in the spin
CAPE = {
    "idle":  {"0.0": rot(6, 0, -2), "1.5": rot(10, 0, 2), "3.0": rot(6, 0, -2)},
    "walk":  {"0.0": rot(22, 0, -4), "0.25": rot(30, 0, 0), "0.5": rot(22, 0, 4), "0.75": rot(30, 0, 0), "1.0": rot(22, 0, -4)},
    "step":  {"0.0": rot(8), "0.15": rot(55, 0, 6), "0.5": rot(40, 0, -4)},
    "reap":  {"0.0": rot(8), "1.2": rot(25, 0, 10), "1.4": rot(60, 0, 25), "1.85": rot(65, 0, -25), "2.3": rot(55, 0, 20), "2.6": rot(10)},
    "parry": {"0.0": rot(12, 0, -3), "0.5": rot(16, 0, 3), "1.0": rot(12, 0, -3)},
    "slash": {"0.0": rot(8), "0.3": rot(4, 0, 10), "0.45": rot(40, 0, -20), "0.6": rot(35, 0, -15), "0.9": rot(8)},
    "death": {"0.0": rot(8), "0.6": rot(-10), "2.0": rot(-25)},
}
for k, v in CAPE.items(): echo_anims[k]["bones"]["k_cape"] = {"rotation": ease(v)}
export("echo", r, bounds=(4, 5), offset=(0, 1.5, 0), animations=echo_anims)
