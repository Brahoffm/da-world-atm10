"""images/singularities.png in the README, drawn from the item textures. Run from the repository's root; needs Pillow."""
import json
from PIL import Image, ImageDraw, ImageFont
A = 'machines-mod/src/main/resources/assets/starwrought/'; NAMES = json.load(open(A + 'lang/en_us.json', encoding='utf8'))
BACK, BOX, EDGE, TEXT, DIM = (18, 15, 32), (32, 26, 56), (86, 66, 140), (240, 240, 240), (170, 165, 195)
def font(n, bold=True):
    for f in ('segoeuib.ttf' if bold else 'segoeui.ttf', 'DejaVuSans-Bold.ttf' if bold else 'DejaVuSans.ttf'):
        try: return ImageFont.truetype(f, n)
        except OSError: pass
    return ImageFont.load_default()
def art(i, n): a = Image.open(f'{A}textures/item/{i}.png').convert('RGBA'); a = a.crop((0, 0, a.width, a.width)); return a.resize((n, n), Image.NEAREST)
C = 104; X = 190; im = Image.new('RGB', (1300, 780), BACK); d = ImageDraw.Draw(im)
def box(x, y, i, n=80, w=C - 8): d.rounded_rectangle((x, y, x + w, y + w), 8, fill=BOX, outline=EDGE, width=2); s = art(i, n); im.paste(s, (x + (w - n) // 2, y + (w - n) // 2), s)
KINDS = [('matter', 'blocks and items', (216, 170, 130)), ('tidal', 'liquids', (90, 180, 255)), ('light', 'power, spent fuel', (255, 215, 90)), ('living', 'plants and food', (110, 220, 90)), ('soul', 'mobs', (255, 90, 110))]
for k in range(6): d.text((X + k * C + C // 2 - 4, 30), 'plain' if k == 0 else f'{k}x', DIM, font(19), anchor='mm')
for r, (k, say, c) in enumerate(KINDS):
    y = 50 + r * C; d.text((24, y + 24), k.capitalize(), c, font(26)); d.text((24, y + 56), say, DIM, font(16, False))
    for q in range(6): box(X + q * C, y, f'{k}_singularity' + (f'_{q}' if q else ''))
x = X + 6 * C + 40
for (i, n, say), y in zip((('black_hole_singularity', 'Black Hole', 'all five kinds and three boss relics'), ('black_hole_singularity_1', 'Black Hole 1x', 'five Black Holes'), ('cosmic_black_hole', 'Cosmic Black Hole', 'nine Black Holes 1x and all the relics')), (50, 214, 378)):
    box(x, y, i, 128, 144); d.text((x + 160, y + 40), n, TEXT, font(25)); d.text((x + 160, y + 76), say, DIM, font(15, False))
R = [e['item'].split(':')[1] for e in json.load(open('machines-mod/src/main/resources/data/starwrought/recipe/forging/cosmic_black_hole.json', encoding='utf8'))['key'].values() if 'singularity' not in e['item']]
d.text((24, 600), 'Relics', TEXT, font(26)); d.text((24, 632), 'one kind from each', DIM, font(16, False)); d.text((24, 652), 'big machine', DIM, font(16, False)); w = (1300 - X - 24) // len(R)
for k, i in enumerate(R): cx = X + k * w; box(cx + (w - 96) // 2, 590, i); [d.text((cx + w // 2, 706 + 22 * j), t, TEXT, font(16), anchor='mm') for j, t in enumerate(NAMES[f'item.starwrought.{i}'].split(' ', 1))]
im.save('images/singularities.png', optimize=True)
