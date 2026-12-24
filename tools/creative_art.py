"""The moving pictures of the creative items, the Star of the Sereth and the boss Calls: 64 by 64, 24 frames, from the still drawings in creative_icons.
machines_art.py, startouched-mod/gen.py and make_calls() below write them into the mods."""
import math, os, json, sys
import numpy as np
from PIL import Image
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import singularities as sg
HERE = os.path.dirname(os.path.abspath(__file__)); N, F, T = sg.N, sg.F, math.tau
KC = [(232, 168, 120), (72, 192, 255), (255, 224, 112), (112, 232, 96), (255, 90, 104)]
def pale(c, k): return tuple(int(v + (255 - v) * k) for v in c)
def hue(t): t = t % 1 * 5; k = int(t); return tuple(int(a + (b - a) * (t - k)) for a, b in zip(KC[k % 5], KC[(k + 1) % 5]))
def still(n): return np.asarray(Image.open(f'{HERE}/creative_icons/{n}.png').convert('RGBA').resize((N, N), Image.NEAREST)).astype(float).copy()
def over(im, a, cx, cy, s):
    s = int(s); q = np.asarray(Image.fromarray(np.clip(a, 0, 255).astype('uint8')).resize((s, s), Image.BOX if s < N else Image.NEAREST)); x, y = int(cx - s / 2), int(cy - s / 2)
    for j in range(s):
        for i in range(s):
            if q[j, i, 3] > 110 and 0 <= x + i < N and 0 <= y + j < N: im[y + j, x + i] = (*q[j, i, :3], 255)
def sweep(im, t, k=.5):
    """a band of light running over what is bright already"""
    d = ((sg.X + sg.Y) / 2 + 1) / 2; b = np.exp(-(((d - t * 1.6 + .3)) / .09) ** 2) * k; m = im[..., 3] > 0; g = im[..., :3].mean(-1) > 60
    im[..., :3] = np.where((m & g)[..., None], im[..., :3] + (255 - im[..., :3]) * b[..., None], im[..., :3])
def sparks(im, t, n, r, cx=32, cy=32, flat=1., col=None, size=3):
    for k in range(n):
        a = (k + t) / n * T
        for q in range(6): c = col or hue(k / n + t); x, y = cx + math.cos(a - q * .1) * r, cy + math.sin(a - q * .1) * r * flat; sg.dot(im, x / N * 2 - 1, y / N * 2 - 1, tuple(int(v * (1 - q * .13)) for v in (pale(c, .5) if q == 0 else c)), size if q < 2 else 2)
def motes(im, t, col, box, n=6, up=True):
    x0, y0, x1, y1 = box
    for k in range(n): u = (t + k / n) % 1; x = x0 + (k * 37 % 100) / 100 * (x1 - x0); y = y1 - u * (y1 - y0) if up else y0 + u * (y1 - y0); sg.dot(im, x / N * 2 - 1, y / N * 2 - 1, pale(col, .6 * (1 - u)), 3 if u < .5 else 2)
def framed(n):
    base = still(n)
    def draw(f):
        t = f / F; im = base.copy(); sweep(im, t); beat = 1.5 * math.sin(t * T)
        if n == 'cell':
            over(im, sg.cosmic(f), 32, 32, 26 + beat); motes(im, t, KC[2], (24, 18, 42, 46), 5)
            for s in (-1, 1): sg.dot(im, s * .72, math.sin(t * T + s) * .6, pale(KC[2], .4), 4)
        elif n == 'drum': over(im, sg.cosmic(f), 32, 36, 26 + beat); motes(im, t, KC[1], (18, 0, 44, 14), 5)
        elif n == 'crate': over(im, sg.cosmic(f), 32, 19, 26 + beat); motes(im, t, KC[0], (20, 0, 44, 20), 6)
        elif n == 'perfect': over(im, sg.cosmic(f), 32, 32, 34 + beat); sparks(im, t, 5, 26)
        elif n == 'rune': over(im, sg.cosmic(f), 32, 32, 18 + beat); motes(im, t, (240, 200, 110), (28, 20, 36, 46), 4, False); sparks(im, t, 2, 29, col=(255, 236, 160))
        elif n == 'crown': over(im, sg.cosmic(f), 32, 40, 24 + beat); sparks(im, t, 3, 26, 32, 14, .28, (186, 104, 255))
        elif n == 'unmaker': over(im, sg.cosmic(f), 44, 18, 26 + beat); sparks(im, t, 2, 17, 44, 18, col=KC[4])
        elif n == 'key': over(im, sg.cosmic(f), 20, 20, 24 + beat); sparks(im, t, 3, 17, 20, 20, col=KC[1])
        elif n == 'sereth': k = .5 + .5 * math.sin(t * T); m = (im[..., 3] > 0) & (sg.R > .28); im[m, :3] += (255 - im[m, :3]) * .35 * k; over(im, sg.cosmic(f), 32, 32, 22 + beat); sparks(im, t, 4, 29, col=(60, 255, 214))
        return im
    return draw
def strip(n): return sg.strip(framed(n))
def call(boss, f):
    """a stone of the Hollow with the boss's singularity caught in it"""
    t = f / F; im = sg.new(); X, Y, R, A = sg.X, sg.Y, sg.R, sg.A; k, col = {'unmade': ('matter', (190, 90, 255)), 'devourer': ('tidal', (72, 150, 255)), 'echo': ('soul', (255, 84, 110))}[boss]
    d = np.maximum(abs(X) * .95, abs(X) * .5 + abs(Y) * .86) if boss == 'unmade' else abs(X) * .8 + abs(Y) * .62 if boss == 'echo' else np.hypot(X, Y * .95) + .05 * np.sin(A * 6)
    m = d < .93; sg.put(im, m, (18, 8, 34)); sg.put(im, d < .88, (52, 26, 88), .75 + .35 * (-X - Y) / 2 + .1 * np.sin(X * 23 + Y * 17)); vein = (d < .86) & (abs(np.sin(A * 3 + R * 7 + (0 if boss == 'echo' else 1))) < .13) & (R > .5)
    sg.put(im, vein, col, .75 + .4 * np.sin(R * 9 - t * T * 2)); sg.put(im, (d < .93) & (d > .86), col, .45 + .4 * np.sin(A * 2 - t * T)); over(im, sg.frame(k, 1, f), 32, 32, 38 + 1.5 * math.sin(t * T)); sparks(im, t, 3, 29, col=col); return im
def make_calls():
    P = os.path.join(HERE, '../mod/src/main/resources/assets/dwquests/textures/item/')
    for b in ('unmade', 'devourer', 'echo'):
        Image.fromarray(np.clip(sg.strip(lambda f: call(b, f)), 0, 255).astype('uint8'), 'RGBA').save(P + f'call_{b}.png', optimize=True); open(P + f'call_{b}.png.mcmeta', 'w', newline='\n').write(json.dumps({'animation': {'frametime': 3}}, indent=2) + '\n')
if __name__ == '__main__': make_calls()
