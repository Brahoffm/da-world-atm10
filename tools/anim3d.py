"""Da World title screen v1.5: the v3 spawn bobbing gently (the original sway, no spin), and the
3D visitors: the Hollow Merchant's visit and Nyx and Orion's jetpack flyby.

Writes
  menus_out/config/fancymenu/assets/daworld/domes.apng     the spawn, bobbing on a 6 s loop
  menus_out/config/fancymenu/assets/daworld/domes_glow.png its warm glow
  menus_out/config/fancymenu/assets/daworld/visitors.apng  480x270, shown at 960x540 GUI: a 60 s cycle with
                                                           the Merchant at 4 s and the bankers at 24 s
  previews/dwmenu/title_v15.gif                            preview of the whole screen (both visits)
"""
import contextlib, io, json, math, os, random, sys
sys.path.insert(0, os.path.expanduser(r"~/AppData/Local/Temp/claude/s/079786613245/scratchpad/pylib"))
sys.path.insert(0, ".")
from PIL import Image, ImageDraw, ImageFilter, ImageChops
import r3d

OUT = "menus_out/config/fancymenu/assets/daworld"
FPS = 15
VW, VH = 480, 270                      # visitors layer: half the 960x540 GUI, shown 2x (crisp, light on memory)
QUICK = "--quick" in sys.argv
os.makedirs(OUT, exist_ok=True); os.makedirs("previews/dwmenu", exist_ok=True)


def ease(t): t = max(0.0, min(1.0, t)); return t * t * (3 - 2 * t)
def lerp(a, b, k): return a + (b - a) * k
def lerp3(a, b, k): return tuple(lerp(x, y, k) for x, y in zip(a, b))


# ================= the spawn, bobbing =================
def make_domes():
    os.environ["DW_BLOCKS"] = "preview_blocks_v3.json"
    import render_spawnhub_colors as RC
    RC.C.update({k: tuple(v) for k, v in json.load(open("modded_colors.json")).items()})
    RC.C.update({"purple_stained_glass": (96, 52, 150), "ad_astra:glowing_desh_pillar": (236, 160, 70)})
    import rot_spawn_v3 as R
    still = R.render(math.radians(45), scale=3.6)
    still = still.crop(still.getbbox())
    glow, pad = R.glow_for([still])
    return still, glow, pad


# ================= the cast =================
NYX = r3d.Villager("personal_banker", r3d.jetpack((28, 34, 78, 255), (214, 170, 70, 255), (90, 230, 255, 255), (60, 64, 80, 255)))
ORI = r3d.Villager("faction_banker", r3d.jetpack((70, 74, 82, 255), (176, 130, 60, 255), (255, 170, 60, 255), (50, 50, 56, 255)))


def wink_eye(tex):
    """close his left eye (viewer's right) into a bright ^ : the eye texels are single pixels on the face"""
    p = tex.load()
    eyes = [(x, y) for y in range(8, 18) for x in range(12, 16) if p[x, y][3] and p[x, y][2] > 150 and p[x, y][2] >= p[x, y][0]]
    if not eyes: return
    ex = eyes[0][0]; ey = max(y for _, y in eyes)
    for x, y in eyes: p[x, y] = (8, 6, 14, 255)
    for x, y in ((ex - 1, ey), (ex, ey - 1), (ex + 1, ey)): p[x, y] = (240, 220, 255, 255)
MER = r3d.Villager("hollow_merchant")
MER_W = r3d.Villager("hollow_merchant", wink=wink_eye)

CAM = r3d.Cam(VW, VH, f=700, D=700)
SC = 1.55                                  # model texel -> world units


# ================= particles =================
class Puff:
    __slots__ = ("p", "v", "age", "life", "cols", "size", "drag", "grav")
    def __init__(s, p, v, life, cols, size, drag=0.9, grav=0.0):
        s.p, s.v, s.age, s.life, s.cols, s.size, s.drag, s.grav = list(p), list(v), 0.0, life, cols, size, drag, grav


def colour_at(cols, k):
    """cols: list of rgba stops over the puff's life"""
    k = min(0.999, k) * (len(cols) - 1); i = int(k); f = k - i
    return tuple(int(lerp(cols[i][j], cols[i + 1][j], f)) for j in range(4))


def step(puffs, dt):
    out = []
    for q in puffs:
        q.age += dt
        if q.age >= q.life: continue
        d = q.drag ** (dt * 15)
        q.v = [q.v[0] * d, q.v[1] * d + q.grav * dt, q.v[2] * d]
        q.p = [q.p[0] + q.v[0] * dt, q.p[1] + q.v[1] * dt, q.p[2] + q.v[2] * dt]
        out.append(q)
    return out


def sprites(puffs):
    out = []
    for q in puffs:
        k = q.age / q.life
        out.append((q.p, q.size * (1 - 0.5 * k), colour_at(q.cols, k)))
    return out


def draw_puffs(img, glow, puffs, glow_only=False):
    d = ImageDraw.Draw(img, "RGBA"); g = ImageDraw.Draw(glow, "RGBA")
    for q in sorted(puffs, key=lambda q: -q.p[2]):
        x, y, z = CAM.proj(q.p)
        k = q.age / q.life
        c = colour_at(q.cols, k)
        s = max(1, round(q.size * (1 - 0.5 * k) * CAM.f / z))
        x0, y0 = round(x - s / 2), round(y - s / 2)
        if not glow_only: d.rectangle([x0, y0, x0 + s - 1, y0 + s - 1], fill=c)
        if c[3] > 120 and sum(c[:3]) > 300:
            g.rectangle([x - s, y - s, x + s, y + s], fill=c[:3] + (int(c[3] * 0.7),))


JETS = {  # core -> plume -> fade, smoke ; sparks
    "nyx": ([(235, 255, 255, 255), (110, 225, 255, 255), (40, 120, 230, 200), (60, 70, 110, 0)], (150, 240, 255)),
    "ori": ([(255, 250, 200, 255), (255, 190, 70, 255), (230, 90, 30, 200), (70, 60, 60, 0)], (255, 200, 90)),
}


def exhaust(puffs, who, m, pos, vel, power, rnd):
    """two jets from the nozzles of the pack: m = the body's rotation, pos = where it is"""
    cols, spark = JETS[who]
    down = r3d.mv(m, (0, 1, 0)); back = r3d.mv(m, (0, 0, 1))
    for nz in r3d.NOZZLES:
        w = r3d.mv(m, nz); base = [pos[i] + SC * w[i] for i in range(3)]
        for _ in range(int(3 * power) + 1):
            sp = (55 + 40 * rnd.random()) * power
            v = [down[i] * sp + back[i] * sp * 0.06 - vel[i] * 0.25 + rnd.uniform(-7, 7) for i in range(3)]
            puffs.append(Puff(base, v, 0.35 + 0.35 * rnd.random() * power, cols, 2.6 + 1.6 * power, drag=0.82))
        if rnd.random() < 0.25 * power:
            v = [down[i] * 90 + rnd.uniform(-30, 30) for i in range(3)]
            puffs.append(Puff(base, v, 0.5, [spark + (255,), spark + (255,), spark + (0,)], 1.3, drag=0.9, grav=60))


def merchant_motes(puffs, pos, rnd):
    for _ in range(2):
        b = [pos[0] + rnd.uniform(-7, 7) * SC, pos[1] + 24 * SC, pos[2] + rnd.uniform(-3, 3)]
        puffs.append(Puff(b, [rnd.uniform(-4, 4), 26 + rnd.uniform(0, 14), 0], 1.1,
                          [(225, 190, 255, 255), (170, 110, 250, 200), (90, 40, 160, 0)], 1.6, drag=0.95))


# ================= the portal (the Merchant's exit, as in v1.4) =================
_src = open("anim_title.py", encoding="utf-8").read()
NS = {"math": math, "random": random, "Image": Image, "ImageDraw": ImageDraw}
exec(_src[_src.index("PL = (112"):_src.index("def merchant(t)")], NS)


def portal_at(img, cx, cy, op, spin, t):
    pim = NS["portal"](op, spin, t)
    if pim is None: return
    pim = pim.resize((pim.width // 2, pim.height // 2), Image.NEAREST)
    img.alpha_composite(pim, (int(cx - pim.width / 2), int(cy - pim.height / 2)))


def shock_at(img, cx, cy, k):
    big = Image.new("RGBA", (VW * 2, VH * 2), (0, 0, 0, 0)); NS["PX"], NS["PY"] = cx * 2, cy * 2
    NS["shockwave"](big, k); img.alpha_composite(big.resize((VW, VH), Image.NEAREST))


def sparkle(img, x, y, r, col):
    NS["sparkle"](ImageDraw.Draw(img, "RGBA"), int(x), int(y), int(r), col)


def aura(img, sprite_layer, col, strength):
    """a soft coloured glow around whatever is drawn on sprite_layer"""
    a = sprite_layer.split()[3].point(lambda v: 255 if v else 0)
    g = Image.new("RGBA", sprite_layer.size, (0, 0, 0, 0)); g.paste(col + (int(150 * strength),), (0, 0), a)
    img.alpha_composite(g.filter(ImageFilter.GaussianBlur(5)))


# ================= the Merchant's visit (12 s) =================
def merchant_frames():
    rnd = random.Random(5); puffs = []; frames = []; ghosts = []
    HOME = (-46, -42, 0)                       # world: screen x 194, between the buttons and the domes
    PORT = (HOME[0], HOME[1] + 8 * SC, 60)     # the portal opens behind his chest
    for f in range(int(11 * FPS)):
        t = 2 + f / FPS                        # his old timing: enters at 2 s
        img = Image.new("RGBA", (VW, VH), (0, 0, 0, 0)); glow = Image.new("RGBA", (VW, VH), (0, 0, 0, 0))
        bob = 3 * math.sin(t * 2.1)
        show, model, yaw, roll, pitch, pos, dark, head = True, MER, 0.0, 0.0, 0.0, HOME, 0.0, (0, 0)
        stretch, flash = (1, 1), 0.0
        if t < 5:                              # floats in from the right, over the domes, turning to face you
            k = ease((t - 2) / 3)
            pos = (lerp(300, HOME[0], k), HOME[1] - 30 * (1 - k) + 18 * math.sin(k * math.pi) + bob, lerp(120, 0, k))
            yaw = lerp(1.25, 0, ease((t - 3.2) / 1.8)); roll = 0.18 * math.sin(k * math.pi)
            head = (lerp(0.5, 0, k), 0)
        elif t < 8.1:
            pos = (HOME[0], HOME[1] + bob, 0)
            head = (0.35 * math.sin((t - 5) * 1.6) if t < 6.4 else -0.12, -0.12 if 6.4 < t < 7.5 else 0)
            if 6.5 < t < 7.4: model = MER_W; roll = -0.18 * math.sin((t - 6.5) / 0.9 * math.pi)
        elif t < 9.4:                          # warps into the void: squash, stretch into the centre, snap
            ctr = (PORT[0], PORT[1] - 7 * SC)            # where his middle ends up: the portal's eye
            if t < 8.5:                                  # gathers himself: a squash and a dip
                k = ease((t - 8.1) / 0.4); warp = (1 + 0.18 * k, 1 - 0.16 * k); mid = (HOME[0], HOME[1] + bob + 4 * k)
                flash = 0.25 * k
            else:                                        # pulled in: thin and tall, pulsing, sliding to the centre
                k = ease((t - 8.5) / 0.85); pulse = 0.5 + 0.5 * math.sin((t - 8.5) * 26)
                warp = (max(0.03, (1 - k) ** 1.6 * (0.9 + 0.2 * pulse)), max(0.04, (1 + 0.9 * k) * (1 - k ** 3)))
                mid = (lerp(HOME[0], ctr[0], k ** 1.4), lerp(HOME[1] + bob + 4, ctr[1], k ** 1.4))
                flash = 0.35 + 0.5 * k + 0.15 * pulse
            pos = (mid[0], mid[1] + 7 * SC * (1 - warp[1]), 0)          # stretch about his middle, not his neck
            stretch = warp
        else:
            show = False
        if 7.6 < t < 10.2:                     # the void opens behind him, spins, snaps shut
            op = ease((t - 7.6) / 0.5) if t < 8.1 else (1.0 if t < 9.5 else 1 - ease((t - 9.5) / 0.45))
            spin = (t - 7.6) * (2.2 + max(0, t - 9.3) * 9)
            img.alpha_composite(Image.new("RGBA", (VW, VH), (8, 0, 18, int(70 * op))))
            sx, sy, _ = CAM.proj(PORT)
            portal_at(img, sx, sy, op, spin, t)
            for i, (ox, oy, r) in enumerate(NS["STARS"]):
                st = 7.75 + i * 0.07
                if t < st: continue
                kk = min(1, (t - st) / 0.25); pull = ease((t - 9.45) / 0.45)
                rr = (r / 2) * (kk if t < 9.45 else 1 - pull) * (0.85 + 0.15 * math.sin(t * 9 + i))
                sparkle(img, sx + ox / 2 * (1 - pull), sy + oy / 2 * (1 - pull), rr, (250, 190, 60))
        if show:
            if t < 8.1: merchant_motes(puffs, pos, rnd)
            m = r3d.mm(r3d.rot(pitch, yaw, roll), ((stretch[0], 0, 0), (0, stretch[1], 0), (0, 0, stretch[0])))
            q = r3d.place(model.pose(head_yaw=head[0], head_pitch=head[1], legs=(0.12, -0.08)), pos, m, SC)
            layer = Image.new("RGBA", (VW, VH), (0, 0, 0, 0))
            r3d.draw(layer, CAM, q, sprites=sprites(puffs) if t < 8.1 else ())
            if flash:                          # violet light pulsing through him as he warps
                tint = Image.new("RGBA", layer.size, (215, 170, 255, 255))
                layer = Image.composite(Image.blend(layer, tint, min(0.9, flash)), layer, layer.split()[3])
            for g_, a_ in zip(ghosts[::-1], (0.45, 0.25, 0.12)):   # afterimages streaking into the portal
                gl_ = g_.copy(); gl_.putalpha(g_.split()[3].point(lambda v: int(v * a_))); img.alpha_composite(gl_)
            if t >= 8.5: ghosts.append(layer)
            ghosts[:] = ghosts[-3:]
            draw_puffs(img, glow, puffs, glow_only=True)
            aura(img, layer, (150, 92, 230), 1.0)
            img.alpha_composite(layer)
            if 6.5 < t < 7.6:                  # a sparkle beside the wink
                k = (t - 6.5) / 1.1; hx, hy, _ = CAM.proj((pos[0] + 6 * SC, pos[1] - 9 * SC, 0))
                sparkle(img, hx + 5, hy - 2, 2 + 5 * math.sin(k * math.pi), (250, 215, 120))
        else:
            if not ghosts == []:
                ghosts.clear(); sx_, sy_ = PORT[0], PORT[1] - 7 * SC
                for i in range(40):
                    a = rnd.uniform(0, 6.28); r = rnd.uniform(20, 60)
                    puffs.append(Puff((sx_ + math.cos(a) * r, sy_ + math.sin(a) * r * 0.55, 0), (-math.cos(a) * r * 3, -math.sin(a) * r * 1.6, 0),
                                      0.33, [(255, 240, 255, 255), (200, 140, 255, 255), (120, 60, 220, 0)], 1.6, drag=1.0))
            draw_puffs(img, glow, puffs)
        if 9.95 < t < 10.75: sx, sy, _ = CAM.proj(PORT); shock_at(img, sx, sy, (t - 9.95) / 0.8)
        if 9.95 < t < 10.4:
            sx, sy, _ = CAM.proj(PORT); sparkle(img, sx, sy, 8 * math.sin((t - 9.95) / 0.45 * math.pi), (255, 240, 200))
        puffs = step(puffs, 1 / FPS)
        frames.append(finish(img, glow))
    return frames


def finish(img, glow):
    """jet glow under everything, softly"""
    if glow.getbbox():
        out = Image.new("RGBA", img.size, (0, 0, 0, 0)); out.alpha_composite(glow.filter(ImageFilter.GaussianBlur(4)))
        out.alpha_composite(img); return out
    return img


# ================= Nyx and Orion's flyby (12 s) =================
def bankers_frames():
    rnd = random.Random(9); puffs = []; frames = []
    HN, HO = (70, -86, 40), (136, -82, 40)           # hover spots: in the sky above the island
    last = {}
    for f in range(int(12.5 * FPS)):
        s = f / FPS
        img = Image.new("RGBA", (VW, VH), (0, 0, 0, 0)); glow = Image.new("RGBA", (VW, VH), (0, 0, 0, 0))
        actors = []
        for who, model, H, lag, side in (("nyx", NYX, HN, 0.0, -1), ("ori", ORI, HO, 0.28, 1)):
            u = s - lag
            bob = 3 * math.sin(s * 2.4 + (0 if who == "nyx" else 1.7))
            pitch = yaw = roll = 0.0; head = (0, 0); wave = None; power = 0.95; legs = (0.25, 0.05)
            if u < 0: pos = None
            elif u < 2.6:                           # dive in from the upper right, sweeping round in front of the domes
                k = u / 2.6; ke = 1 - (1 - k) ** 2
                pos = (lerp(420, H[0] + 40, ke), lerp(-260, H[1] - 6, ke) + 70 * math.sin(k * math.pi), lerp(500, H[2], ke))
                pitch, yaw, roll = 1.0, math.pi / 2, 0.3 * math.sin(k * math.pi) * (1 if who == "nyx" else 0.7)
                power = 1.3; legs = (0.5, 0.35)
            elif u < 3.5:                           # brake: lean back, turn to face you
                k = ease((u - 2.6) / 0.9)
                pos = (lerp(H[0] + 40, H[0], k), H[1] - 6 * (1 - k) + bob * k, H[2])
                pitch, yaw = lerp(1.0, -0.35, k), lerp(math.pi / 2, 0, k); power = lerp(1.3, 1.0, k)
                legs = (lerp(0.5, 0.25, k), lerp(0.35, 0.05, k))
            elif u < 7.4:                           # hover: look at each other, wave, spin together
                v = u - 3.5
                pos = (H[0], H[1] + bob, H[2]); pitch = -0.08 + 0.05 * math.sin(s * 2.4)
                if v < 1.1: head = (side * 0.75 * ease(v / 0.5) * (1 - ease((v - 0.8) / 0.3)), 0.12 * ease(v / 0.5))
                if 1.2 < v < 2.5:
                    wave = 0.45 * math.sin((v - 1.2) * 9) if who == "nyx" else (0.35 * math.sin((v - 1.4) * 8) if v > 1.4 else None)
                if 2.7 < v < 3.7:                   # a synchronised barrel spin, rising a little
                    k = ease((v - 2.7) / 1.0); yaw = k * 2 * math.pi; pos = (H[0], H[1] + bob - 10 * math.sin(k * math.pi), H[2])
                    power = 1.4
            elif u < 8.2:                           # crouch and charge: jets flare
                k = ease((u - 7.4) / 0.8)
                pos = (H[0], H[1] + bob + 5 * k, H[2]); pitch = -0.08 - 0.25 * k; legs = (0.25 + 0.3 * k, 0.05 + 0.3 * k)
                power = 1.0 + 1.2 * k
            elif u < 10.6:                          # blast off together, up and away into the distance
                k = (u - 8.2) / 2.4; ka = k ** 1.7
                pos = (H[0] + side * 8 + 720 * ka, H[1] - 560 * ka, H[2] + 2600 * ka)
                tk = ease(k / 0.25)
                yaw, pitch = lerp(0, math.pi, tk), lerp(-0.33, 0.95, tk); power = 2.2; legs = (0.55, 0.45)
            else:
                pos = None
            if pos is None: continue
            m = r3d.rot(pitch, yaw, roll)
            vel = [(pos[i] - last[who][i]) * FPS if who in last else 0 for i in range(3)]; last[who] = pos
            exhaust(puffs, who, m, pos, vel, power, rnd)
            actors.append((pos, r3d.place(model.pose(head_yaw=head[0], head_pitch=head[1], legs=legs, wave=wave), pos, m, SC)))
        # puffs behind both actors, then the actors, then puffs in front
        draw_puffs(img, glow, puffs, glow_only=True)
        r3d.draw(img, CAM, [qq for a in actors for qq in a[1]], sprites=sprites(puffs))
        for who, col, lag in (("nyx", (120, 235, 255), 0.0), ("ori", (255, 190, 80), 0.28)):
            u = s - lag
            if 10.3 < u < 11.0:                     # a twinkle where each one vanishes
                k = (u - 10.3) / 0.7; p = (HN if who == "nyx" else HO)
                end = (p[0] + (-8 if who == "nyx" else 8) + 720, p[1] - 560, p[2] + 2600)
                sx, sy, _ = CAM.proj(end); sparkle(img, sx, sy, 6 * math.sin(k * math.pi), col)
        puffs = step(puffs, 1 / FPS)
        frames.append(finish(img, glow))
    return frames


# ================= save =================
def push(seq, img, ms):
    if seq and seq[-1][0].tobytes() == img.tobytes(): seq[-1][1] += ms
    else: seq.append([img, ms])


def save_apng(seq, path):
    imgs = [s[0] for s in seq]; acc = 0.0; durs = []
    for s_ in seq:
        acc += s_[1]; d_ = max(10, int(round(acc - sum(durs)))); durs.append(d_)
    imgs[0].save(path, format="PNG", save_all=True, append_images=imgs[1:], duration=durs, loop=0, disposal=0, blend=0)
    return len(imgs), os.path.getsize(path) // 1024


if __name__ == "__main__":
    import time; t0 = time.time()
    still, dglow, pad = make_domes(); print("domes", still.size, round(time.time() - t0), "s")
    mf = merchant_frames(); print("merchant", len(mf), round(time.time() - t0), "s")
    bf = bankers_frames(); print("bankers", len(bf), round(time.time() - t0), "s")

    # visitors.apng: 60 s cycle. Merchant from 4 s (his frames start at his 2 s mark), bankers from 24 s
    blank = Image.new("RGBA", (VW, VH), (0, 0, 0, 0)); step_ms = 1000 / FPS
    seq = [[blank, 4000]]
    for fr in mf: push(seq, fr, step_ms)
    push(seq, blank, 24000 - 4000 - len(mf) * step_ms)
    for fr in bf: push(seq, fr, step_ms)
    push(seq, blank, 60000 - 24000 - len(bf) * step_ms)
    print("visitors.apng", save_apng(seq, OUT + "/visitors.apng"))

    # domes.apng: the original gentle bob, 5 px over 6 s
    BOB = 5
    base = still.quantize(colors=220, method=Image.Quantize.FASTOCTREE).convert("RGBA")
    cw, ch = base.width, base.height + 2 * BOB
    dseq = []
    for i in range(120):
        o = int(round(BOB * math.sin(i / 20 * 2 * math.pi / 6)))
        im = Image.new("RGBA", (cw, ch), (0, 0, 0, 0)); im.alpha_composite(base, (0, BOB + o)); push(dseq, im, 50)
    print("domes.apng", save_apng(dseq, OUT + "/domes.apng"))
    dglow.save(OUT + "/domes_glow.png")
    json.dump({"domes": [cw, ch], "glow": [dglow.width, dglow.height, pad]}, open(OUT + "/_v15_sizes.json", "w"))

    # ---- preview: the whole screen at 960x540, both visits back to back ----
    with contextlib.redirect_stdout(io.StringIO()):
        import dw_menu_mock as M
    W, H = 960, 540
    sky = Image.open(OUT + "/sky.png").convert("RGBA").resize((W, H))
    ui = Image.new("RGBA", (1920, 1080), (0, 0, 0, 0))
    bottom = M.logo(ui, 150, 90, 12); bx, bw, bh, gap = 150, 520, 56, 14; y = bottom + 50
    M.button(ui, bx, y, bw, bh + 8, "Join Da World", "primary", k=3); y += bh + 56
    for lab in ("Singleplayer", "Multiplayer", "Mods", "Options"): M.button(ui, bx, y, bw, bh, lab); y += bh + gap
    half = (bw - gap * 2) // 3
    for i, lab in enumerate(("Player Pack", "Guide", "Quit")): M.button(ui, bx + i * (half + gap), y, half, bh, lab)
    M.text(ui, 20, 1080 - 34, "Da World Inc.  -  Player pack v1.5", (220, 220, 235))
    ui = ui.resize((W, H), Image.NEAREST)
    DW = 560; DH = round(still.height * DW / still.width)
    dome_s = still.resize((DW, DH), Image.NEAREST); gl = dglow.resize((round(dglow.width * DW / still.width), round(dglow.height * DW / still.width)))
    DX, DY = 400, 70; gp = round(pad * DW / still.width)
    rnd = random.Random(3)
    stars = [(rnd.randrange(W), rnd.randrange(int(H * 0.6)), rnd.choice((1, 1, 2)), rnd.random() * 6.28, rnd.uniform(0.6, 2.2)) for _ in range(200)]
    clip = [blank] * int(1 * FPS) + mf + [blank] * int(1.5 * FPS) + bf
    frames = []
    for i, v in enumerate(clip):
        t = i / FPS
        img = sky.copy(); d = ImageDraw.Draw(img, "RGBA")
        for (sx, sy, sz, ph, sp) in stars:
            d.rectangle([sx, sy, sx + sz - 1, sy + sz - 1], fill=(255, 255, 255, max(40, int(140 + 110 * math.sin(ph + t * sp)))))
        o = int(round(BOB * math.sin(t * 2 * math.pi / 6)))
        img.alpha_composite(gl, (DX - gp, DY - gp + o)); img.alpha_composite(dome_s, (DX, DY + o))
        img.alpha_composite(v.resize((W, H), Image.NEAREST))
        img.alpha_composite(ui)
        frames.append(img.convert("RGB"))
    if QUICK: frames = frames[::2]
    pal = frames[int(7 * FPS)].quantize(colors=255, method=Image.Quantize.MEDIANCUT)
    q = [fr.quantize(palette=pal, dither=Image.Dither.NONE) for fr in frames]
    q[0].save("previews/dwmenu/title_v15.gif", save_all=True, append_images=q[1:], duration=int(1000 / FPS), loop=0)
    for name, k in (("merchant", int(7.2 * FPS)), ("bankers_in", len(mf) + int(1.5 * FPS + 2.0 * FPS)),
                    ("bankers_hover", len(mf) + int(1.5 * FPS + 5.0 * FPS)), ("bankers_off", len(mf) + int(1.5 * FPS + 9.0 * FPS))):
        frames[min(k, len(frames) - 1)].save("previews/dwmenu/v15_%s.png" % name)
    print("preview", len(frames), "frames", os.path.getsize("previews/dwmenu/title_v15.gif") // 1024, "KB", round(time.time() - t0), "s")
