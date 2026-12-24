"""The little pictures of our own mods in the README. Run from the repository's root; needs Pillow.
Cards come from pictures that are in the repository. The three collages are only made again when the screenshots they come from are there (starhold-mod/guide_src, ironstar-mod/run/screenshots)."""
import os
from PIL import Image, ImageDraw, ImageFont
W, PIC, BAR = 640, 262, 64; BACK, EDGE, TEXT, DIM = (22, 27, 34), (62, 74, 84), (240, 240, 240), (150, 162, 172)
def font(n, bold=True):
    for f in ('segoeuib.ttf' if bold else 'segoeui.ttf', 'DejaVuSans-Bold.ttf' if bold else 'DejaVuSans.ttf'):
        try: return ImageFont.truetype(f, n)
        except OSError: pass
    return ImageFont.load_default()
def cut(path, w, h, box=None):
    a = Image.open(path).convert('RGB')
    if box: a = a.crop(tuple(int(v * s) for v, s in zip(box, a.size * 2)))
    r = max(w / a.width, h / a.height); a = a.resize((round(a.width * r), round(a.height * r)), Image.LANCZOS); x, y = (a.width - w) // 2, (a.height - h) // 2; return a.crop((x, y, x + w, y + h))
def save(im, name): im.save(f'images/{name}.png', optimize=True); print(name, im.size, os.path.getsize(f'images/{name}.png') // 1024, 'KB')
def card(name, title, say, colour, pic, items=()):
    im = Image.new('RGB', (W, PIC + BAR), BACK); im.paste(pic, (0, 0)); d = ImageDraw.Draw(im); d.rectangle((0, PIC, W, PIC + 3), fill=colour); d.text((14, PIC + 7), title, TEXT, font(23)); d.text((14, PIC + 36), say, DIM, font(15, False))
    for k, (mod, i) in enumerate(items):
        s = Image.open(f'{mod[0]}/src/main/resources/assets/{mod[1]}/textures/item/{i}.png').convert('RGBA'); s = s.crop((0, 0, s.width, s.width)).resize((32, 32), Image.NEAREST); im.paste(s, (W - 14 - 38 * (len(items) - k) + 6, PIC + 18), s)
    d.rectangle((0, 0, W - 1, PIC + BAR - 1), outline=EDGE); save(im, 'mods/' + name)
def collage(name, cells, w=620, h=300, cols=2):
    rows = (len(cells) + cols - 1) // cols; im = Image.new('RGB', (cols * (w + 6) - 6, rows * (h + 6) - 6), BACK); d = ImageDraw.Draw(im, 'RGBA'); f = font(18)
    for k, (t, p, *b) in enumerate(cells): x, y = k % cols * (w + 6), k // cols * (h + 6); im.paste(cut(p, w, h, *b), (x, y)); n = d.textlength(t, f); d.rectangle((x, y + h - 32, x + n + 20, y + h), fill=(12, 15, 20, 205)); d.text((x + 10, y + h - 29), t, TEXT, f)
    save(im, name)

I, S, M, H = ('ironstar-mod', 'ironstar'), ('starhold-mod', 'starhold'), ('machines-mod', 'starwrought'), ('mod', 'dwquests'); g = 'ironstar-mod/guide_pics/'
three = Image.new('RGB', (W, PIC)); [three.paste(cut(g + n + '.png', 212, PIC, b), (k * 214, 0)) for k, (n, b) in enumerate((('lev', (.31, 0, .74, 1)), ('eat', (.32, .1, .76, 1)), ('fau', (.34, 0, .72, 1))))]
card('ironstar', 'IronStar Industries', 'Rigs, works, reactors and three giants', (242, 163, 58), three, [(I, i) for i in ('hand_scanner', 'rigsteel_ingot', 'core_processor', 'duskium', 'abyssite', 'coremelt_bucket')])
card('starhold', 'Starhold', 'Silos, drums, shuttles and conveyors', (120, 90, 220), cut('starhold-mod/guide_pics/silos.png', W, PIC), [(S, i) for i in ('line_key', 'filter_card', 'speed_card', 'nightsteel_chip', 'singularity_chip', 'stellar_kit')])
card('starwrought', 'Starwrought', 'Machines that run on Stardust', (214, 126, 64), cut('images/starwrought.png', W, PIC, (0, .02, .498, .33)), [(M, i) for i in ('stardust', 'star_alloy', 'stellar_alloy', 'star_core', 'cosmic_black_hole', 'starfall_blade')])
bosses = Image.new('RGB', (W, PIC), (8, 5, 14)); q = 'images/rift_bosses.png'; bosses.paste(cut(q, 320, 131, (.015, .16, .325, .62)), (0, 0)); bosses.paste(cut(q, 320, 131, (.345, .16, .655, .62)), (320, 0)); bosses.paste(cut(q, 320, 131, (.675, .16, .985, .62)), (0, 131)); bosses.paste(cut('images/hollow_window.png', 320, 131, (.04, .15, .27, .5)), (320, 131))
card('hollow_void', 'Hollow Void', 'The Merchant, three Rift bosses, void gear', (140, 80, 220), bosses, [(H, i) for i in ('hollow_mark', 'hollow_seal', 'void_ingot', 'emptiness')])
T = ('startouched-mod', 'startouched')
card('star_touched', 'Star Touched', 'Alien ships, the Rift Forge and star-touched weapons', (200, 120, 255), cut('images/star_touched.png', W, PIC, (0, .02, .5, .49)))
O = ('stellarores-mod', 'stellarores')
card('stellar_ores', 'Stellar Ores', 'One set of ores and metals, and fallen stars', (120, 200, 255), cut('stellarores-mod/guide_pics/ores.png', W, PIC, (0, 0, 1, 1)), [(O, i) for i in ('star_hammer', 'raw_iridium', 'raw_uranium', 'ruby', 'steel_ingot', 'platinum_gear')])
o = 'stellarores-mod/run/screenshots/so_'
if os.path.exists(o + 'near.png'): collage('stellar_ores', [('Every ore grows its own way', o + 'near.png'), ('In the dark they catch the light', o + 'ores_night.png', (.1, .1, .75, .86)), ('A fallen star', o + 'star_near.png'), ('After dark, its light shows the way', o + 'star_far.png')])
o = 'ironstar-mod/run/screenshots/sb_lost_lost_'
if os.path.exists(o + 'end.png'): collage('lost_islands', [('Lost Meadow', o + 'meadow.png'), ('Lost Depths', o + 'depths.png'), ('Lost Nether', o + 'nether.png'), ('Lost End', o + 'end_ground.png')])
card('the_vault', 'The Vault', 'Personal banks and faction vaults', (230, 190, 70), cut('images/bankers.png', W, PIC, (0, .08, 1, .78)))
fix = Image.new('RGB', (W, PIC), (16, 20, 27)); d = ImageDraw.Draw(fix); y = PIC // 2
d.rounded_rectangle((60, y - 62, 200, y + 62), 8, fill=(150, 58, 46), outline=(255, 130, 110), width=3); d.text((130, y), 'too large', TEXT, font(22), anchor='mm'); d.line((226, y, 296, y), fill=DIM, width=5); d.polygon([(296, y - 13), (322, y), (296, y + 13)], fill=DIM)
for k in range(6): x0, y0 = 350 + k % 3 * 78, y - 66 + k // 3 * 70; d.rounded_rectangle((x0, y0, x0 + 66, y0 + 60), 6, fill=(44, 110, 76), outline=(120, 220, 160), width=3); d.text((x0 + 33, y0 + 30), 'ok', TEXT, font(20), anchor='mm')
card('join_fix', 'Join Fix', 'Server only: splits what is too big to join with', (120, 220, 160), fix)

s = 'starhold-mod/guide_src/sh_'
if os.path.exists(s + 'silos.png'): collage('starhold', [('The four silos', s + 'silos.png', (.02, .2, .98, .82)), ('Shuttles between docks', s + 'line_near.png', (0, 0, 1, .9)), ('Conveyors, with a sorter and a splitter', s + 'box_near.png'), ('Drums, a rack and singularity stands', s + 'drums.png', (.1, .3, 1, .9))])
collage('ironstar', [('First rigs', g + 'rigs.png'), ('Reactors', g + 'reactor.png'), ('The Leviathan', g + 'lev.png'), ('The Worldeater', g + 'eat.png'), ('The Faultbreaker', g + 'fau.png'), ('The Launch Gate', g + 'gate.png')], 448, 184)
r = 'ironstar-mod/run/screenshots/sb_g_'
import glob
def page(n): return sorted(glob.glob(r + '???_' + n + '.png'))[0]
if glob.glob(r + '*starhold_silo_hot_1.png'):
    b = (.125, .08, .835, .92); names = ['ironstar_welcome_1', 'starhold_silo_hot_1', 'starwrought_star_forge_1', 'dwquests_echo_1']; im = Image.new('RGB', (2 * 700 + 6, 2 * 466 + 6), BACK)
    for k, n in enumerate(names): im.paste(cut(page(n), 700, 466, b), (k % 2 * 706, k // 2 * 472))
    save(im, 'guide_book')
