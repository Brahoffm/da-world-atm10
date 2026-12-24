"""How the singularities look: 64 by 64, 24 frames. machines_art.py writes them into the mod."""
import math, random, numpy as np
from PIL import Image, ImageDraw
N, F = 64, 24; T = math.tau
yy, xx = np.mgrid[0:N, 0:N]; X = (xx - N/2 + .5) / (N/2); Y = (yy - N/2 + .5) / (N/2); R = np.hypot(X, Y); A = np.arctan2(Y, X)
C = lambda *c: np.array(c, float)
def new(): return np.zeros((N, N, 4))
def put(im, m, col, k=1.):
    m = np.broadcast_to(m, (N, N)); col = np.broadcast_to(np.asarray(col, float), (N, N, 3)); k = np.broadcast_to(np.asarray(k, float), (N, N))[..., None]
    v = np.clip(np.round(col * k / 14) * 14, 0, 255); im[m, :3] = v[m]; im[m, 3] = 255
def disc(tilt, ang):
    c, s = math.cos(ang), math.sin(ang); u = X*c + Y*s; v = (-X*s + Y*c) / tilt; return np.hypot(u, v), np.arctan2(v, u), v
def dot(im, x, y, col, s=1):
    i, j = int(round((x+1)*N/2)), int(round((y+1)*N/2))
    for a in range(s):
        for b in range(s):
            if 0 <= i+a < N and 0 <= j+b < N: im[j+b, i+a] = (*col, 255)
def core(im, r, rim, deep=(8, 4, 16)):
    put(im, R < r + .06, rim); put(im, R < r, C(*rim) * .45); put(im, R < r - .05, deep)
def cube(im, x, y, s, col):
    i, j = (x+1)*N/2, (y+1)*N/2; c = C(*col); q = Image.fromarray(im.astype('uint8')); d = ImageDraw.Draw(q); w, h = s, s/2; K = lambda k: tuple(int(v) for v in np.clip(c*k, 0, 255)) + (255,)
    d.polygon([(i-w, j-h), (i, j), (i, j+s*1.1), (i-w, j+s*1.1-h)], fill=K(.8)); d.polygon([(i+w, j-h), (i, j), (i, j+s*1.1), (i+w, j+s*1.1-h)], fill=K(.52)); d.polygon([(i-w, j-h), (i, j-2*h), (i+w, j-h), (i, j)], fill=K(1.22)); im[:] = np.asarray(q)

def matter(f):
    t = f/F; im = new(); rnd = random.Random(5); cols = [(140,138,148), (222,140,96), (112,110,122), (240,204,84), (150,148,158), (92,220,212), (118,92,72), (206,214,224), (126,124,134), (226,70,58)]
    B = [(rnd.uniform(.72, .8), (k + rnd.uniform(-.12,.12))/10*T + t*T, 6 if k % 3 == 0 else 5 if k % 3 == 1 else 4, cols[k], rnd.uniform(-.04,.04)) for k in range(10)]
    G = [(rnd.uniform(.56, .97), rnd.random()*T + t*T, 1, (150,140,150) if k % 4 else (240,204,84), rnd.uniform(-.06,.06)) for k in range(34)]
    def ring(front):
        q, a, v = disc(.42, -.3); put(im, (q > .55) & (q < .97) & ((v > 0) == front) & (np.sin(q*34 + a) > .1), C(84,72,84))
        for r, a, s, c, o in sorted(B + G, key=lambda b: math.sin(b[1])):
            if (math.sin(a) > 0) == front:
                x, y = math.cos(a)*r, math.sin(a)*r*.42 + o; ca, sa = math.cos(-.3), math.sin(-.3); x, y = x*ca - y*sa, x*sa + y*ca
                cube(im, x, y, s, c) if s > 1 else dot(im, x, y, c, 2)
    ring(False); core(im, .37, (236,190,150)); ring(True); return im

def tidal(f):
    t = f/F; im = new(); rnd = random.Random(2)
    edge = .62 + .05*np.sin(A*6 + t*T) + .035*np.sin(A*11 - t*T*2); put(im, R < edge, C(24,86,190)); s = np.sin(A*3 + R*13 - t*T*2)
    put(im, (R < edge) & (s > .1), C(36,136,226)); put(im, (R < edge) & (s > .72), C(96,214,246)); put(im, (R < edge) & (R > edge-.06), C(206,246,255))
    core(im, .3, (120,226,255), (4,10,34))
    q, a, v = disc(.3, .42); w = np.sin(a*4 - t*T*2)*.05
    m = (abs(q - .82 - w) < .1) & ((v > 0) | (R > .62)); put(im, m, C(44,150,232)); put(im, m & (q > .86 + w), C(214,248,255)); put(im, m & (q < .76 + w), C(18,72,170))
    for k in range(12):
        a0 = rnd.random()*T; p = (rnd.random() + t) % 1; r = .98 - p*.3; dot(im, math.cos(a0 + p)*r, math.sin(a0 + p)*r, (168,236,255), 2 if k % 3 else 1)
    return im

def light(f):
    t = f/F; im = new()
    ray = np.maximum(np.abs(np.cos(A*4 + 0)), 0)**10 * .5 + np.abs(np.cos(A*8 + t*T))**8*.22; L = .46 + ray*(1 + .18*math.sin(t*T))
    put(im, R < L, C(255,150,40)); put(im, R < L*.9 - .02, C(255,204,84)); put(im, R < L*.76 - .02, C(255,240,170))
    put(im, R < .36, C(255,255,244)); put(im, (R < .24) & (R > .17), C(255,196,70)); put(im, R < .17, C(40,14,4))
    for tilt, ang, sp, col in ((.28, .55, 2, (120,226,255)), (.28, -.75, -2, (255,170,226))):
        q, a, v = disc(tilt, ang); m = (abs(q - .84) < .035) & ((v > 0) | (R > .36)); w = .5 + .5*np.sin(a*2 - t*T*sp); put(im, m & (w > .12), C(*col), .6 + .5*w); put(im, m & (w > .93), C(255,255,255))
    return im

def living(f):
    t = f/F; im = new(); rnd = random.Random(8)
    def vine(front):
        for ang, off, c in ((.5, 0, (62,150,58)), (-.6, .33, (44,120,62)), (1.57, .66, (84,170,64))):
            for k in range(150):
                a = k/150*T; z = math.sin(a)
                if (z > 0) != front: continue
                x, y = math.cos(a)*.7, z*.7*.38; r = 1 + .05*math.sin(a*6 + t*T); x, y = (x*math.cos(ang) - y*math.sin(ang))*r, (x*math.sin(ang) + y*math.cos(ang))*r; dot(im, x, y, c, 2)
            for k in range(9):
                a = (k/9 + off + t/9)*T; z = math.sin(a)
                if (z > 0) != front: continue
                x, y = math.cos(a)*.74, z*.74*.38; x, y = x*math.cos(ang) - y*math.sin(ang), x*math.sin(ang) + y*math.cos(ang); g = [(122,216,84), (88,190,76), (170,232,104)][k % 3]
                if k % 4 == 1:
                    for dx, dy in ((-.06,0), (.06,0), (0,-.06), (0,.06)): dot(im, x+dx, y+dy, (246,142,190), 2)
                    dot(im, x, y, (255,226,110), 2)
                else:
                    for d in range(4): dot(im, x + d*.03, y - d*.03, g, 3 if d in (1, 2) else 2)
    vine(False); core(im, .36, (150,240,110), (6,20,10)); beat = .5 + .5*math.sin(t*T); put(im, (R < .3) & (np.sin(A*5 + R*16 - t*T) > .86) & (R > .1), C(60,170,70), .6 + .6*beat); put(im, R < .09 + .03*beat, C(220,255,150)); vine(True)
    for k in range(14):
        p = (rnd.random() + t) % 1; x = rnd.uniform(-.8, .8); dot(im, x + .06*math.sin(p*T), .95 - 1.9*p, (224,255,150))
    return im

def hole(f):
    t = f/F; im = new(); pal = [C(214,150,104), C(64,170,255), C(255,214,96), C(110,226,92), C(236,60,86)]
    for k in range(5):
        d = (A - k*T/5 - R*3.4 + t*T/5 + math.pi) % T - math.pi; m = (np.abs(d) < .46*(1.15 - R)) & (R > .5) & (R < .99); put(im, m, pal[k], .55 + .6*(1 - np.abs(d)/.46))
    d4 = lambda a: np.stack(pal)[((a/T*5 + 50 + t) % 5).astype(int)]
    halo = (R > .44) & (R < .58); put(im, halo, d4(A) * .45 + C(255,226,190)*.6); put(im, (R > .47) & (R < .52), C(255,250,240)); put(im, R < .44, C(3,1,8))
    q, a, v = disc(.27, -.2); m = (q > .52) & (q < .99) & ((v > 0) | (R > .58)); w = .5 + .5*np.sin(a*3 + q*18 - t*T*2)
    put(im, m, d4(a + q*2) * .5 + C(255,200,150)*.45, .6 + .55*w); put(im, m & (q > .56) & (q < .64), C(255,248,232)); return im

SK = ['.wwwww.', 'wwwwwww', 'wkkwkkw', 'wkkwkkw', 'wwwkwww', '.wwwww.', '.w.w.w.']
def soul(f):
    t = f/F; im = new()
    lick = .1*np.sin(A*5 + t*T*2) + .07*np.sin(A*9 - t*T*3); up = np.clip(-Y, 0, 1); L = .55 + lick*(.5 + up) + up*.22
    put(im, R < L, C(112,14,40)); put(im, R < L - .09, C(190,28,58)); put(im, R < L - .18, C(246,84,92)); core(im, .33, (255,186,176), (20,2,12))
    for dx in (-.13, .13): put(im, np.hypot((X-dx)*1.1, (Y+.02)*.8) < .075, C(255,120,120)); put(im, np.hypot(X-dx, Y+.02) < .035, C(255,240,220))
    for k in range(5):
        a = (k/5 + t/5)*T; x, y = math.cos(a)*.8, math.sin(a)*.8; i, j = int((x+1)*N/2) - 3, int((y+1)*N/2) - 3
        for q in range(1, 9): dot(im, math.cos(a - q*.055)*.8, math.sin(a - q*.055)*.8, (int(200 - q*14), int(60 - q*5), 92), 3 if q < 6 else 2)
        for yy_, row in enumerate(SK):
            for xx_, ch in enumerate(row):
                if ch != '.' and 0 <= j+yy_ < N and 0 <= i+xx_ < N: im[j+yy_, i+xx_] = (*((244,232,226) if ch == 'w' else (58,6,24)), 255)
    return im


COL = dict(matter=(224, 180, 150), tidal=(110, 206, 255), light=(255, 214, 96), living=(142, 232, 104), soul=(255, 112, 124), hole=(214, 160, 255))
DRAW = dict(matter=matter, tidal=tidal, light=light, living=living, soul=soul, hole=hole)
def frame(kind, step, f):
    """one frame of a singularity. It starts small; each step makes it larger, and adds a spark that circles it. From 3x on there is a ring as well"""
    size = (42, 46, 50, 54, 58, 62)[step]; im = new(); s = Image.fromarray(DRAW[kind](f).astype('uint8')).resize((size, size), Image.NEAREST); o = (N - size) // 2
    im[o:o + size, o:o + size] = np.asarray(s); t = f / F; c = C(*COL[kind]); clear = im[..., 3] == 0
    if step >= 3: put(im, (abs(R - .97) < .025 + .012 * (step - 3)) & clear & (np.sin(A * step - t * T) > -.35), c, .75 + .1 * (step - 3))
    for k in range(step):
        a = (k + t) / step * T; r = .93
        for q in range(5): dot(im, math.cos(a - q * .09) * r, math.sin(a - q * .09) * r, tuple(int(v) for v in np.clip(c * (1.1 - q * .17), 0, 255)), 3 if q < 2 else 2)
        dot(im, math.cos(a) * r, math.sin(a) * r, (255, 255, 255), 2)
    return im
def cosmic(f):
    """the last of them all: a black hole whose light has every colour, in three turning rings"""
    t = f / F; im = new(); hue = lambda h: np.stack([.5 + .5 * np.cos(T * (h + k / 3)) for k in range(3)], -1) * 215 + 40
    arm = (A * 2 + R * 9 - t * T) % T; put(im, (R < .99) & (R > .5) & (arm < 2.1), hue(A / T + R * .6 + t), .35 + .5 * (1 - R)[..., None][..., 0])
    for tilt, ang, sp in ((.26, .5, 1), (.26, -.55, -1), (.2, 1.57, 1)):
        q, a, v = disc(tilt, ang); m = (q > .74) & (q < .98) & ((v > 0) | (R > .46)); w = .5 + .5 * np.sin(a * 3 - t * T * sp); put(im, m, hue(a / T + sp * t), .6 + .55 * w); put(im, m & (abs(q - .86) < .04), C(255, 250, 240))
    halo = (R < .47) & (R > .37); put(im, halo, hue(A / T - t) * .5 + 128); put(im, (R < .43) & (R > .39), C(255, 255, 255)); put(im, R < .37, C(2, 0, 6))
    for tilt, ang, sp in ((.26, .5, 1), (.26, -.55, -1)):
        q, a, v = disc(tilt, ang); m = (q > .8) & (q < .92) & (v > 0) & (R < .4); put(im, m, hue(a / T + sp * t)); put(im, m & (abs(q - .86) < .03), C(255, 250, 240))
    return im
def strip(draw): return np.concatenate([draw(f) for f in range(F)])
