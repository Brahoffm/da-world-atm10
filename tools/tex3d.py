"""First-person textured voxel renderer: real block textures from the game and mod jars, Minecraft's face shading
(top 1.0, north/south 0.8, east/west 0.6, bottom 0.5), a perspective camera at eye height, and particles drawn
with the game's own particle sprites. World axes as in Minecraft: x east, y up, z south."""
import os
import io, json, math, random, re, sys, zipfile
sys.path.insert(0, os.path.expanduser(r"~/AppData/Local/Temp/claude/s/079786613245/scratchpad/pylib"))
from PIL import Image, ImageDraw
import block_colors as BC

VANILLA = zipfile.ZipFile(os.path.expanduser(r"~/curseforge/minecraft/Install/versions/1.21.1/1.21.1.jar"))
_tex = {}
def texture(ref):
    """'ns:block/name' -> 16x16 RGBA (first frame)"""
    if ref in _tex: return _tex[ref]
    ns, p = ref.split(':') if ':' in ref else ('minecraft', ref)
    path = 'assets/%s/textures/%s.png' % (ns, p)
    zs = [VANILLA] if ns == 'minecraft' else BC.jars().get(ns, [])
    im = None
    for z in zs:
        if path in z.namelist():
            im = Image.open(io.BytesIO(z.read(path))).convert("RGBA"); break
    if im is None: im = Image.new("RGBA", (16, 16), (255, 0, 255, 255))
    im = im.crop((0, 0, im.width, im.width)).resize((16, 16), Image.NEAREST)
    _tex[ref] = im
    return im

GRASS = (145, 189, 89); FOLIAGE = (119, 171, 47); BIRCH = (128, 167, 85)
def tint(im, c):
    px = im.load(); out = im.copy(); po = out.load()
    for y in range(16):
        for x in range(16):
            r, g, b, a = px[x, y]; po[x, y] = (r * c[0] // 255, g * c[1] // 255, b * c[2] // 255, a)
    return out

# shapes: cube {face: tex}, slab (bottom half), cross (plants), chain
_spec = {}
def spec(block):
    """-> (shape, {up, down, north, south, east, west: RGBA 16x16})"""
    if block in _spec: return _spec[block]
    b = block if ':' in block else 'minecraft:' + block
    ns, name = b.split(':')
    T = lambda r: texture(r if ':' in r else 'minecraft:' + r)
    six = lambda t: {f: t for f in ('up', 'down', 'north', 'south', 'east', 'west')}
    col = lambda end, side: dict(up=end, down=end, north=side, south=side, east=side, west=side)
    if ns == 'minecraft':
        if name == 'grass_block':
            s = ('cube', dict(up=tint(T('block/grass_block_top'), GRASS), down=T('block/dirt'), **{f: T('block/grass_block_side') for f in ('north', 'south', 'east', 'west')}))
        elif name.endswith('_log'): s = ('cube', col(T('block/%s_top' % name), T('block/' + name)))
        elif name.endswith('_leaves'): s = ('leaves', six(tint(T('block/' + name), BIRCH if 'birch' in name else FOLIAGE)))
        elif name in ('quartz_pillar',): s = ('cube', col(T('block/quartz_pillar_top'), T('block/quartz_pillar')))
        elif name == 'smooth_quartz': s = ('cube', six(T('block/quartz_block_bottom')))
        elif name == 'smooth_stone': s = ('cube', six(T('block/smooth_stone')))
        elif name == 'chain': s = ('chain', six(T('block/chain')))
        elif name in ('poppy', 'dandelion', 'oxeye_daisy', 'azure_bluet', 'cornflower', 'short_grass'):
            t = T('block/' + name); s = ('cross', six(tint(t, GRASS) if name == 'short_grass' else t))
        elif name in ('light', 'air'): s = ('none', {})
        else: s = ('cube', six(T('block/' + name)))
    else:
        # read the mod's model: cube_all / cube_column / slab
        mdl = None
        for z in BC.jars().get(ns, []):
            p = 'assets/%s/models/block/%s.json' % (ns, name)
            if p in z.namelist(): mdl = json.loads(z.read(p)); break
        tx = (mdl or {}).get('textures', {}); parent = (mdl or {}).get('parent', '')
        if 'all' in tx: s = ('cube', six(T(tx['all'])))
        elif 'end' in tx: s = ('cube', col(T(tx['end']), T(tx['side'])))
        elif 'slab' in parent: s = ('slab', dict(up=T(tx['top']), down=T(tx['bottom']), **{f: T(tx['side']) for f in ('north', 'south', 'east', 'west')}))
        else: s = ('cube', six(T(ns + ':block/' + name)))
    _spec[block] = s
    return s

SHADE = dict(up=1.0, down=0.5, north=0.8, south=0.8, east=0.6, west=0.6)
DIRS = dict(up=(0, 1, 0), down=(0, -1, 0), north=(0, 0, -1), south=(0, 0, 1), east=(1, 0, 0), west=(-1, 0, 0))

def face_frame(x, y, z, f, h=1.0):
    """origin (texture top-left) and the u, v axes (each spanning the face) for face f of the block at x, y, z"""
    if f == 'up': return (x, y + h, z), (1, 0, 0), (0, 0, 1)
    if f == 'down': return (x, y, z + 1), (1, 0, 0), (0, 0, -1)
    if f == 'north': return (x + 1, y + h, z), (-1, 0, 0), (0, -h, 0)
    if f == 'south': return (x, y + h, z + 1), (1, 0, 0), (0, -h, 0)
    if f == 'west': return (x, y + h, z), (0, 0, 1), (0, -h, 0)
    return (x + 1, y + h, z + 1), (0, 0, -1), (0, -h, 0)            # east


class Cam:
    def __init__(self, pos, look_at=None, yaw=0, pitch=0, W=1280, H=720, fov=70, ss=2):
        self.p = pos; self.W, self.H, self.ss = W * ss, H * ss, ss
        if look_at:
            dx, dy, dz = (look_at[i] - pos[i] for i in range(3))
            yaw = math.degrees(math.atan2(-dx, dz)); pitch = -math.degrees(math.atan2(dy, math.hypot(dx, dz)))
        yr, pr = math.radians(yaw), math.radians(pitch)
        self.f = (-math.sin(yr) * math.cos(pr), -math.sin(pr), math.cos(yr) * math.cos(pr))
        r = (self.f[1] * 0 - self.f[2] * 1, self.f[2] * 0 - self.f[0] * 0, self.f[0] * 1 - self.f[1] * 0)   # f x up
        n = math.sqrt(sum(c * c for c in r)); self.r = tuple(c / n for c in r)
        self.u = (self.r[1] * self.f[2] - self.r[2] * self.f[1], self.r[2] * self.f[0] - self.r[0] * self.f[2], self.r[0] * self.f[1] - self.r[1] * self.f[0])
        self.F = (self.H / 2) / math.tan(math.radians(fov) / 2)
    def proj(self, q):
        v = (q[0] - self.p[0], q[1] - self.p[1], q[2] - self.p[2])
        zc = v[0] * self.f[0] + v[1] * self.f[1] + v[2] * self.f[2]
        if zc < 0.05: return None
        xc = v[0] * self.r[0] + v[1] * self.r[1] + v[2] * self.r[2]
        yc = v[0] * self.u[0] + v[1] * self.u[1] + v[2] * self.u[2]
        return (self.W / 2 + xc / zc * self.F, self.H / 2 - yc / zc * self.F, zc)


def opaque(b):
    if b is None: return False
    s = spec(b)[0]
    return s == 'cube'


def sky(cam):
    img = Image.new("RGB", (cam.W, cam.H)); d = ImageDraw.Draw(img)
    for y in range(cam.H):
        # direction of this row, from the horizon up
        k = max(0.0, min(1.0, 0.5 - (y - cam.H / 2) / cam.F * 0.0 - (y / cam.H - 0.5)))
        top, hor = (120, 167, 255), (192, 216, 255)
        t = max(0.0, min(1.0, (cam.H / 2 - y) / (cam.H / 2) + 0.35))
        d.line([(0, y), (cam.W, y)], fill=tuple(int(hor[i] + (top[i] - hor[i]) * t) for i in range(3)))
    return img


def render(vox, cam, particles=(), out=None, detail_px=10, boxes=()):
    """vox {(x, y, z): block}; particles [(pos, size_blocks, rgba, sprite)];
    boxes [(x0, y0, z0, sx, sy, sz, block)] = block_display entities (the block model stretched over the box)"""
    img = sky(cam); d = ImageDraw.Draw(img, "RGBA")
    items = []
    for (x, y, z), b in vox.items():
        shape, tx = spec(b)
        if shape == 'none': continue
        c = (x + 0.5, y + 0.5, z + 0.5)
        dist = math.dist(c, cam.p)
        if dist > 140: continue
        if shape in ('cube', 'leaves', 'slab'):
            h = 0.5 if shape == 'slab' else 1.0
            for f, (dx, dy, dz) in DIRS.items():
                nb = vox.get((x + dx, y + dy, z + dz))
                if shape != 'slab' and opaque(nb): continue
                if shape == 'leaves' and nb == b: continue
                if shape == 'slab' and f == 'down' and opaque(nb): continue
                o, U, V = face_frame(x, y, z, f, h)
                fc = (o[0] + (U[0] + V[0]) / 2, o[1] + (U[1] + V[1]) / 2, o[2] + (U[2] + V[2]) / 2)
                if (fc[0] - cam.p[0]) * dx + (fc[1] - cam.p[1]) * dy + (fc[2] - cam.p[2]) * dz >= 0: continue   # facing away
                vrange = (8, 16) if shape == 'slab' and f not in ('up', 'down') else (0, 16)
                items.append((math.dist(fc, cam.p), 'face', (o, U, V, tx[f], SHADE[f], vrange)))
        elif shape in ('cross', 'chain'):
            w = 0.5 if shape == 'cross' else 0.09
            planes = ([((x + .5 - .35, y + 1, z + .5 - .35), (.7, 0, .7)), ((x + .5 - .35, y + 1, z + .5 + .35), (.7, 0, -.7))] if shape == 'cross'
                      else [((x + .5 - w, y + 1, z + .5), (2 * w, 0, 0)), ((x + .5, y + 1, z + .5 - w), (0, 0, 2 * w))])
            for k, (o, U) in enumerate(planes):
                ur = (0, 16) if shape == 'cross' else ((0, 3) if k == 0 else (3, 6))
                items.append((dist, 'plane', (o, U, (0, -1, 0), tx['north'], 0.9, ur)))
    for x0, y0, z0, sx, sy, sz, b in boxes:
        tx = spec(b)[1]
        frames = {'up': ((x0, y0 + sy, z0), (sx, 0, 0), (0, 0, sz)), 'down': ((x0, y0, z0 + sz), (sx, 0, 0), (0, 0, -sz)),
                  'north': ((x0 + sx, y0 + sy, z0), (-sx, 0, 0), (0, -sy, 0)), 'south': ((x0, y0 + sy, z0 + sz), (sx, 0, 0), (0, -sy, 0)),
                  'west': ((x0, y0 + sy, z0), (0, 0, sz), (0, -sy, 0)), 'east': ((x0 + sx, y0 + sy, z0 + sz), (0, 0, -sz), (0, -sy, 0))}
        for f, (o, U, V) in frames.items():
            dx, dy, dz = DIRS[f]
            fc = (o[0] + (U[0] + V[0]) / 2, o[1] + (U[1] + V[1]) / 2, o[2] + (U[2] + V[2]) / 2)
            if (fc[0] - cam.p[0]) * dx + (fc[1] - cam.p[1]) * dy + (fc[2] - cam.p[2]) * dz >= 0: continue
            items.append((math.dist(fc, cam.p) + 1.5, 'face', (o, U, V, tx[f], 1.0, (0, 16))))   # full-bright backdrop, behind the swirl
    for pos, size, rgba, sprite in particles:
        items.append((math.dist(pos, cam.p), 'particle', (pos, size, rgba, sprite)))
    items.sort(key=lambda it: -it[0])
    for _, kind, data in items:
        if kind == 'particle':
            pos, size, rgba, sprite = data
            pp = cam.proj(pos)
            if not pp: continue
            s = max(1, int(size * cam.F / pp[2]))
            sp = sprite.resize((s, s), Image.NEAREST)
            r, g, b, a = rgba
            px = sp.load()
            col = Image.new("RGBA", (s, s))
            pc = col.load()
            for yy in range(s):
                for xx in range(s):
                    q = px[xx, yy]
                    if q[3]: pc[xx, yy] = (q[0] * r // 255, q[1] * g // 255, q[2] * b // 255, q[3] * a // 255)
            img.paste(col, (int(pp[0] - s / 2), int(pp[1] - s / 2)), col)
            continue
        o, U, V, tex, sh, rng_ = data
        corners = [o, tuple(o[i] + U[i] for i in range(3)), tuple(o[i] + U[i] + V[i] for i in range(3)), tuple(o[i] + V[i] for i in range(3))]
        P = [cam.proj(c) for c in corners]
        if any(p is None for p in P): continue
        span = max(math.dist(P[0][:2], P[2][:2]), math.dist(P[1][:2], P[3][:2]))
        tp = tex.load()
        if kind == 'plane':                                       # thin cut-out planes, u range given
            u0, u1 = rng_
            for j in range(16):
                for i in range(u0, u1):
                    c = tp[i, j]
                    if c[3] < 100: continue
                    a0, a1 = (i - u0) / (u1 - u0), (i + 1 - u0) / (u1 - u0)
                    q = [cam.proj(tuple(o[k] + U[k] * a + V[k] * bb for k in range(3))) for a, bb in ((a0, j / 16), (a1, j / 16), (a1, (j + 1) / 16), (a0, (j + 1) / 16))]
                    if None in q: continue
                    d.polygon([(p[0], p[1]) for p in q], fill=(int(c[0] * sh), int(c[1] * sh), int(c[2] * sh), 255))
            continue
        v0, v1 = rng_
        if span < detail_px * cam.ss:                              # far away: one flat polygon in the texture's average colour
            px = [tp[i, j] for i in range(16) for j in range(v0, v1) if tp[i, j][3] > 100]
            if not px: continue
            c = tuple(sum(p[k] for p in px) // len(px) for k in range(3))
            d.polygon([(p[0], p[1]) for p in P], fill=tuple(int(c[k] * sh) for k in range(3)) + (255,))
            continue
        n = 16
        grid = [[cam.proj(tuple(o[k] + U[k] * (i / n) + V[k] * (j / n) for k in range(3))) for i in range(n + 1)] for j in range(n + 1)]
        rows = v1 - v0
        for j in range(n):
            for i in range(n):
                tj = v0 + int(j * rows / n)
                c = tp[i, tj]
                if c[3] < 100: continue
                q = (grid[j][i], grid[j][i + 1], grid[j + 1][i + 1], grid[j + 1][i])
                d.polygon([(p[0], p[1]) for p in q], fill=(int(c[0] * sh), int(c[1] * sh), int(c[2] * sh), 255))
    res = img.resize((cam.W // cam.ss, cam.H // cam.ss), Image.LANCZOS)
    if out: res.save(out)
    return res
