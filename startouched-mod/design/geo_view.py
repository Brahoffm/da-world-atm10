"""Draws a GeckoLib model with its texture, at a moment of one of its movements: python geo_view.py out.png [animation time]..."""
import json, math, sys
import numpy as np
from PIL import Image
A = '../src/main/resources/assets/startouched/'
def R(w):
    x, y, z = (math.radians(v) for v in (-w[0], w[1], -w[2])); c, s = math.cos, math.sin
    return np.array([[c(z), -s(z), 0], [s(z), c(z), 0], [0, 0, 1]]) @ np.array([[c(y), 0, s(y)], [0, 1, 0], [-s(y), 0, c(y)]]) @ np.array([[1, 0, 0], [0, c(x), -s(x)], [0, s(x), c(x)]])
def key(d, t):
    k = sorted((float(a), b) for a, b in d.items()); return np.array([np.interp(t, [a for a, _ in k], [b[i] for _, b in k]) for i in range(3)])
def draw(yaw, pitch, anim, t, size=(480, 680), s=7.4, mid=(0, 38, 0)):
    G = json.load(open(A + 'geo/entity/keeper.geo.json'))['minecraft:geometry'][0]; T = np.array(Image.open(A + 'textures/entity/keeper.png')).astype(float); L = np.array(Image.open(A + 'textures/entity/keeper_glowmask.png')); an = json.load(open(A + 'animations/entity/keeper.animation.json'))['animations'][anim]['bones'] if anim else {}
    W, H = size; img = np.zeros((H, W, 3)) + (20, 15, 34); zb = np.full((H, W), 1e9); M = {}; cy, sy, cp, sp = math.cos(yaw), math.sin(yaw), math.cos(pitch), math.sin(pitch); V = np.array([[1, 0, 0], [0, cp, -sp], [0, sp, cp]]) @ np.array([[cy, 0, sy], [0, 1, 0], [-sy, 0, cy]])
    for b in G['bones']:
        P, o = M.get(b.get('parent'), (np.eye(3), np.zeros(3))); p = np.array(b['pivot'], float); a = an.get(b['name'], {}); r = R(key(a['rotation'], t)) if 'rotation' in a else np.eye(3); m = key(a['position'], t) if 'position' in a else np.zeros(3); M[b['name']] = Q, q = P @ r, P @ (p + m - r @ p) + o
        for c in b.get('cubes', []):
            f, d = np.array(c['origin'], float), np.array(c['size'], float); cr = R(c.get('rotation', (0, 0, 0))); cp_ = np.array(c.get('pivot', (0, 0, 0)), float)
            for n, u in c['uv'].items():
                ax, sg = {'north': (2, 0), 'south': (2, 1), 'west': (0, 0), 'east': (0, 1), 'down': (1, 0), 'up': (1, 1)}[n]; i, j = [k for k in range(3) if k != ax]; ns = max(2, int(d[i] * s * 1.3)), max(2, int(d[j] * s * 1.3)); a_, b_ = np.meshgrid((np.arange(ns[0]) + .5) / ns[0], (np.arange(ns[1]) + .5) / ns[1]); X = np.zeros(a_.shape + (3,)); X[..., i] = f[i] + a_ * d[i]; X[..., j] = f[j] + b_ * d[j]; X[..., ax] = f[ax] + sg * d[ax]; nrm = np.zeros(3); nrm[ax] = sg * 2 - 1
                X = (X - cp_) @ cr.T + cp_; X = X @ Q.T + q; nn = V @ Q @ cr @ nrm; Y = (X - mid) @ V.T
                if nn[2] > 0: continue
                uu, vv = (a_, 1 - b_) if ax == 2 else (a_, b_) if ax == 1 else (b_, 1 - a_) if False else ((X[..., 2] * 0 + (b_ if i == 1 else b_)), 1 - (a_ if i == 1 else b_)); tx = np.clip((u['uv'][0] + uu * u['uv_size'][0]).astype(int), 0, 255), np.clip((u['uv'][1] + vv * u['uv_size'][1]).astype(int), 0, 255); col = T[tx[1], tx[0], :3]; gl = L[tx[1], tx[0], 3:4] > 0; sh = .62 + .38 * max(0, nn @ np.array((-.35, .6, -.72))); col = np.where(gl, col, col * sh)
                px, py = (W / 2 - Y[..., 0] * -s * -1 * -1).astype(int), (H / 2 - Y[..., 1] * s).astype(int); ok = (px >= 0) & (px < W) & (py >= 0) & (py < H); px, py, z, col = px[ok], py[ok], Y[..., 2][ok], col[ok]; o_ = np.argsort(-z); px, py, z, col = px[o_], py[o_], z[o_], col[o_]; k = z < zb[py, px] + 1e-6; img[py[k], px[k]] = col[k]; zb[py[k], px[k]] = z[k]
    return Image.fromarray(np.clip(img, 0, 255).astype(np.uint8))
if __name__ == '__main__':
    v = [draw(.35, .1, 'idle', 0), draw(-.5, .1, 'idle', 3), draw(.3, .1, 'rite', 1), draw(2.7, .1, 'idle', 1)]; o = Image.new('RGB', (sum(i.width for i in v), v[0].height)); x = 0
    for i in v: o.paste(i, (x, 0)); x += i.width
    o.save(sys.argv[1])
