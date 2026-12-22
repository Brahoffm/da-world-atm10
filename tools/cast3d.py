"""The cast as they look in game now (the Hollow Merchant, Nyx and Orion), drawn as sprites for the title and loading screens.

The models come from merchant_mod_mock.py and banker_mod_mock.py. Rotations use r3d.py's space (x right, y down,
z away, the face looks towards -z), so a scene can place them next to r3d's particles.
"""
import math, os, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import numpy as np
from PIL import Image, ImageFilter
import merchant_mod_mock as MM
_merchant_anim = MM.anim; _merchant_root = MM.ROOT
import banker_mod_mock as BM

FLIP = np.diag([1.0, -1.0, 1.0])


class Actor:
    def __init__(self, who):
        self.who = who
        if who == "merchant":
            self.root, self.anim, self.kind, self.neck, self.nozzles = _merchant_root, _merchant_anim, "", 27.5, []
        else:
            BM.use(who); self.root, self.anim, self.kind = MM.ROOT, BM.anim, BM.KIND
            # where the jets leave the pack, in r3d's space from the neck
            self.neck, self.nozzles = (29, [(-2.6, 12, 3.8), (2.6, 12, 3.8)]) if who == "nyx" else (29.4, [(-8, 11, 4.8), (8, 11, 4.8)])

    def sprite(self, m, scale, t=0.0, wink=False, turn=None, ss=3):
        """-> (RGBA image, (x, y) of the neck in it). m: 3x3 rotation in r3d's space; turn: {bone: extra degrees (x, y, z)}"""
        turn = turn or {}
        def anim(name, tt, w):
            r, o = self.anim(name, tt, w); e = turn.get(name)
            return (r if e is None else tuple(a + b for a, b in zip(r, e))), o
        MM.anim, BM.KIND = anim, self.kind
        boxes = [b for b in MM.world_boxes(self.root, t % 1, wink)]
        k = scale * ss; R = ss * max(6, int(34 * scale)); W = H = 2 * R
        V = FLIP @ np.array(m, float) @ FLIP; c = np.array([0, self.neck, 0.0])
        zb = np.full((H, W), -1e9); col = np.zeros((H, W, 3)); al_ = np.zeros((H, W)); glw = np.zeros((H, W, 3))
        light = np.array([-0.45, 0.75, -0.5]); light /= np.linalg.norm(light)
        for frm, to, M, T, colr, glow, tex, al, _ in sorted(boxes, key=lambda b: b[7] < 0.99):
            cs = np.array([[x, y, z] for x in (frm[0], to[0]) for y in (frm[1], to[1]) for z in (frm[2], to[2])])
            w = (M @ cs.T).T + T
            if w[:, 1].min() > 500: continue                      # hidden bones
            q = (V @ (w - c).T).T; P = np.stack([R + q[:, 0] * k, R - q[:, 1] * k, -q[:, 2]], 1)
            for idx, n in MM.FACES:
                nw = V @ (M @ np.array(n, float))
                if nw[2] > 0.02: continue
                p0, p1, p3 = P[idx[0]], P[idx[1]], P[idx[3]]
                a, b = p1 - p0, p3 - p0; det = a[0] * b[1] - a[1] * b[0]
                if abs(det) < 1e-6: continue
                far = p1 + p3 - p0; xs = (p0[0], p1[0], p3[0], far[0]); ys = (p0[1], p1[1], p3[1], far[1])
                x0, x1, y0, y1 = max(0, int(min(xs))), min(W, int(max(xs)) + 1), max(0, int(min(ys))), min(H, int(max(ys)) + 1)
                if x0 >= x1 or y0 >= y1: continue
                gx, gy = np.meshgrid(np.arange(x0, x1) + .5 - p0[0], np.arange(y0, y1) + .5 - p0[1])
                u = (gx * b[1] - gy * b[0]) / det; v = (a[0] * gy - a[1] * gx) / det
                hit = (u >= 0) & (u <= 1) & (v >= 0) & (v <= 1)
                if not hit.any(): continue
                iy, ix = np.nonzero(hit); uu, vv = u[hit], v[hit]; dd = p0[2] + uu * a[2] + vv * b[2]
                Y, X = iy + y0, ix + x0; front = dd > zb[Y, X]
                if not front.any(): continue
                lu, lv = np.linalg.norm(cs[idx[1]] - cs[idx[0]]), np.linalg.norm(cs[idx[3]] - cs[idx[0]])
                tu, tv = np.floor(uu * max(1, lu)), np.floor(vv * max(1, lv))
                nz = MM.hsh(tu + frm[0] * 3, tv + frm[1] * 5, n[0] * 7 + n[1] * 11 + n[2] * 13 + frm[2])
                shade = 1.0 if glow else 0.74 + 0.5 * max(0.0, float(nw @ light))
                f = {"cloth": 0.9 + 0.2 * nz, "metal": 0.85 + 0.3 * nz, "wood": 0.8 + 0.3 * nz, "sigil": 0.8 + 0.3 * nz, "core": 0.3 + 0 * nz}.get(tex, 1 + 0 * nz)
                rgb = np.array(colr, float)[None] * f[:, None] * shade
                if tex == "void": rgb[MM.hsh(tu, tv, frm[1]) > 0.93] = (90, 70, 150)
                Y, X, rgb, dd = Y[front], X[front], rgb[front], dd[front]
                if al >= 0.99: zb[Y, X] = dd; col[Y, X] = rgb; al_[Y, X] = 1
                else:
                    keep = al_[Y, X][:, None]; na = al + keep[:, 0] * (1 - al)
                    col[Y, X] = (rgb * al + col[Y, X] * keep * (1 - al)) / na[:, None]; al_[Y, X] = na
                if glow: glw[Y, X] = rgb
        pre = np.dstack([np.clip(col, 0, 255) * al_[..., None], al_ * 255]).reshape(H // ss, ss, W // ss, ss, 4).mean((1, 3))   # supersampled, premultiplied
        a = pre[..., 3]; rgb = pre[..., :3] / np.maximum(a, 1)[..., None] * 255
        im = Image.fromarray(np.dstack([np.clip(rgb, 0, 255), np.where(a < 70, 0, np.minimum(255, a * 1.35))]).astype(np.uint8), "RGBA")
        g = np.clip(glw, 0, 255).reshape(H // ss, ss, W // ss, ss, 3).mean((1, 3)).astype(np.uint8)
        soft = np.asarray(Image.fromarray(g, "RGB").filter(ImageFilter.GaussianBlur(max(1, scale * 0.8))), float) * 0.5
        arr = np.asarray(im).astype(float); arr[..., :3] += soft; im = Image.fromarray(np.clip(arr, 0, 255).astype(np.uint8), "RGBA")
        return im, (R / ss, R / ss)


# lifting the free arm to wave (added to its resting pose); the swing itself goes on top, about z
WAVE = {"nyx": {"arm_l": (-20, 0, -135)}, "orion": {"arm_r": (-14, 0, 130)}}


def put(img, cam, actor, pos, m, scale, **kw):
    """draws the actor on img with its neck at world pos"""
    x, y, z = cam.proj(pos); s, (ax, ay) = actor.sprite(m, scale * cam.f / z, **kw)
    x0, y0 = round(x - ax), round(y - ay)
    if x0 >= img.width or y0 >= img.height or x0 + s.width <= 0 or y0 + s.height <= 0: return
    layer = Image.new("RGBA", img.size, (0, 0, 0, 0)); layer.paste(s, (x0, y0)); img.alpha_composite(layer)


if __name__ == "__main__":                                     # a quick look: python cast3d.py out.png
    import r3d
    sh = Image.new("RGBA", (1500, 900), (22, 18, 44, 255))
    for i, w in enumerate(("merchant", "nyx", "orion")):
        a = Actor(w); s, _ = a.sprite(r3d.rot(0, 0.35, 0), 6, t=.15); sh.alpha_composite(s, (i * 480 + 20, 40))
        for j, (p, y) in enumerate(((0, 0), (1.0, math.pi / 2), (0.9, math.pi))):
            s, _ = a.sprite(r3d.rot(p, y, 0), 1.7, t=.15, turn=WAVE.get(w) if j == 0 else None)
            sh.alpha_composite(s.resize((s.width * 2, s.height * 2), 0), (i * 480 + j * 150, 560))
    sh.save(sys.argv[1])
