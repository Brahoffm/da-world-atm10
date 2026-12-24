"""The model, texture and movements of Oru, the ship's keeper. Run by gen.py. Measured in blocks as in design/alien.py; the front looks north in the file, as GeckoLib wants it."""
import json, math
import numpy as np
from PIL import Image
C = dict(b1=(30, 24, 58), b2=(50, 38, 92), robe=(74, 40, 112), robed=(44, 24, 74), plate=(96, 78, 150), bone=(206, 198, 226), void=(5, 2, 10), cyan=(60, 255, 214), mag=(255, 80, 214), gold=(255, 226, 170), eye=(120, 255, 236))
GLOW = {'cyan', 'mag', 'gold', 'eye'}; N = 256
class Model:
    def __init__(s): s.bones, s.at, s.cur, s.n = [], {}, [0, 0, 0], 0; s.tex = np.zeros((N, N, 4), np.uint8); s.glow = np.zeros((N, N, 4), np.uint8)
    def bone(s, n, pivot, parent=None): s.at[n] = {'name': n, 'pivot': s.p(pivot), **({'parent': parent} if parent else {}), 'cubes': []}; s.bones.append(s.at[n])
    @staticmethod
    def p(v): return [round(-v[0] * 16, 3), round(v[1] * 16, 3), round(-v[2] * 16, 3)]
    def patch(s, w, h, m):
        w, h = max(1, min(24, math.ceil(w - .01))), max(1, min(24, math.ceil(h - .01))); c = s.cur
        if c[0] + w > N: c[0], c[1], c[2] = 0, c[1] + c[2], 0
        x, y = c[0], c[1]; assert y + h <= N, 'texture full'; c[0] += w; c[2] = max(c[2], h); s.n += 1; r = np.random.RandomState(s.n); a = np.zeros((h, w, 4)); a[..., 3] = 255; k = r.rand(h, w)
        if m in GLOW: a[..., :3] = np.array(C[m]) * (.86 + .16 * k)[..., None] + 12 * k[..., None]
        else:
            v = .84 + .24 * k
            if m in ('robe', 'robed'): v *= 1 - .16 * (np.arange(w) % 3 == 0)[None]; v *= np.linspace(1.12, .82, h)[:, None]
            if m == 'bone': v = .9 + .12 * k; v[-1] *= .86
            if m == 'plate': v[0] *= 1.25; v[:, 0] *= 1.1; v[-1] *= .75
            a[..., :3] = np.array(C[m]) * v[..., None]
        g = np.zeros_like(a)
        if m in GLOW: g[:] = a
        if m in ('b1', 'b2', 'void') and w * h > 12: q = r.rand(h, w) > .965; a[q, :3] = (200, 220, 255); g[q] = (200, 220, 255, 255)          # stars under the skin
        s.tex[y:y + h, x:x + w] = np.clip(a, 0, 255); s.glow[y:y + h, x:x + w] = np.clip(g, 0, 255); return [x, y], [w, h]
    def box(s, b, c, half, m, rot=(0, 0, 0)):
        """middle, half sizes, turned about its middle. Rotations as in the drawing: right-handed degrees, x first"""
        x, y, z = s.p(c); d = [2 * h * 16 for h in half]; f = {}
        for n, (w, h) in dict(north=(d[0], d[1]), south=(d[0], d[1]), east=(d[2], d[1]), west=(d[2], d[1]), up=(d[0], d[2]), down=(d[0], d[2])).items(): u, q = s.patch(w, h, m); f[n] = {'uv': u, 'uv_size': q}
        o = {'origin': [round(x - d[0] / 2, 3), round(y - d[1] / 2, 3), round(z - d[2] / 2, 3)], 'size': [round(v, 3) for v in d], 'uv': f}
        if any(rot): o |= {'pivot': [x, y, z], 'rotation': [round(rot[0], 3), round(rot[1], 3), round(rot[2], 3)]}
        s.at[b]['cubes'].append(o)
    def limb(s, b, p, q, r0, r1, m, parts=3, flat=1.):
        """a tapered, eight-sided limb from p to q"""
        p, q = np.array(p, float), np.array(q, float); d = (q - p); L = np.linalg.norm(d); d /= L; e = np.array((-d[0], d[1], -d[2])); a = math.degrees(math.asin(np.clip(e[2], -1, 1))); z = math.degrees(math.atan2(-e[0], e[1]))      # turned round for the file
        for k in range(parts):
            r = r0 + (r1 - r0) * (k + .5) / parts; c = p + d * L * (k + .5) / parts; h = L / parts / 2 + .012
            for u, v in ((1, .62), (.62, 1)): s.box(b, c, (r * u, h, r * v * flat), m, (-a, 0, -z))
def build(out):
    M = Model(); B = M.bone; B('root', (0, 0, 0)); B('body', (0, 1.6, 0), 'root'); B('neck', (0, 2.95, 0), 'body'); B('head', (0, 2.95, 0), 'neck'); B('crown', (0, 3.6, -.12), 'head'); B('star', (0, 2.2, .4), 'body')
    M.limb('body', (0, 1.45, 0), (0, 2.35, 0), .27, .5, 'b1', 4, .8); M.limb('body', (0, 2.32, 0), (0, 2.78, 0), .5, .2, 'b1', 3, .8); M.limb('body', (0, 2.7, 0), (0, 3.05, .04), .13, .12, 'b2', 1); M.limb('body', (0, 1.6, 0), (0, .8, 0), .24, .08, 'b2', 3)
    # the robe: nine strips that hang free and end in loose shards
    for k in range(9):
        a = math.radians(k * 40 + 10); u, w = math.cos(a), math.sin(a); B(f'strip{k}', (u * .28, 1.75, w * .24), 'body'); y = .55 + .18 * (k % 3); M.limb(f'strip{k}', (u * .27, 1.78, w * .23), (u * .6, y, w * .5), .16, .13, 'robe' if k % 2 else 'robed', 3); M.limb(f'strip{k}', (u * .6, y + .03, w * .5), (u * .64, y - .22, w * .54), .12, .03, 'plate', 2)
        B(f'shard{k}', (u * .5, .25, w * .42), f'strip{k}')
        for j in range(2): h = .085 - .02 * j; M.box(f'shard{k}', (u * (.6 - .17 * j), .22 - .2 * j + .12 * (k % 3), w * (.5 - .14 * j)), (h, h * 1.3, h), 'cyan' if (k + j) % 4 == 0 else 'plate', (20 * j, 0, 25))
    # the star it carries: a dark ball in a ring of light
    for u, v, w in ((.27, .17, .17), (.17, .27, .17), (.17, .17, .27), (.22, .22, .14), (.14, .22, .22), (.22, .14, .22)): M.box('body', (0, 2.2, .4), (u, v, w), 'void')
    for k in range(12): a = math.radians(k * 30); M.box('star', (math.cos(a) * .42, 2.2, .4 + math.sin(a) * .42), (.115, .03, .055), 'gold', (0, -k * 30 + 90, 0))
    for s in (-1, 1):
        M.limb('body', (s * .12, 2.68, .3), (s * .5, 2.45, .33), .055, .05, 'bone', 1); M.limb('body', (s * .5, 2.45, .33), (s * .34, 1.8, .34), .05, .04, 'bone', 1)
        for j in range(3): M.limb('body', (s * (.4 + .12 * j), 2.62 - .1 * j, -.05), (s * (.87 + .16 * j), 3.07 - .24 * j, -.23), .085, .035, 'bone', 2)
    # four arms: the upper pair raised over their work, the lower pair folded
    for n, s, el, ha in (('ur', -1, (-1.05, 2.0, .45), (-1.25, 2.75, .95)), ('ul', 1, (1.1, 2.15, .4), (1.35, 3.0, .85)), ('lr', -1, (-.75, 1.55, .4), (-.25, 1.45, .85)), ('ll', 1, (.75, 1.55, .4), (.25, 1.4, .85))):
        up = n[0] == 'u'; sh = (s * .42, 2.5 if up else 2.15, 0); el, ha = np.array(el), np.array(ha); B('arm_' + n, sh, 'body'); B('fore_' + n, el, 'arm_' + n); M.limb('arm_' + n, sh, el, .13, .09, 'b1', 3); M.limb('fore_' + n, el, ha, .095, .07, 'b1', 3); M.limb('fore_' + n, el + (0, -.05, 0), el + (s * .14, 0, -.24), .06, .02, 'bone', 1); c = (el + ha) / 2; d = (ha - el) / np.linalg.norm(ha - el); M.limb('fore_' + n, c - d * .05, c + d * .05, .125, .125, 'cyan', 1)
        for f in (-1, 0, 1): M.limb('fore_' + n, ha, ha + (f * .1, .27 if up else -.03, .05 if up else .24), .042, .025, 'b2', 1)
        if up:
            q = ha + (0, .6, 0); B('gem_' + n, q, 'fore_' + n)
            for h, r in ((.0, .15), (.09, .105), (-.09, .105), (.17, .05), (-.17, .05)): M.box('gem_' + n, q + (0, h, 0), (r, .05, r), 'cyan' if s < 0 else 'mag', (0, 45, 0))
    # the mask, and the dark behind it
    for k in range(9):
        y = 3.42 + (k - 4) * .104; t = math.sqrt(max(0, 1 - ((k - 4) / 4.55) ** 2)); w = (.30 - .16 * np.clip((3.4 - y) / .5, 0, 1)) * t; M.box('head', (0, y, .06), (w, .055, .3 * t), 'bone'); M.box('head', (0, y, .06), (w * .72, .055, .34 * t), 'bone')
        if 1 <= k <= 6: M.box('head', (0, y, .3), (.2 * math.sqrt(max(.05, 1 - ((y - 3.4) / .36) ** 2)), .055, .135), 'void')
    for x in (-.1, .1): M.box('head', (x, 3.5, .415), (.06, .028, .03), 'eye', (0, 0, 8 if x > 0 else -8))
    M.box('head', (0, 3.7, .33), (.035, .055, .03), 'mag')
    # the broken crescent, and its loose shards
    for k in range(23):
        a = math.radians(-90 + (k - 11) * 11.6); u = np.array((math.cos(a), math.sin(a))); o = np.array((0, 3.55)) + u * 1.0; b = u @ np.array((0, -.25)); i = -b + 0; q = math.sqrt(max(0, .82 ** 2 - (.0625 - b * b))); inner = np.array((0, 3.55)) + u * min(.99, q - b * 1.0 if False else (u[1] * .25 + math.sqrt(max(0, .82 ** 2 - (.25 * u[0]) ** 2)))); w = np.linalg.norm(o - inner)
        if w < .03: continue
        m = (o + inner) / 2; t = math.degrees(a) - 90; M.box('crown', (m[0], m[1], -.12), (.105, w / 2, .08), 'plate', (0, 0, t)); e = inner + u * .02; M.box('crown', (e[0], e[1], -.12), (.09, .03, .095), 'cyan', (0, 0, t))
    for k in range(5): a = math.radians(90 + (k - 2) * 24); h = .07 + .03 * (k == 2); c = (math.cos(a) * 1.02, 3.62 + math.sin(a) * 1.02, -.12); B(f'crown{k}', c, 'crown'); M.box(f'crown{k}', c, (h, h * 1.6, h), 'mag' if k == 2 else 'bone', (0, 45, 0))
    for b in M.bones:
        if not b['cubes']: del b['cubes']
    json.dump({'format_version': '1.12.0', 'minecraft:geometry': [{'description': {'identifier': 'geometry.keeper', 'texture_width': N, 'texture_height': N, 'visible_bounds_width': 5, 'visible_bounds_height': 6, 'visible_bounds_offset': [0, 2.5, 0]}, 'bones': M.bones}]}, open(out['geo'], 'w', newline='\n'), separators=(',', ':'))
    Image.fromarray(M.tex).save(out['tex'], optimize=True); Image.fromarray(M.glow).save(out['tex'].replace('.png', '_glowmask.png'), optimize=True)

    # ---- how it moves, sampled five times a second; every wave fits the length, so it loops without a jump
    def keys(L, f): return {f'{t:.2f}': [round(float(v), 3) for v in f(t / L * math.tau)] for t in np.arange(0, L + .001, .2)}
    S = math.sin; bones = {'root': {'position': keys(8, lambda t: (0, 1.4 * S(t * 2), 0))}, 'body': {'rotation': keys(8, lambda t: (1.2 * S(t), 1.5 * S(t + 1), .8 * S(t * 2)))}, 'crown': {'rotation': keys(8, lambda t: (0, 0, 2.5 * S(t)))}, 'star': {'rotation': keys(8, lambda t: (14 + 5 * S(t), 0, 18 + 6 * S(t + 2)))}}
    sway = {}
    for k in range(9): a = math.radians(k * 40 + 10); sway[f'strip{k}'] = {'rotation': keys(8, lambda t, a=a, k=k: (S(a) * (4 + 4 * S(t * 2 + k)), 0, math.cos(a) * (4 + 4 * S(t * 2 + k))))}; sway[f'shard{k}'] = {'position': keys(8, lambda t, k=k: (0, 1.3 * S(t * 2 + k * 1.3), 0)), 'rotation': keys(8, lambda t, k=k: (0, 20 * S(t + k), 12 * S(t * 2 + k)))}
    gems = {f'gem_{n}': {'position': keys(8, lambda t, o=o: (0, 1.4 * S(t * 3 + o), 0)), 'rotation': {'0.0': [0, 0, 0], '8.0': [0, 360 * d, 0]}} for n, o, d in (('ur', 0, 1), ('ul', 2, -1))}
    shards = {f'crown{k}': {'position': keys(8, lambda t, k=k: (0, .8 * S(t * 2 + k), 0))} for k in range(5)}
    arms = {'arm_ur': (lambda t: (3 * S(t), 0, 3 * S(t + 1))), 'arm_ul': (lambda t: (3 * S(t + 2), 0, 3 * S(t))), 'arm_lr': (lambda t: (2 * S(t * 2), 2 * S(t), 0)), 'arm_ll': (lambda t: (2 * S(t * 2 + 1), 2 * S(t), 0)), 'fore_ur': (lambda t: (4 * S(t * 2), 0, 0)), 'fore_ul': (lambda t: (4 * S(t * 2 + 2), 0, 0))}
    idle = {**bones, **sway, **gems, **shards, **{n: {'rotation': keys(8, f)} for n, f in arms.items()}}
    R = 4; rite = {'root': {'position': keys(R, lambda t: (0, 4 + 1.5 * S(t), 0))}, 'body': {'rotation': keys(R, lambda t: (-3, 2 * S(t), 0))}, 'star': {'rotation': {'0.0': [14, 0, 18], '4.0': [14, 1440, 18]}}, 'crown': {'rotation': keys(R, lambda t: (0, 0, 4 * S(t)))}, 'arm_ur': {'rotation': keys(R, lambda t: (22 + 3 * S(t * 2), -22, 0))}, 'arm_ul': {'rotation': keys(R, lambda t: (22 + 3 * S(t * 2 + 1), 22, 0))},
        'arm_lr': {'rotation': keys(R, lambda t: (28 + 3 * S(t * 2), 26, 0))}, 'arm_ll': {'rotation': keys(R, lambda t: (28 + 3 * S(t * 2 + 1), -26, 0))}, 'gem_ur': {'rotation': {'0.0': [0, 0, 0], '4.0': [0, 1080, 0]}, 'position': keys(R, lambda t: (0, 3 + S(t * 2), 0))}, 'gem_ul': {'rotation': {'0.0': [0, 0, 0], '4.0': [0, -1080, 0]}, 'position': keys(R, lambda t: (0, 3 + S(t * 2), 0))}}
    for k in range(5): a = math.radians(90 + (k - 2) * 24); rite[f'crown{k}'] = {'position': keys(R, lambda t, a=a, k=k: (-math.cos(a) * (3 + S(t * 2 + k)), math.sin(a) * (3 + S(t * 2 + k)), 0))}
    for k in range(9): a = math.radians(k * 40 + 10); rite[f'strip{k}'] = {'rotation': keys(R, lambda t, a=a, k=k: (S(a) * (16 + 5 * S(t * 3 + k)), 0, math.cos(a) * (16 + 5 * S(t * 3 + k))))}
    nod = {'neck': {'rotation': {'0.0': [0, 0, 0], '0.3': [16, 0, 0], '0.7': [12, 0, 0], '1.1': [0, 0, 0]}}, 'arm_lr': {'rotation': {'0.0': [0, 0, 0], '0.4': [16, 14, 0], '0.9': [16, 14, 0], '1.4': [0, 0, 0]}}}
    json.dump({'format_version': '1.8.0', 'animations': {'idle': {'loop': True, 'animation_length': 8, 'bones': idle}, 'rite': {'loop': True, 'animation_length': R, 'bones': rite}, 'nod': {'animation_length': 1.4, 'bones': nod}}}, open(out['anim'], 'w', newline='\n'), separators=(',', ':')); print('keeper:', sum(len(b.get('cubes', [])) for b in M.bones), 'cubes,', len(M.bones), 'bones, texture used to row', M.cur[1] + M.cur[2])
    return M
