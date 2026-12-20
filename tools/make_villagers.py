"""Builds the Da World Inc. modded villagers:
  DWVillagers.zip        - server datapack: 3 workshop huts added to all 5 vanilla village types
  DWVillagers_Player.zip - for players: unzip into the ATM10 instance (kubejs/ startup script + outfits)
  previews/*.png         - images of the huts and outfits for review
"""
import sys, os, io, gzip, json, zipfile, random
# Needs: pip install pillow nbtlib
import nbtlib
from nbtlib.tag import Compound, List, Int, String
from PIL import Image, ImageDraw

HERE = os.path.dirname(os.path.abspath(__file__))
VANILLA = os.path.expanduser(r"~/curseforge/minecraft/Install/versions/1.21.1/1.21.1.jar")
NS = "dwquests"
BIOMES = ["plains", "desert", "savanna", "snowy", "taiga"]
JOBS = ["engineer", "network_tech", "technician"]
DATA_VERSION = 3955   # 1.21.1
random.seed(7)

# ============================== structure builder ==============================
class Hut:
    """x = depth (0 is the street side), y = up, z = width. The door faces -x (west) toward the street."""
    def __init__(self, W, H, D):
        self.W, self.H, self.D = W, H, D
        self.b = {}       # (x,y,z) -> (state string, nbt dict or None)
    def set(self, x, y, z, state, nbt=None):
        if 0 <= x < self.W and 0 <= y < self.H and 0 <= z < self.D:
            self.b[(x, y, z)] = (state, nbt)
    def fill(self, x0, y0, z0, x1, y1, z1, state):
        for x in range(x0, x1 + 1):
            for y in range(y0, y1 + 1):
                for z in range(z0, z1 + 1):
                    self.set(x, y, z, state)
    def walls(self, x0, y0, z0, x1, y1, z1, state):
        for x in range(x0, x1 + 1):
            for y in range(y0, y1 + 1):
                for z in range(z0, z1 + 1):
                    if x in (x0, x1) or z in (z0, z1):
                        self.set(x, y, z, state)
    def gable(self, x0, x1, z0, z1, y, stair, slab, ridge_full):
        """Gable roof running along x, sloping toward north (z0) and south (z1)."""
        zl, zr, yy = z0, z1, y
        while zl < zr:
            for x in range(x0, x1 + 1):
                self.set(x, yy, zl, "%s[facing=south,half=bottom,shape=straight,waterlogged=false]" % stair)
                self.set(x, yy, zr, "%s[facing=north,half=bottom,shape=straight,waterlogged=false]" % stair)
            zl += 1; zr -= 1; yy += 1
        if zl == zr:
            for x in range(x0, x1 + 1):
                self.set(x, yy, zl, ridge_full)
        return yy
    def entrance(self, z, street_state, biome):
        """Jigsaw blocks like vanilla houses: one joins the street, one spawns a villager inside."""
        self.set(0, 0, z, "minecraft:jigsaw[orientation=west_up]", {
            "id": "minecraft:jigsaw", "name": "minecraft:building_entrance", "target": "minecraft:building_entrance",
            "pool": "minecraft:empty", "final_state": street_state, "joint": "aligned",
            "selection_priority": 0, "placement_priority": 0})
    def villager_spot(self, x, z, floor_state, biome):
        self.set(x, 0, z, "minecraft:jigsaw[orientation=up_north]", {
            "id": "minecraft:jigsaw", "name": "minecraft:bottom", "target": "minecraft:bottom",
            "pool": "minecraft:village/%s/villagers" % biome, "final_state": floor_state, "joint": "rollable",
            "selection_priority": 0, "placement_priority": 0})
    def door(self, x, z, door):
        self.set(x, 1, z, "%s[facing=east,half=lower,hinge=left,open=false,powered=false]" % door)
        self.set(x, 2, z, "%s[facing=east,half=upper,hinge=left,open=false,powered=false]" % door)

    def to_nbt(self):
        palette, idx, blocks = [], {}, []
        def pid(state):
            if state not in idx:
                name, props = state, {}
                if "[" in state:
                    name, rest = state[:-1].split("[", 1)
                    props = dict(kv.split("=") for kv in rest.split(","))
                c = Compound({"Name": String(name)})
                if props: c["Properties"] = Compound({k: String(v) for k, v in props.items()})
                idx[state] = len(palette); palette.append(c)
            return idx[state]
        for x in range(self.W):
            for y in range(self.H):
                for z in range(self.D):
                    state, nbt = self.b.get((x, y, z), ("minecraft:air", None))
                    if x == 0 and state == "minecraft:air":
                        continue          # leave the street column untouched
                    e = Compound({"pos": List[Int]([Int(x), Int(y), Int(z)]), "state": Int(pid(state))})
                    if nbt:
                        e["nbt"] = Compound({k: (Int(v) if isinstance(v, int) else String(v)) for k, v in nbt.items()})
                    blocks.append(e)
        root = Compound({"DataVersion": Int(DATA_VERSION),
                         "size": List[Int]([Int(self.W), Int(self.H), Int(self.D)]),
                         "palette": List[Compound](palette), "blocks": List[Compound](blocks),
                         "entities": List[Compound]([])})
        buf = io.BytesIO()
        nbtlib.File(root).write(buf)
        return gzip.compress(buf.getvalue())

def lantern(h, x, y, z): h.set(x, y, z, "minecraft:lantern[hanging=true,waterlogged=false]")

# ------------------------------ Engineer (Create) ------------------------------
def engineer(biome):
    W, H, D = 10, 9, 9
    h = Hut(W, H, D)
    floor = "create:polished_cut_andesite"
    h.fill(1, 0, 0, 9, 0, 8, floor)
    h.walls(1, 1, 0, 9, 4, 8, "create:cut_andesite_bricks")
    for x, z in ((1, 0), (1, 8), (9, 0), (9, 8), (5, 0), (5, 8)):
        h.fill(x, 1, z, x, 4, z, "create:andesite_casing")
    h.fill(1, 4, 0, 9, 4, 8, "create:andesite_casing")                       # ring beam
    h.fill(2, 1, 1, 8, 4, 7, "minecraft:air")
    for z in (2, 6):                                                           # windows
        h.fill(1, 2, z, 1, 3, z, "create:framed_glass")
        h.fill(9, 2, z, 9, 3, z, "create:framed_glass")
    for x in (3, 7):
        h.fill(x, 2, 0, x, 3, 0, "create:framed_glass"); h.fill(x, 2, 8, x, 3, 8, "create:framed_glass")
    h.door(1, 4, "create:andesite_door")
    h.set(1, 3, 4, "create:andesite_casing")
    # gable roof of copper shingles, gable ends filled with brass casing
    top = h.gable(0, 10, 0, 8, 5, "create:copper_shingle_stairs", "create:copper_shingle_slab", "create:copper_shingles")
    for y, (zl, zr) in zip(range(5, top), ((1, 7), (2, 6), (3, 5))):
        for x in (1, 9):
            h.fill(x, y, zl, x, y, zr, "create:brass_casing")
    # the big cog on the front gable, Create's calling card
    h.set(1, 6, 4, "create:large_cogwheel[axis=x]")
    h.set(0, 6, 4, "create:shaft[axis=x]")
    # interior: Depot workstation under a Mechanical Press, plus a little workbench line
    h.set(7, 1, 4, "create:depot")
    h.set(7, 3, 4, "create:mechanical_press[facing=north]")
    h.set(7, 4, 4, "create:shaft[axis=z]")
    h.set(8, 3, 4, "create:cogwheel[axis=z]")
    h.set(8, 1, 2, "create:basin"); h.set(8, 1, 6, "minecraft:barrel[facing=up,open=false]")
    h.set(8, 2, 6, "create:brown_toolbox[facing=west,waterlogged=false]")
    h.set(2, 1, 1, "create:fluid_tank"); h.set(2, 2, 1, "create:fluid_tank")
    h.set(2, 1, 7, "minecraft:smithing_table")
    h.fill(3, 1, 7, 5, 1, 7, "create:cut_andesite_brick_slab[type=bottom,waterlogged=false]")
    lantern(h, 4, 3, 2); lantern(h, 4, 3, 6)
    h.entrance(4, "create:cut_andesite_brick_slab[type=bottom,waterlogged=false]", biome)
    h.villager_spot(4, 4, floor, biome)
    return h

# ---------------------------- Network Tech (AE2) ----------------------------
def network_tech(biome):
    W, H, D = 9, 8, 9
    h = Hut(W, H, D)
    floor = "ae2:smooth_sky_stone_block"
    h.fill(1, 0, 0, 8, 0, 8, floor)
    h.fill(2, 0, 2, 7, 0, 6, "ae2:sky_stone_small_brick")
    h.walls(1, 1, 0, 8, 4, 8, "ae2:sky_stone_brick")
    for x, z in ((1, 0), (1, 8), (8, 0), (8, 8)):
        h.fill(x, 1, z, x, 5, z, "ae2:quartz_pillar[axis=y]")
    h.fill(2, 1, 1, 7, 4, 7, "minecraft:air")
    h.walls(1, 3, 0, 8, 3, 8, "ae2:fluix_block")                                # glowing fluix band
    for z in (2, 3, 5, 6):
        h.set(8, 2, z, "ae2:quartz_glass")
    for x in (3, 4, 5, 6):
        h.set(x, 2, 0, "ae2:quartz_glass"); h.set(x, 2, 8, "ae2:quartz_glass")
    h.set(1, 2, 2, "ae2:quartz_glass"); h.set(1, 2, 6, "ae2:quartz_glass")
    h.door(1, 4, "minecraft:iron_door")
    h.set(1, 3, 4, "ae2:sky_stone_brick")
    h.set(2, 1, 3, "minecraft:stone_button[face=wall,facing=east,powered=false]")
    # stepped sky-stone roof with a vibrant quartz skylight
    h.fill(1, 5, 0, 8, 5, 8, "ae2:sky_stone_brick_slab[type=bottom,waterlogged=false]")
    h.walls(1, 5, 0, 8, 5, 8, "ae2:sky_stone_brick")
    h.fill(3, 5, 3, 6, 5, 5, "ae2:quartz_vibrant_glass")
    h.walls(2, 6, 2, 7, 6, 6, "ae2:smooth_sky_stone_slab[type=bottom,waterlogged=false]")
    h.fill(1, 4, 0, 8, 4, 0, "ae2:cut_quartz_block"); h.fill(1, 4, 8, 8, 4, 8, "ae2:cut_quartz_block")
    # interior: Inscriber workstation, a drive rack and crafting units humming at the back
    h.set(6, 1, 4, "ae2:inscriber")
    h.fill(7, 1, 1, 7, 2, 1, "ae2:drive"); h.fill(7, 1, 7, 7, 2, 7, "ae2:drive")
    h.set(7, 1, 2, "ae2:crafting_unit"); h.set(7, 1, 6, "ae2:crafting_unit")
    h.set(7, 2, 4, "ae2:chiseled_quartz_block")
    h.set(2, 1, 7, "ae2:sky_stone_chest[facing=east]")
    h.set(2, 1, 1, "minecraft:lectern[facing=east,has_book=false,powered=false]")
    h.entrance(4, "ae2:smooth_sky_stone_slab[type=bottom,waterlogged=false]", biome)
    h.villager_spot(4, 4, floor, biome)
    return h

# ---------------------------- Technician (Mekanism) ----------------------------
def technician(biome):
    W, H, D = 10, 8, 9
    h = Hut(W, H, D)
    floor = "minecraft:smooth_stone"
    h.fill(1, 0, 0, 9, 0, 8, floor)
    for z in range(0, 9):                                                       # hazard stripe at the door
        h.set(2, 0, z, "minecraft:yellow_concrete" if z % 2 == 0 else "minecraft:black_concrete")
    h.walls(1, 1, 0, 9, 4, 8, "minecraft:light_gray_concrete")
    for x, z in ((1, 0), (1, 8), (9, 0), (9, 8), (5, 0), (5, 8)):
        h.fill(x, 1, z, x, 4, z, "mekanism:steel_casing")
    h.walls(1, 1, 0, 9, 1, 8, "minecraft:gray_concrete")                          # dark skirting
    h.fill(2, 1, 1, 8, 4, 7, "minecraft:air")
    for z in (2, 6):
        h.fill(9, 2, z, 9, 3, z, "mekanism:structural_glass")
    for x in (3, 7):
        h.fill(x, 2, 0, x, 3, 0, "mekanism:structural_glass"); h.fill(x, 2, 8, x, 3, 8, "mekanism:structural_glass")
    h.door(1, 4, "minecraft:iron_door")
    h.set(1, 3, 4, "minecraft:light_gray_concrete")
    h.set(2, 1, 3, "minecraft:stone_button[face=wall,facing=east,powered=false]")
    # flat industrial roof with a smokestack
    h.fill(1, 5, 0, 9, 5, 8, "minecraft:smooth_stone_slab[type=bottom,waterlogged=false]")
    h.walls(1, 5, 0, 9, 5, 8, "minecraft:gray_concrete")
    for y in range(5, 8):
        h.set(8, y, 2, "minecraft:polished_deepslate_wall[east=none,north=none,south=none,up=true,waterlogged=false,west=none]")
    h.set(8, 7, 2, "minecraft:campfire[facing=north,lit=true,signal_fire=false,waterlogged=false]")
    h.set(8, 6, 2, "mekanism:steel_casing"); h.set(8, 5, 2, "mekanism:steel_casing")
    h.set(5, 4, 4, "mekanism:block_refined_glowstone")
    # interior: Metallurgic Infuser workstation, tanks, a waste barrel in the corner
    h.set(7, 1, 4, "mekanism:metallurgic_infuser[facing=west]")
    h.set(8, 1, 1, "mekanism:basic_fluid_tank"); h.set(8, 1, 7, "mekanism:basic_energy_cube")
    h.set(8, 1, 3, "mekanism:steel_casing"); h.set(8, 1, 5, "mekanism:steel_casing")
    h.set(8, 2, 4, "mekanism:steel_casing")
    h.set(2, 1, 7, "mekanism:radioactive_waste_barrel")
    h.set(2, 1, 1, "minecraft:blast_furnace[facing=east,lit=false]")
    h.entrance(4, "minecraft:smooth_stone_slab[type=bottom,waterlogged=false]", biome)
    h.villager_spot(4, 4, floor, biome)
    return h

BUILDERS = {"engineer": engineer, "network_tech": network_tech, "technician": technician}
HUT_WEIGHT = 2   # vanilla small houses use weights of 2-5 per pool

# ============================== outfit textures ==============================
def box_faces(u, v, w, h, d):
    return {"top": (u + d, v, w, d), "bottom": (u + d + w, v, w, d), "right": (u, v + d, d, h),
            "front": (u + d, v + d, w, h), "left": (u + d + w, v + d, d, h), "back": (u + d + w + d, v + d, w, h)}

def paint(img, faces, fn):
    px = img.load()
    for name, (x0, y0, w, h) in faces.items():
        for i in range(w):
            for j in range(h):
                c = fn(name, i, j, w, h)
                if c: px[x0 + i, y0 + j] = c

def shade(c, k):
    return tuple(max(0, min(255, int(v * k))) for v in c[:3]) + (255,)

def noise(c, amt=10):
    r = random.randint(-amt, amt)
    return tuple(max(0, min(255, v + r)) for v in c[:3]) + (255,)

HEAD, HAT, BODY, ROBE = (0, 0, 8, 10, 8), (32, 0, 8, 10, 8), (16, 20, 8, 12, 6), (0, 38, 8, 20, 6)
ARM_SIDE, ARM_MID, LEG = (44, 22, 4, 8, 4), (40, 38, 8, 4, 4), (0, 22, 4, 12, 4)

def outfit(job):
    img = Image.new("RGBA", (64, 64), (0, 0, 0, 0))
    if job == "engineer":          # brown leather apron over a brass-trimmed shirt, brass goggles
        shirt, apron, brass, lens = (186, 150, 98), (110, 72, 44), (214, 166, 72), (120, 200, 210)
        def robe(f, i, j, w, h):
            if j < 2: return None
            if f in ("front",) and 1 <= i <= w - 2: return noise(apron, 6) if not (j in (9, 10) and i in (2, 5)) else shade(brass, 1)
            if f == "front": return noise(shade(apron, 0.8), 4)
            if f in ("left", "right") and j < 12: return noise(shirt, 6)
            if f == "back": return noise(apron, 5) if j > 3 else None
            return None
        paint(img, box_faces(*ROBE), robe)
        paint(img, box_faces(*BODY), lambda f, i, j, w, h: (noise(shirt, 6) if j < 7 else None) if f != "bottom" else None)
        for a in (ARM_SIDE, ARM_MID):
            paint(img, box_faces(*a), lambda f, i, j, w, h: shade(brass, 0.9) if j == h - 1 else noise(shirt, 6))
        def goggles(f, i, j, w, h):       # strap around the hat layer at eye height, lenses in front
            if f in ("top", "bottom"): return None
            if j == 3 or j == 4:
                if f == "front" and i in (1, 2, 5, 6): return lens if j == 3 else shade(lens, 0.7)
                return shade(brass, 1 if j == 3 else 0.8)
            return None
        paint(img, box_faces(*HAT), goggles)
    elif job == "network_tech":    # dark sky-stone coat with fluix-purple circuit lines, glowing visor
        coat, fluix, quartz = (44, 40, 56), (150, 90, 210), (220, 230, 245)
        def robe(f, i, j, w, h):
            if f in ("top", "bottom"): return None
            base = noise(coat, 5)
            if f == "front" and i in (3, 4): return quartz if j % 5 == 0 else shade(coat, 1.25)
            if (j + i) % 7 == 0 and f in ("front", "back"): return fluix
            if j == h - 1: return fluix
            return base
        paint(img, box_faces(*ROBE), robe)
        paint(img, box_faces(*BODY), lambda f, i, j, w, h: None if f in ("top", "bottom") else (fluix if j == 0 else noise(coat, 5)))
        for a in (ARM_SIDE, ARM_MID):
            paint(img, box_faces(*a), lambda f, i, j, w, h: fluix if j == h - 2 else noise(coat, 5))
        def visor(f, i, j, w, h):
            if f in ("top", "bottom"): return None
            if j in (3, 4): return (200, 150, 255, 255) if f == "front" else shade(coat, 1.1)
            if j == 0 and f != "front": return shade(coat, 1.1)
            return None
        paint(img, box_faces(*HAT), visor)
    else:                          # steel-grey jumpsuit, orange hazard stripes, hard hat
        suit, steel, orange, black = (120, 126, 134), (168, 174, 180), (232, 128, 32), (30, 30, 30)
        def robe(f, i, j, w, h):
            if f in ("top", "bottom"): return None
            if j in (12, 13): return orange if (i + j) % 2 == 0 else black
            if f == "front" and i in (3, 4) and j < 11: return shade(steel, 1.05)
            return noise(suit, 6)
        paint(img, box_faces(*ROBE), robe)
        paint(img, box_faces(*BODY), lambda f, i, j, w, h: None if f in ("top", "bottom") else noise(suit, 6))
        for a in (ARM_SIDE, ARM_MID):
            paint(img, box_faces(*a), lambda f, i, j, w, h: orange if j == 1 else noise(suit, 6))
        for side in (LEG,):
            paint(img, box_faces(*side), lambda f, i, j, w, h: (noise(black, 4) if j >= h - 3 else None) if f != "top" else None)
        def hardhat(f, i, j, w, h):
            if f == "top": return noise(orange, 6)
            if f == "bottom": return None
            if j == 0: return noise(orange, 6)
            if j == 1: return shade(orange, 0.8)
            return None
        paint(img, box_faces(*HAT), hardhat)
    return img

def zombie(img):
    out = img.copy(); px = out.load()
    for x in range(64):
        for y in range(64):
            r, g, b, a = px[x, y]
            if a:
                px[x, y] = (int(r * 0.75), int(g * 0.85), int(b * 0.7), a)
                if random.random() < 0.08: px[x, y] = (0, 0, 0, 0)       # torn cloth
    return out

# ============================== previews ==============================
COLORS = {}
def color_for(state):
    name = state.split("[")[0]
    table = {"create:polished_cut_andesite": (150, 152, 148), "create:cut_andesite_bricks": (135, 138, 134),
             "create:andesite_casing": (165, 140, 110), "create:brass_casing": (200, 160, 80),
             "create:framed_glass": (190, 220, 230), "create:copper_shingle_stairs": (200, 110, 70),
             "create:copper_shingles": (200, 110, 70), "create:large_cogwheel": (120, 90, 60),
             "create:shaft": (110, 110, 110), "create:andesite_door": (150, 140, 120),
             "ae2:smooth_sky_stone_block": (40, 40, 50), "ae2:sky_stone_small_brick": (50, 48, 60),
             "ae2:sky_stone_brick": (45, 44, 55), "ae2:quartz_pillar": (225, 230, 240), "ae2:fluix_block": (150, 90, 210),
             "ae2:quartz_glass": (200, 215, 240), "ae2:quartz_vibrant_glass": (235, 240, 255),
             "ae2:sky_stone_brick_slab": (45, 44, 55), "ae2:smooth_sky_stone_slab": (40, 40, 50), "ae2:cut_quartz_block": (225, 230, 240),
             "minecraft:smooth_stone": (160, 160, 160), "minecraft:yellow_concrete": (240, 200, 40),
             "minecraft:black_concrete": (20, 20, 25), "minecraft:light_gray_concrete": (190, 190, 185),
             "minecraft:gray_concrete": (95, 98, 102), "mekanism:steel_casing": (130, 135, 145),
             "mekanism:structural_glass": (170, 200, 215), "minecraft:smooth_stone_slab": (160, 160, 160),
             "minecraft:iron_door": (200, 200, 200), "minecraft:polished_deepslate_wall": (70, 70, 75),
             "create:depot": (95, 90, 80), "create:mechanical_press": (175, 150, 115), "create:cogwheel": (120, 90, 60),
             "create:basin": (140, 140, 135), "create:fluid_tank": (190, 160, 110), "ae2:inscriber": (120, 120, 140),
             "ae2:drive": (70, 70, 85), "ae2:crafting_unit": (90, 85, 110), "mekanism:metallurgic_infuser": (110, 120, 135),
             "mekanism:basic_fluid_tank": (150, 160, 175), "mekanism:basic_energy_cube": (90, 200, 90),
             "mekanism:radioactive_waste_barrel": (90, 110, 70), "mekanism:block_refined_glowstone": (250, 220, 120),
             "minecraft:lantern": (240, 190, 90), "minecraft:campfire": (230, 120, 40)}
    if name not in table:
        random.seed(name); table[name] = tuple(random.randint(80, 220) for _ in range(3))
    return table[name]

def render_one(h, scale=14, cut=False):
    """Isometric voxel view from the street side (front = x 0) and the north side."""
    W, H, D = h.W, h.H, h.D
    s = scale
    img = Image.new("RGBA", ((W + D) * s + 40, (W + D) * s // 2 + H * s + 40), (245, 245, 245, 255))
    dr = ImageDraw.Draw(img)
    ox, oy = D * s + 20, H * s + 20
    iso = lambda X, y, Z: (ox + (X - Z) * s, oy + (X + Z) * s // 2 - y * s)
    cells = []
    for (x, y, z), (st, _) in h.b.items():
        if st.startswith(("minecraft:air", "minecraft:jigsaw")): continue
        if cut and (y >= 4 or x <= 1 or z == 0): continue
        cells.append((W - 1 - x, y, D - 1 - z, st))
    for X, y, Z, st in sorted(cells, key=lambda c: (c[0] + c[2], c[1])):
        c = color_for(st)
        top = [iso(X, y + 1, Z), iso(X + 1, y + 1, Z), iso(X + 1, y + 1, Z + 1), iso(X, y + 1, Z + 1)]
        left = [iso(X, y, Z + 1), iso(X + 1, y, Z + 1), iso(X + 1, y + 1, Z + 1), iso(X, y + 1, Z + 1)]
        right = [iso(X + 1, y, Z), iso(X + 1, y, Z + 1), iso(X + 1, y + 1, Z + 1), iso(X + 1, y + 1, Z)]
        dr.polygon(left, fill=shade(c, 0.75), outline=shade(c, 0.55))
        dr.polygon(right, fill=shade(c, 0.92), outline=shade(c, 0.55))
        dr.polygon(top, fill=shade(c, 1.1), outline=shade(c, 0.65))
    return img.crop(img.getbbox())

def render(h, path, title=""):
    a, b = render_one(h), render_one(h, cut=True)
    out = Image.new("RGBA", (a.width + b.width + 60, max(a.height, b.height) + 40), (245, 245, 245, 255))
    out.paste(a, (20, 30)); out.paste(b, (a.width + 40, 30))
    d = ImageDraw.Draw(out)
    d.text((20, 8), title + " - from the street", fill=(30, 30, 30, 255))
    d.text((a.width + 40, 8), "cutaway (roof and front wall removed)", fill=(30, 30, 30, 255))
    out.save(path)

def outfit_preview(textures, path):
    """Flat 'paper doll' of each outfit: hat front, robe front, robe back, scaled up."""
    sc = 10
    out = Image.new("RGBA", (3 * 230, 260), (245, 245, 245, 255))
    dr = ImageDraw.Draw(out)
    for n, (job, tex) in enumerate(textures.items()):
        bx = n * 230 + 15
        base = Image.new("RGBA", (64, 64), (0, 0, 0, 0))
        skin = (189, 139, 114, 255); robe0 = (101, 69, 51, 255)
        bd = ImageDraw.Draw(base)
        bd.rectangle([8, 8, 15, 17], fill=skin); bd.rectangle([6, 44, 13, 63], fill=robe0)
        layered = Image.alpha_composite(base, tex)
        head = layered.crop((8, 8, 16, 18)); hat = tex.crop((40, 8, 48, 18))
        head = Image.alpha_composite(head, hat)
        robe = layered.crop((6, 44, 14, 64)); back = tex.crop((20, 44, 28, 64))
        out.paste(head.resize((8 * sc, 10 * sc), Image.NEAREST), (bx + 60, 10), head.resize((8 * sc, 10 * sc), Image.NEAREST))
        r = robe.resize((8 * sc // 2 * 2, 20 * sc // 2), Image.NEAREST)
        out.paste(r, (bx + 20, 120), r)
        b = back.resize((8 * sc // 2 * 2, 20 * sc // 2), Image.NEAREST)
        out.paste(b, (bx + 110, 120), b)
        dr.text((bx + 20, 112 - 12), job.replace("_", " ").title() + "  (front / back)", fill=(30, 30, 30, 255))
    out.save(path)

# ============================== packaging ==============================
def build():
    os.makedirs(os.path.join(HERE, "previews"), exist_ok=True)
    vz = zipfile.ZipFile(VANILLA)
    dp = {}
    # Unemployed villagers only look for workstations listed in this tag (AE2 adds its own the same way)
    dp["data/minecraft/tags/point_of_interest_type/acquirable_job_site.json"] = json.dumps(
        {"replace": False, "values": ["%s:%s" % (NS, j) for j in JOBS]}, indent=1)
    dp["pack.mcmeta"] = json.dumps({"pack": {"pack_format": 48, "description": "Da World Inc. modded villager workshops"}}, indent=1)
    for biome in BIOMES:
        pool = json.loads(vz.read("data/minecraft/worldgen/template_pool/village/%s/houses.json" % biome))
        for job in JOBS:
            hut = BUILDERS[job](biome)
            loc = "%s:village/%s/%s_workshop" % (NS, biome, job)
            dp["data/%s/structure/village/%s/%s_workshop.nbt" % (NS, biome, job)] = hut.to_nbt()
            pool["elements"].append({"weight": HUT_WEIGHT, "element": {
                "element_type": "minecraft:single_pool_element", "location": loc,
                "processors": "minecraft:empty", "projection": "rigid"}})
            if biome == "plains":
                render(hut, os.path.join(HERE, "previews", "%s_workshop.png" % job), job.replace("_", " ").title() + " workshop")
        dp["data/minecraft/worldgen/template_pool/village/%s/houses.json" % biome] = json.dumps(pool, indent=1)
    with zipfile.ZipFile(os.path.join(HERE, "DWVillagers.zip"), "w", zipfile.ZIP_DEFLATED) as z:
        for k, v in sorted(dp.items()): z.writestr(k, v)

    textures = {job: outfit(job) for job in JOBS}
    outfit_preview(textures, os.path.join(HERE, "previews", "outfits.png"))
    with zipfile.ZipFile(os.path.join(HERE, "DWVillagers_Player.zip"), "w", zipfile.ZIP_DEFLATED) as z:
        z.write(os.path.join(HERE, "dw_villagers.js"), "kubejs/startup_scripts/dw_villagers.js")
        for job, img in textures.items():
            for kind, im in (("villager", img), ("zombie_villager", zombie(img))):
                b = io.BytesIO(); im.save(b, "PNG")
                z.writestr("kubejs/assets/%s/textures/entity/%s/profession/%s.png" % (NS, kind, job), b.getvalue())
        z.writestr("kubejs/assets/%s/lang/en_us.json" % NS, json.dumps({
            "entity.minecraft.villager.dwquests.engineer": "Engineer",
            "entity.minecraft.villager.dwquests.network_tech": "Network Tech",
            "entity.minecraft.villager.dwquests.technician": "Technician"}, indent=1))
        z.writestr("README.txt", "Da World Inc. villagers\n\nUnzip this INTO your ATM10 instance folder (the one that has the mods\n"
                   "and kubejs folders), let it merge the kubejs folder, then restart Minecraft.\n")
    for f in ("DWVillagers.zip", "DWVillagers_Player.zip"):
        print(f, os.path.getsize(os.path.join(HERE, f)), "bytes")

if __name__ == "__main__":
    build()
