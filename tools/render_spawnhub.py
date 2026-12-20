"""Isometric preview of preview_blocks.json -> previews/spawnhub_v2_*.png"""
import json, os, sys
# Needs: pip install pillow
from PIL import Image, ImageDraw

HERE = os.path.dirname(os.path.abspath(__file__))
data = json.load(open(os.path.join(HERE, "preview_blocks.json")))
C = {
 "grass_block": (96, 160, 60), "dirt": (134, 96, 67), "snow_block": (240, 248, 250), "snow": (245, 250, 252), "mycelium": (120, 100, 120),
 "end_stone": (222, 222, 160), "netherrack": (110, 40, 40), "crimson_nylium": (150, 30, 40), "warped_nylium": (40, 120, 110),
 "smooth_stone": (160, 160, 160), "smooth_quartz": (236, 232, 226), "quartz_pillar": (232, 228, 220), "quartz_bricks": (234, 230, 222),
 "polished_blackstone": (48, 44, 54), "polished_blackstone_bricks": (44, 40, 50), "polished_blackstone_wall": (48, 44, 54),
 "glass": (200, 230, 240), "light_blue_stained_glass": (120, 180, 230), "black_stained_glass": (40, 40, 50),
 "stone_bricks": (130, 130, 130), "mossy_stone_bricks": (110, 130, 100), "polished_andesite": (140, 145, 140), "chiseled_stone_bricks": (125, 125, 125),
 "oak_log": (110, 85, 50), "birch_log": (220, 220, 210), "oak_leaves": (60, 130, 40), "birch_leaves": (100, 150, 60),
 "spruce_log": (70, 50, 30), "spruce_leaves": (50, 90, 60), "packed_ice": (150, 190, 240), "ice": (160, 200, 250),
 "red_mushroom_block": (190, 40, 40), "brown_mushroom_block": (150, 110, 80), "mushroom_stem": (220, 215, 200),
 "purpur_pillar": (170, 120, 170), "purpur_block": (170, 120, 170), "end_rod": (250, 245, 230), "chorus_plant": (100, 70, 110), "chorus_flower": (160, 120, 170),
 "obsidian": (25, 20, 40), "crying_obsidian": (60, 20, 100), "crimson_stem": (130, 40, 60), "warped_stem": (50, 100, 100),
 "nether_wart_block": (130, 20, 20), "warped_wart_block": (20, 130, 120), "shroomlight": (240, 150, 70), "basalt": (80, 80, 85),
 "lava": (240, 110, 20), "water": (50, 90, 200), "sand": (220, 210, 160), "farmland": (100, 70, 40), "wheat": (210, 190, 90),
 "lime_concrete": (100, 180, 40), "light_blue_concrete": (60, 160, 210), "red_concrete": (150, 35, 35), "crimson_planks": (110, 50, 75),
 "lantern": (240, 200, 110), "soul_lantern": (110, 220, 230), "iron_bars": (160, 160, 160), "lightning_rod": (200, 120, 80), "blackstone": (40, 36, 44),
}
SKIP = {"light", "short_grass", "poppy", "dandelion", "cornflower", "azure_bluet", "oxeye_daisy", "crimson_roots", "warped_roots", "red_mushroom", "brown_mushroom", "soul_campfire"}

def render(name, rot, cut=False, s=5):
    pts = []
    for x, y, z, b in data["vox"]:
        if b in SKIP: continue
        if cut and b in ("glass", "light_blue_stained_glass") and y > 3: continue
        if cut and b == "polished_blackstone" and y > 4: continue
        for _ in range(rot): x, z = -z, x
        pts.append((x, y, z, b))
    pts.sort(key=lambda p: (p[0] + p[2], p[1]))
    xs = [ (p[0] - p[2]) for p in pts ]; ys = [ (p[0] + p[2]) for p in pts ]
    W = (max(xs) - min(xs) + 4) * s * 2; H = (max(ys) - min(ys) + 4) * s + 40 * s * 2
    img = Image.new("RGB", (W, H), (150, 200, 235)); d = ImageDraw.Draw(img, "RGBA")
    ox, oy = -min(xs) * s * 2 + 2 * s, -min(ys) * s + 34 * s * 2
    for x, y, z, b in pts:
        c = C.get(b, (200, 0, 200)); a = 150 if "glass" in b else 255
        px, py = ox + (x - z) * s * 2, oy + (x + z) * s - y * s * 2
        top = [(px, py - s), (px + 2 * s, py), (px, py + s), (px - 2 * s, py)]
        left = [(px - 2 * s, py), (px, py + s), (px, py + 3 * s), (px - 2 * s, py + 2 * s)]
        right = [(px + 2 * s, py), (px, py + s), (px, py + 3 * s), (px + 2 * s, py + 2 * s)]
        d.polygon(top, fill=c + (a,)); d.polygon(left, fill=tuple(int(v * .75) for v in c) + (a,)); d.polygon(right, fill=tuple(int(v * .6) for v in c) + (a,))
    bb = img.getbbox(); img.save(os.path.join(HERE, "previews", name))
    return img

render("spawnhub_v2.png", 0, s=4)
render("spawnhub_v2_inside.png", 0, cut=True, s=4)
render("spawnhub_v2_back.png", 2, s=4)
print("ok")
