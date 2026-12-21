"""Voidrend's release: a void crescent flies forward 20 blocks, widening from 1.5 to 5 blocks, hitting what it passes.
Built like the Execute tendril: thin crying-obsidian block_display pieces along a crescent, moved each tick (clients
interpolate), with a dark trail and violet sparks on the leading edge.
Run: python slash_fx.py -> previews/voidrend/*.png, voidrend.gif
"""
import math, random, os
import tex3d as T
import execute_fx as E

os.makedirs('previews/voidrend', exist_ok=True)
add, sub, mul, norm, cross, rot = E.add, E.sub, E.mul, E.norm, E.cross, E.rot

PLAYER = (0.5, 1.62, -6.0)
FWD = (0.0, 0.0, 1.0); RIGHT = (-1.0, 0.0, 0.0); UP = (0, 1, 0)
START = add(add(PLAYER, FWD, 1.2), (0, -0.45, 0))     # chest height, just in front
MOBS = [(-0.6, 4.5), (1.4, 8.0), (-1.9, 11.5), (0.8, 15.0)]   # (x, z) feet; the slash passes them in turn
SPEED, RANGE, NPTS = 1.0, 20.0, 13
ROLL = math.radians(-18)                               # a slightly diagonal cut


def width(t): return 1.5 + 3.5 * min(1.0, t / 8)
def centre(t): return add(START, FWD, min(RANGE, t * SPEED))


def crescent(t):
    """points along the arc (tips bow back), and the half-thickness at each"""
    w = width(t); c = centre(t)
    r_ax = rot(RIGHT, FWD, ROLL); u_ax = rot(UP, FWD, ROLL)
    pts = []
    for i in range(NPTS):
        s = i / (NPTS - 1) * 2 - 1                      # -1 .. 1 across
        th = s * math.radians(70)
        x = math.sin(th) / math.sin(math.radians(70)) * w / 2
        back = (1 - math.cos(th)) * w * 0.45
        lift = -0.12 * w * (1 - math.cos(th))
        p = add(add(add(c, r_ax, x), FWD, -back), u_ax, lift)
        thick = 0.06 + 0.42 * (1 - abs(s)) ** 0.8 * (0.6 + 0.4 * min(1, t / 8))
        pts.append((p, thick))
    return pts


def slash_faces(t, tx):
    if t > RANGE / SPEED + 1: return []
    pts = crescent(t)
    out = []
    for i in range(NPTS - 1):
        (a, ra), (b, rb) = pts[i], pts[i + 1]
        r = (ra + rb) / 2
        # flattened pieces: thin in the travel direction, a bit taller than thick
        out += flat_seg(a, b, r, tx)
        out += flat_seg(add(a, FWD, 0.1), add(b, FWD, 0.1), r * 0.45, EDGE[0])    # the glowing amethyst edge in front
    return out
EDGE = [None]


def flat_seg(a, b, r, tx):
    """a block_display stretched from a to b: r tall (perpendicular to the cut), 0.08 deep along the flight"""
    ax = sub(b, a); ln = math.sqrt(E.dot(ax, ax)) or 1e-6; f = mul(ax, 1 / ln)
    depth = norm(sub(FWD, mul(f, E.dot(FWD, f))))
    up = cross(depth, f)
    c = mul(add(a, b), 0.5); hd = 0.06
    faces = []
    for n, half, u_, v_, ext in ((depth, hd, f, up, (ln * 1.08, 2 * r)), (mul(depth, -1), hd, f, up, (ln * 1.08, 2 * r)),
                                 (up, r, f, depth, (ln * 1.08, 2 * hd)), (mul(up, -1), r, f, depth, (ln * 1.08, 2 * hd))):
        fc = add(c, n, half)
        o = add(add(fc, u_, -ext[0] / 2), v_, ext[1] / 2)
        faces.append((o, mul(u_, ext[0]), mul(v_, -ext[1]), tx, 1.0, n))
    return faces


def mob_quads(t, hit_at):
    out = []
    for k, (x, z) in enumerate(MOBS):
        E.ZP = (x + 0.5, 0.0, z + 0.5)
        E.FW = (0, 0, -1); E.LZ = (-1, 0, 0)
        h = hit_at[k]
        death = max(0.0, (t - h) / 20) if h is not None and t >= h else 0
        out += E.zombie(death)
    return out


def hits():
    """tick at which the slash reaches each mob (if it's within the half-width then)"""
    res = []
    for x, z in MOBS:
        t = (z + 0.5 - START[2]) / SPEED
        res.append(t if abs(x + 0.5 - START[0]) <= width(t) / 2 + 0.3 else None)
    return res


DARK, BLACK, VIOLET, HOT = E.DARK, (0, 0, 0), E.VIOLET, E.HOT


def spawn(P, t, hit_at):
    rng = P.rng
    if t == 0:                                           # the release: a burst at the sword
        for _ in range(18): P.dust(add(START, (rng.uniform(-.5, .5), rng.uniform(-.4, .4), rng.uniform(0, .6))), 1.2, HOT, VIOLET)
        for _ in range(10): P.portal(START, 0.8)
    if t <= RANGE / SPEED:
        pts = crescent(t)
        for j, (p, th) in enumerate(pts):                # sparks on the leading edge, a dark wake behind
            if rng.random() < 0.6: P.dust(add(add(p, FWD, 0.15), (0, rng.uniform(-th, th), 0)), 0.6, HOT, VIOLET)
            if t >= 2 and j % 2 == 0: P.dust(add(p, FWD, -rng.uniform(0.3, 1.0)), 0.9, DARK, BLACK)
    for k, h in enumerate(hit_at):
        if h is not None and int(h) == t:
            x, z = MOBS[k]; c = (x + 0.5, 1.1, z + 0.5)
            for _ in range(14): P.dust(add(c, (rng.uniform(-.4, .4), rng.uniform(-.5, .5), rng.uniform(-.4, .4))), rng.uniform(0.8, 1.4), HOT, VIOLET)
            for _ in range(8): P.portal(c, 1.0)


def run(views, gif=None, gif_w=560):
    vox = E.ground()
    for k in list(vox):                                  # keep the lane clear of plants
        if vox[k] not in ('grass_block', 'dirt') and -4 < k[0] < 4 and k[2] < 22: del vox[k]
    tx = T.texture('minecraft:block/crying_obsidian').convert('RGBA')
    EDGE[0] = T.texture('minecraft:block/amethyst_block').convert('RGBA')
    hit_at = hits()
    for name, t_show, campos, look, w in views:
        P = E.Parts(3)
        for t in range(t_show + 1):
            spawn(P, t, hit_at)
            if t < t_show: P.tick()
        cam = T.Cam(campos, look_at=look, W=w, H=w * 9 // 16, ss=2)
        T.render(vox, cam, P.sprites(), out='previews/voidrend/' + name, quads=mob_quads(t_show, hit_at) + slash_faces(t_show, tx)); print(name)
    if gif:
        name, campos, look = gif
        cam = T.Cam(campos, look_at=look, W=gif_w, H=gif_w * 9 // 16, ss=2)
        P = E.Parts(3); frames = []
        for t in range(-5, 30):
            if t >= 0: spawn(P, t, hit_at)
            frames.append(T.render(vox, cam, P.sprites(), quads=mob_quads(t, hit_at) + slash_faces(t, tx) if t >= 0 else mob_quads(0, hit_at)).quantize(256))
            if t >= 0: P.tick()
        frames[0].save('previews/voidrend/' + name, save_all=True, append_images=frames[1:], duration=50, loop=0)
        print(name)


if __name__ == '__main__':
    L = add(PLAYER, FWD, 10)
    SIDE = (9.0, 3.2, 1.0); SL = (0.5, 0.8, 6.0)
    run([("1_release.png", 2, PLAYER, add(L, (0, -0.6, 0)), 960),
         ("2_widening.png", 6, PLAYER, add(L, (0, -0.6, 0)), 960),
         ("3_through.png", 12, PLAYER, add(L, (0, -0.6, 0)), 960),
         ("4_side.png", 9, SIDE, SL, 960)],
        gif=("voidrend.gif", PLAYER, add(L, (0, -0.6, 0))))
