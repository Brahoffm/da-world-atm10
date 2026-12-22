import os
import math, random, sys
sys.path.insert(0, os.path.expanduser(r"~/AppData/Local/Temp/claude/s/079786613245/scratchpad/pylib"))
from PIL import Image, ImageDraw, ImageFilter, ImageChops
from r3d import box_quads, Cam, draw, place, part, rot, ry, rx, mv
import mantle_fx as fx

random.seed(3)
SKIN, HAIR, SHIRT, PANTS, SHOE = (196, 146, 110, 255), (58, 38, 24, 255), (40, 120, 140, 255), (52, 48, 120, 255), (70, 70, 74, 255)
def head_col(i, j, nw, nh): return HAIR if j < 2 else SKIN
def arm_col(i, j, nw, nh): return SHIRT if j < 4 else SKIN
def leg_col(i, j, nw, nh): return SHOE if j >= nh - 2 else PANTS
HEAD = box_quads(None, 0, 0, 8, 8, 8, (-4, -32, -4), colour=head_col)
BODY = box_quads(None, 0, 0, 8, 12, 4, (-4, -24, -2), colour=SHIRT)
ARM = box_quads(None, 0, 0, 4, 12, 4, (-2, -2, -2), colour=arm_col)
LEG = box_quads(None, 0, 0, 4, 12, 4, (-2, 0, -2), colour=leg_col)
def player(swing):
    q = HEAD + BODY
    q += part(ARM, (-6, -22, 0), rx(swing)) + part(ARM, (6, -22, 0), rx(-swing))
    q += part(LEG, (-2, -12, 0), rx(-swing)) + part(LEG, (2, -12, 0), rx(swing))
    return q

COL = {'dust': (fx.BLACK, fx.BLACK), 'deep': (fx.DEEP, fx.BLACK), 'core': (fx.BLACK, fx.BLACK),
       'glow': (fx.VIOLET, fx.DEEP), 'tip': (fx.HOT, fx.VIOLET), 'hot': (fx.HOT, fx.RIM), 'rim': (fx.RIM, fx.DEEP),
       'pulse': (fx.HOT, fx.VIOLET), 'wisp': (fx.DEEP, fx.BLACK), 'portal': ((0.8, 0.4, 1.0), (0.45, 0.1, 0.7))}
GLOW = {'glow', 'tip', 'hot', 'rim', 'portal', 'pulse'}
def lerp(a, b, k): return tuple(a[i] + (b[i] - a[i]) * k for i in range(3))
parts = []
def add(pos, vel, life, s, kind): parts.append([list(pos), list(vel), 0, life, s, kind])
def spawn(t, grow, run):
    lead = 0.28 * run * 1.5                                 # spawned where the player will be, not where they were
    for x, y, z, kind, s in fx.points(t, grow, run):
        z += lead
        life = max(4, int(8 / (random.random() * 0.8 + 0.2) * max(0.5, s)))
        if kind == 'pulse': life = 4
        add((x, y, z), [(random.random() - 0.5) * 0.006 for _ in range(3)], life, s, kind)
    if grow >= 1:
        for _ in range(2):
            k = random.randrange(6); u = random.uniform(0.35, 1.0); x, y, z = fx.tpoint(k, u, t, run)
            add((x, y, z), (0, 0.018, 0), 30, 0.5, 'wisp')
        if t % 3 == 0:
            for _ in range(3):
                o = [(random.random() - 0.5) * 1.3, (random.random() - 0.5) * 0.8, (random.random() - 0.5) * 1.3]
                parts.append([['portal', o], None, 0, 30 + random.randint(0, 10), 0.5, 'portal'])
def step(move):
    for p in parts:
        p[2] += 1
        if p[0][0] != 'portal':
            for k in range(3): p[0][k] += p[1][k]
            p[0][2] -= move                                  # the world slides past a running player
            if p[5] != 'wisp':
                for k in range(3): p[1][k] *= 0.96
    parts[:] = [p for p in parts if p[2] < p[3]]

SS = 2; W, H = 400, 400; OY = 22
def to_world(P): return (P[0] * 16, -P[1] * 16 + OY, -P[2] * 16)
def sprites(m, glow_pass=False):
    out = []
    for pos, v, age, life, s, kind in parts:
        k = age / life
        if pos[0] == 'portal':
            o = pos[1]; e = (1 - k) ** 2
            P = (o[0] * e, fx.CY + o[1] * e, o[2] * e); size = 0.06
        else:
            P = pos; size = 0.12 * s * min(1, k * 5 + 0.3) * (1 - 0.5 * k if kind == 'wisp' else 1)
        c0, c1 = COL[kind]; c = lerp(c0, c1, k)
        if glow_pass and kind not in GLOW: c = (0, 0, 0)
        out.append((mv(m, to_world(P)), size * 16, (int(c[0] * 255), int(c[1] * 255), int(c[2] * 255), 255)))
    return out

bg = Image.new("RGBA", (W * SS, H * SS)); bd = ImageDraw.Draw(bg)
for y in range(H * SS):
    k = y / (H * SS); bd.line([(0, y), (W * SS, y)], fill=(int(132 - 70 * k), int(128 - 72 * k), int(160 - 58 * k), 255))
cam = Cam(W, H, f=1000, D=135, ss=SS)
font_img = None
def frame(ang, swing, label):
    m = ry(ang)
    img = bg.copy()
    model = place(player(swing), (0, OY, 0), m)
    draw(img, cam, model, sprites=sprites(m))
    g = Image.new("RGBA", img.size, (0, 0, 0, 255))
    draw(g, cam, [(q, (0, 0, 0, 255), n) for q, c, n in model], sprites=sprites(m, True))
    g = g.convert("RGB")
    glow = ImageChops.add(g.filter(ImageFilter.GaussianBlur(4 * SS)), g.filter(ImageFilter.GaussianBlur(10 * SS)).point(lambda v: v * 0.6))
    out = ImageChops.screen(img.convert("RGB"), glow).resize((W, H), Image.LANCZOS)
    ImageDraw.Draw(out).text((10, H - 20), label, fill=(235, 225, 255))
    return out

frames = []
t = 0
for f in range(45):                                         # 1: putting it on - it unfurls
    g = min(1.0, f / 30)
    spawn(t, g, 0); step(0); t += 1
    frames.append(frame(math.pi * 0.78, 0, 'Putting it on'))
for f in range(120):                                        # 2: standing - a full turn
    spawn(t, 1, 0); step(0); t += 1
    frames.append(frame(math.pi * 0.78 + 2 * math.pi * f / 120, 0, 'Standing'))
for f in range(80):                                         # 3: sprinting, seen from the side
    r = min(1.0, f / 12)
    spawn(t, 1, r); step(0.28 * r); t += 1
    frames.append(frame(math.pi * 0.5, 0.9 * r * math.sin(f * 0.55), 'Sprinting'))
pal = [f.quantize(colors=200, method=Image.Quantize.MEDIANCUT) for f in frames]
pal[0].save("previews/mantle/void_mantle_v3.gif", save_all=True, append_images=pal[1:], duration=50, loop=0)
for i, name in ((20, 'unfurl'), (45, 'back'), (45 + 60, 'front'), (45 + 120 + 60, 'sprint')):
    frames[i].save("previews/mantle/void_mantle_v3_%s.png" % name)
print('ok', len(frames))
