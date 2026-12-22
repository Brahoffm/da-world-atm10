"""Design mocks for the three weekly Hollow bosses (Da World: Hollow Void mod), on the Merchant mock's renderer.

  The Unmade   - a hunched void titan rising out of a whirling column, ribcage open on a black-hole heart
  The Devourer - a void wyrm that swims the dark around the arena, its maw a black hole
  The Echo     - a reaper-knight duelist with a void scythe, trailed by its own afterimages

Outputs to previews/bosses/: <boss>_turntable.gif for each, and lineup.png (all three with a player for scale).
1 unit = 1 texel = 1/16 block, y up, faces -z.
"""
import math, os, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import merchant_mod_mock as mm
from merchant_mod_mock import Bone, np
from PIL import Image, ImageDraw

OUT = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "..", "previews", "bosses")
os.makedirs(OUT, exist_ok=True)

VOID = (6, 4, 12); OBS = (30, 24, 42); OBS2 = (44, 36, 60); CLOAK = (40, 30, 58); PURP = (120, 60, 200)
GLOW = (190, 120, 255); WHITE = (240, 225, 255); CORE = (2, 0, 4); BONE_C = (170, 160, 185); SILVER = (150, 150, 175)
PLAYER = (70, 90, 120)


class B(Bone):
    """a bone given in absolute coordinates (pivot and boxes): converted to the renderer's relative frames"""
    def __init__(self, name, at, parent=None, rest=(0, 0, 0)):
        self.at = np.array(at, float)
        super().__init__(name, self.at - (parent.at if parent is not None else 0), parent, rest)

    def b(self, frm, to, col, glow=False, tex="cloth", alpha=1.0):
        return self.box(np.array(frm, float) - self.at, np.array(to, float) - self.at, col, glow, tex, alpha)


def player(root, x, z=0):
    p = B("player", (x, 0, z), root)
    for frm, to in [((-4, 0, -2), (4, 24, 2)), ((-4, 24, -4), (4, 32, 4)), ((-8, 12, -2), (-4, 24, 2)), ((4, 12, -2), (8, 24, 2))]:
        p.b(np.array(frm) + (x, 0, z), np.array(to) + (x, 0, z), PLAYER)


# ======================= The Unmade =======================
def unmade(with_player=False):
    root = B("root", (0, 0, 0))
    body = B("u_body", (0, 0, 0), root)
    # the whirling column he rises out of: rings of shards turning opposite ways
    for i in range(5):
        y = 2 + i * 7; r = 15 - i * 1.6
        ring = B(f"u_ring{i}", (0, y, 0), body)
        for k in range(9):
            a = k / 9 * 2 * math.pi
            cx, cz = math.cos(a) * r, math.sin(a) * r
            s = 2.4 - i * 0.2
            ring.b((cx - s, y - 2, cz - s), (cx + s, y + 2 + (k % 3), cz + s), OBS if k % 2 else VOID, tex="void" if k % 2 == 0 else "metal")
            if k % 3 == 0: ring.b((cx - 0.6, y + 2, cz - 0.6), (cx + 0.6, y + 3.4 + (k % 3), cz + 0.6), GLOW, glow=True)
    body.b((-6, 0, -6), (6, 36, 6), VOID, tex="void")                    # the column's dark heart
    # torso: an open ribcage over a black hole
    t = B("u_torso", (0, 36, 0), body)
    t.b((-12, 34, -2), (12, 64, 8), OBS2, tex="metal")                  # back plate
    t.b((-3, 36, -6), (3, 64, 6), OBS, tex="metal")                     # spine
    for j in range(5):                                                  # ribs curving round the front
        y = 40 + j * 4.6
        for s in (-1, 1):
            t.b((s * 3 if s > 0 else -12 + j * 0.6, y, -8), (12 - j * 0.6 if s > 0 else -3, y + 1.8, -6.4), BONE_C, tex="metal")
            t.b((s * 11.5 - 0.9 if s > 0 else -12, y, -7), (s * 11.5 + 0.9 if s > 0 else -10.2, y + 1.8, 0), BONE_C, tex="metal")
    core = B("u_core", (0, 50, -1), t)
    core.b((-4, 46, -5), (4, 54, 3), CORE, tex="core")
    for k in range(12):                                                 # the accretion ring, tilted
        a = k / 12 * 2 * math.pi
        x, y = math.cos(a) * 6.5, math.sin(a) * 6.5
        core.b((x - 0.8, 50 + y - 0.8, -1.8), (x + 0.8, 50 + y + 0.8, 0.2), WHITE if k % 3 == 0 else GLOW, glow=True)
    # pauldrons: cracked obsidian with glowing seams
    for s in (-1, 1):
        sh = B(f"u_shoulder_{'l' if s < 0 else 'r'}", (s * 15, 62, 2), t)
        sh.b((s * 11 - (9 if s > 0 else 0) + (0 if s > 0 else -9) + (9 if s > 0 else 0), 58, -6), (s * 11 + (9 if s > 0 else 0), 68, 9), OBS, tex="metal") if False else None
        x0, x1 = (11, 22) if s > 0 else (-22, -11)
        sh.b((x0, 58, -6), (x1, 67, 9), OBS, tex="metal")
        sh.b((x0 + 1, 67, -5), (x1 - 1, 69, 8), OBS2, tex="metal")
        sh.b((x0 + 3, 62, -6.6), (x0 + 4, 67, -6), GLOW, glow=True)
        for k in range(3):                                              # spikes
            sx = x0 + 2 + k * 3.5
            sh.b((sx, 69, 0), (sx + 1.6, 74 + k * 2 * (1 if s > 0 else 1), 1.6), OBS2, tex="metal")
        # long arms reaching nearly to the ground
        arm = B(f"u_arm_{'l' if s < 0 else 'r'}", (s * 17, 60, 2), sh)
        ax0, ax1 = (s * 17 - 4, s * 17 + 4) if True else (0, 0)
        arm.b((min(ax0, ax1), 38, -2), (max(ax0, ax1), 60, 6), CLOAK)
        fore = B(f"u_fore_{'l' if s < 0 else 'r'}", (s * 17, 38, 2), arm)
        fore.b((min(ax0, ax1) + 0.5, 18, -1.5), (max(ax0, ax1) - 0.5, 38, 5.5), VOID, tex="void")
        for k in range(4):                                              # gold-less: glowing cracks down the forearm
            fore.b((s * 17 - 0.5, 20 + k * 5, -2), (s * 17 + 0.5, 23 + k * 5, -1.4), GLOW, glow=True)
        for k in range(5):                                              # a hand of tendrils
            a = (k - 2) * 0.55
            tb = B(f"u_tend{'l' if s < 0 else 'r'}{k}", (s * 17 + math.sin(a) * 3, 18, 2 - math.cos(a) * 3), fore)
            px, pz = tb.at[0], tb.at[2]
            prev = tb
            for seg in range(4):
                y1 = 18 - seg * 4.5
                sz = 1.6 - seg * 0.3
                sb = B(f"u_tseg{'l' if s < 0 else 'r'}{k}{seg}", (px, y1, pz), prev)
                sb.b((px - sz, y1 - 4.8, pz - sz), (px + sz, y1, pz + sz), VOID if seg < 3 else GLOW, glow=seg == 3, tex="void")
                prev = sb
    # head: a deep hood with three eyes, under a crown of floating shards
    h = B("u_head", (0, 66, -2), t)
    h.b((-8, 64, -10), (8, 80, 6), CLOAK)
    h.b((-6, 66, -10.6), (6, 77, -9.4), VOID, tex="void")
    for x in (-3.5, 2):
        h.b((x, 70, -10.9), (x + 1.5, 71.4, -10.4), GLOW, glow=True)
    h.b((-0.6, 72.5, -10.9), (0.6, 75.5, -10.4), WHITE, glow=True)    # the third eye, a slit
    h.b((-6, 80, -8), (6, 83, 4), CLOAK)
    crown = B("u_crown", (0, 92, -2), h)
    for k in range(7):
        a = k / 7 * 2 * math.pi
        cx, cz = math.cos(a) * 11, -2 + math.sin(a) * 11
        hgt = 7 + 4 * (k % 2)
        sb = B(f"u_shard{k}", (cx, 88, cz), crown)
        sb.b((cx - 1.2, 86, cz - 1.2), (cx + 1.2, 86 + hgt, cz + 1.2), OBS2, tex="metal")
        sb.b((cx - 0.6, 86 + hgt, cz - 0.6), (cx + 0.6, 88 + hgt, cz + 0.6), GLOW, glow=True)
    if with_player: player(root, -40)
    return root


def unmade_anim(name, t):
    w = 2 * math.pi * t
    if name.startswith("u_ring"):
        i = int(name[6:]); return (0, (1 if i % 2 else -1) * 360 * t * (1 + i * 0.3), 0), (0, 0, 0)
    if name == "u_torso": return (6 + 3 * math.sin(w), 0, 2 * math.sin(w)), (0, 1.5 * math.sin(w), 0)
    if name == "u_core": return (0, 0, 360 * t * 2), (0, 0, 0)
    if name == "u_head": return (4 * math.sin(w + 1), 10 * math.sin(w), 0), (0, 0, 0)
    if name == "u_crown": return (0, -360 * t, 0), (0, 1.2 * math.sin(w * 2), 0)
    if name.startswith("u_shard"):
        k = int(name[7:]); return (0, 0, 0), (0, 1.5 * math.sin(w * 2 + k), 0)
    if name.startswith("u_arm"):
        s = 1 if name[-1] == "r" else -1; return (-8 + 10 * math.sin(w + (0 if s > 0 else 2)), 0, s * 6), (0, 0, 0)
    if name.startswith("u_fore"):
        s = 1 if name[-1] == "r" else -1; return (-15 + 8 * math.sin(w + 0.7), 0, 0), (0, 0, 0)
    if name.startswith("u_tend"):
        k = int(name[-1]); return (10 * math.sin(w * 2 + k), 0, 18 * math.sin(w + k * 1.3)), (0, 0, 0)
    if name.startswith("u_tseg"):
        k, seg = int(name[-2]), int(name[-1]); return (14 * math.sin(w * 2 + k + seg), 0, 12 * math.sin(w * 2 + k * 2 + seg * 0.8)), (0, 0, 0)
    return (0, 0, 0), (0, 0, 0)


# ======================= The Devourer =======================
NSEG = 16
def devourer(with_player=False):
    root = B("root", (0, 0, 0))
    for i in range(NSEG):
        seg = B(f"d_seg{i}", (0, 0, 0), root)
        s = 9 - i * 0.42 if i else 12                                  # half-size, thinning to the tail
        if i == 0:                                                      # the head: a wedge with a black-hole maw
            seg.b((-11, -8, -14), (11, 9, 10), OBS, tex="metal")
            seg.b((-8, 9, -12), (8, 12, 8), OBS2, tex="metal")
            seg.b((-12.5, -9.6, -16), (12.5, -7, 6), OBS2, tex="metal")   # lower jaw rim
            seg.b((-7, -6, -14.8), (7, 6, -13.6), CORE, tex="core")        # the maw
            for k in range(16):
                a = k / 16 * 2 * math.pi
                x, y = math.cos(a) * 8.6, math.sin(a) * 7.6
                seg.b((x - 0.9, y - 0.9, -15.4), (x + 0.9, y + 0.9, -14.2), WHITE if k % 4 == 0 else GLOW, glow=True)
            for k in range(8):                                          # teeth: shards ringing the maw
                a = k / 8 * 2 * math.pi + 0.2
                x, y = math.cos(a) * 10.5, math.sin(a) * 9
                seg.b((x - 0.8, y - 0.8, -18), (x + 0.8, y + 0.8, -14), BONE_C, tex="metal")
            for x in (-9, 7):                                           # four eyes on the brow
                seg.b((x, 6, -14.4), (x + 2, 7.4, -13.8), GLOW, glow=True)
                seg.b((x + (1 if x < 0 else -1) * 0.5, 2.5, -14.4), (x + 1.5 + (1 if x < 0 else -1) * 0.5, 3.6, -13.8), GLOW, glow=True)
            for k in range(5):                                          # swept-back horns
                seg.b((-10 + k * 4.6, 11, 0 + k % 2 * 2), (-8.6 + k * 4.6, 16 + (k % 2) * 4, 10 + k % 2 * 2), OBS2, tex="metal")
        else:
            seg.b((-s, -s * 0.85, -6), (s, s * 0.85, 6), OBS if i % 2 else OBS2, tex="metal")
            seg.b((-s * 0.7, -s * 0.85 - 0.6, -5), (s * 0.7, -s * 0.85, 5), VOID, tex="void")   # belly
            seg.b((-s - 0.5, -0.6, -6.5), (s + 0.5, 0.6, -5.5), GLOW, glow=True)                 # glowing seam
            if i % 2:                                                   # dorsal fins
                seg.b((-0.8, s * 0.85, -3), (0.8, s * 0.85 + 4 + (8 - i * 0.4), 3), OBS2, tex="metal")
                seg.b((-0.5, s * 0.85 + 4 + (8 - i * 0.4), -1), (0.5, s * 0.85 + 6 + (8 - i * 0.4), 1), GLOW, glow=True)
            if i in (3, 4):                                             # small vestigial claws
                for sx in (-1, 1):
                    seg.b((sx * s - (2 if sx > 0 else 0) + (0 if sx > 0 else -2) + (2 if sx > 0 else 0) - (0 if sx > 0 else 0), -s, -2) if False else (sx * s if sx > 0 else -s - 2, -s - 4, -2),
                          (sx * s + 2 if sx > 0 else -s, -s * 0.4, 2), BONE_C, tex="metal")
    if with_player: player(root, -60, 10)
    return root


def devourer_path(u, t):
    """point on its body at arc length u (texels) behind the head; it swims a figure that rises and dives"""
    w = 2 * math.pi * t
    s = u / 26.0
    x = 34 * math.sin(s * 0.9 - w) - 10 * math.sin(w)
    y = 46 + 18 * math.sin(s * 0.7 - w + 1.2)
    z = -40 + u * 0.95
    return np.array([x, y, z])


def devourer_anim(name, t):
    if name.startswith("d_seg"):
        i = int(name[5:]); u = 0 if i == 0 else 14 + (i - 1) * 11.5
        p, q = devourer_path(u, t), devourer_path(u + 4, t)
        d = q - p; d /= np.linalg.norm(d)                               # its body runs +z behind the head
        yaw = math.degrees(math.atan2(d[0], d[2]))
        pitch = -math.degrees(math.asin(max(-1, min(1, d[1]))))
        return (pitch, yaw, 0), tuple(p)
    return (0, 0, 0), (0, 0, 0)


# ======================= The Echo =======================
ECHO_GHOSTS = [(0, 1.0), (1, 0.35), (2, 0.2)]
def echo_knight(root, tag, alpha, with_scythe=True):
    k = B(f"e{tag}_body", (0, 0, 0), root)
    for s in (-1, 1):                                                   # legs: armoured greaves under tatters
        lg = B(f"e{tag}_leg_{'l' if s < 0 else 'r'}", (s * 2.6, 18, 0), k)
        lg.b((s * 2.6 - 2.3, 0, -2.3), (s * 2.6 + 2.3, 18, 2.3), OBS, tex="metal", alpha=alpha)
        lg.b((s * 2.6 - 2.5, 8, -2.6), (s * 2.6 + 2.5, 11, 2.0), SILVER, tex="metal", alpha=alpha)
    k.b((-5, 18, -3), (5, 34, 3), OBS2, tex="metal", alpha=alpha)        # cuirass
    k.b((-1, 22, -3.4), (1, 32, -3), GLOW, glow=True, alpha=alpha)      # a glowing rift down the chest
    k.b((-5.4, 16, -3.4), (5.4, 21, 3.4), CLOAK, alpha=alpha)            # tasset skirt
    for i in range(5):                                                  # tattered cape
        x = -5 + i * 2.2
        k.b((x, 6 + (i % 2) * 4 + (i == 2) * -3, 3), (x + 2.0, 34, 4.2), CLOAK if i % 2 else VOID, tex="void" if i % 2 == 0 else "cloth", alpha=alpha)
    for s in (-1, 1):                                                   # pauldrons, crescent-shaped
        k.b((s * 5 - (3 if s < 0 else 0) + (0 if s < 0 else 0), 31, -3.5) if s < 0 else (5, 31, -3.5), (-5, 35, 3.5) if s < 0 else (8, 35, 3.5), SILVER, tex="metal", alpha=alpha)
    h = B(f"e{tag}_head", (0, 34, 0), k)
    h.b((-3.5, 34, -3.5), (3.5, 42, 3.5), OBS, tex="metal", alpha=alpha)   # helm
    h.b((-3, 37, -3.9), (3, 38.4, -3.5), GLOW, glow=True, alpha=alpha)     # visor slit
    for s in (-1, 1):                                                   # crescent horns sweeping up
        h.b((s * 3.5 - (1.4 if s > 0 else 0) + (1.4 if s > 0 else 0) if False else (3.5 if s > 0 else -5), 40, -1), (5 if s > 0 else -3.5, 42, 1), SILVER, tex="metal", alpha=alpha)
        h.b((5 if s > 0 else -6.4, 42, -1), (6.4 if s > 0 else -5, 48, 1), SILVER, tex="metal", alpha=alpha)
        h.b((5.2 if s > 0 else -6.2, 48, -0.6), (6.2 if s > 0 else -5.2, 50, 0.6), GLOW, glow=True, alpha=alpha)
    for s in (-1, 1):
        arm = B(f"e{tag}_arm_{'l' if s < 0 else 'r'}", (s * 6.5, 32, 0), k)
        arm.b((s * 6.5 - 1.8, 20, -1.8), (s * 6.5 + 1.8, 33, 1.8), OBS, tex="metal", alpha=alpha)
        arm.b((s * 6.5 - 2.1, 20, -2.1), (s * 6.5 + 2.1, 24, 2.1), SILVER, tex="metal", alpha=alpha)
        if s > 0 and with_scythe:                                       # the scythe: a long haft and an energy blade
            sc = B(f"e{tag}_scythe", (6.5, 21, -1), arm)
            sc.b((5.8, -4, -1.7), (7.2, 44, -0.3), (34, 26, 30), tex="wood", alpha=alpha)
            sc.b((5.2, 42, -2.4), (7.8, 46, 0.4), OBS2, tex="metal", alpha=alpha)
            sc.b((5.5, 43, -2.6), (7.5, 45, -2.2), CORE, tex="core", alpha=alpha)
            for j in range(10):                                         # the blade, sweeping forward and down
                a = j / 9
                bx = 7.6 + a * 22; by = 45 - a * a * 12
                hh = 2.6 * (1 - a) + 0.6
                sc.b((bx, by - hh, -1.6), (bx + 2.6, by + hh * 0.6, -0.6), WHITE if j % 3 == 0 else GLOW, glow=True, alpha=alpha)
    return k


def echo(with_player=False):
    root = B("root", (0, 0, 0))
    for i, al in ECHO_GHOSTS:
        g = B(f"g{i}", (0, 0, 0), root)
        echo_knight(g, i, al, with_scythe=True)
    if with_player: player(root, -26)
    return root


def echo_anim(name, t):
    w = 2 * math.pi * t
    if name in ("g1", "g2"):                                           # afterimages trail behind on its dash
        i = int(name[1]); lag = i * 0.06
        x = 26 * math.sin(w - lag * 6); z = -8 * math.cos(w - lag * 6)
        return (0, 30 * math.cos(w - lag * 6), 0), (x, 1.5, z + i * 3)
    if name == "g0":
        return (0, 30 * math.cos(w), 0), (26 * math.sin(w), 1.5 + 1.2 * math.sin(w * 2), -8 * math.cos(w))
    if name.endswith("_arm_r"): return (-60 + 50 * math.sin(w * 2), 0, -20 + 10 * math.sin(w * 2)), (0, 0, 0)
    if name.endswith("_arm_l"): return (-20 + 10 * math.sin(w * 2 + 1), 0, 10), (0, 0, 0)
    if name.endswith("_leg_l"): return (25 * math.sin(w * 2), 0, 0), (0, 0, 0)
    if name.endswith("_leg_r"): return (-25 * math.sin(w * 2), 0, 0), (0, 0, 0)
    if name.endswith("_scythe"): return (40, 0, 0), (0, 0, 0)
    if name.endswith("_head"): return (5 * math.sin(w * 2), 0, 0), (0, 0, 0)
    if name.endswith("_body"): return (8, 0, 0), (0, 0, 0)
    return (0, 0, 0), (0, 0, 0)


BOSSES = {
    "unmade":   (unmade, unmade_anim, "The Unmade - a void titan risen from a whirling column", (0, 46, 0), 3.4, 12),
    "devourer": (devourer, devourer_anim, "The Devourer - a void wyrm swimming the dark around the arena", (0, 46, 40), 2.1, 22),
    "echo":     (echo, echo_anim, "The Echo - reaper-knight duelist, trailed by its afterimages", (0, 26, 0), 4.6, 8),
}


def use(boss, with_player=False):
    build, an, *_ = BOSSES[boss]
    mm.ROOT = build(with_player)
    mm.anim = lambda name, t, wink_on: an(name, t)


if __name__ == "__main__":
    quick = "--quick" in sys.argv
    n = 10 if quick else 36
    for boss, (_, _, label, centre, scale, pitch) in BOSSES.items():
        if boss == "unmade": continue                       # replaced by the tentacle Unmade (unmade_mock.py)
        use(boss)
        frames = []
        for f in range(n):
            t = f / n
            yaw = 25 + 360 * t if boss != "devourer" else 35 + 40 * math.sin(2 * math.pi * t)
            im = mm.render(t, yaw, pitch, scale, (460, 460), centre, particles=False, ground=boss != "devourer", frame=f, bgcol=(10, 7, 18))
            ImageDraw.Draw(im).text((10, 8), label, fill=mm.LBL)
            frames.append(im)
        frames[0].save(os.path.join(OUT, boss + "_turntable.gif"), save_all=True, append_images=frames[1:], duration=90, loop=0)
        frames[n // 4].save(os.path.join(OUT, boss + "_still.png"))
        print(boss, "ok")
    # lineup with a player for scale (the player is the blue-grey figure)
    sheet = Image.new("RGB", (920, 520), (10, 7, 18)); d = ImageDraw.Draw(sheet)
    for i, (boss, (cx, sc, py, tt)) in enumerate([("devourer", ((-20, 46, -10), 2.4, 18, 0.2)), ("echo", ((-10, 24, -4), 5.4, 6, 0.0))]):
        use(boss, with_player=True)
        im = mm.render(tt, 20, py, sc, (460, 480), cx, particles=False, ground=boss != "devourer", frame=2, bgcol=(10, 7, 18))
        sheet.paste(im, (i * 460, 36)); d.text((i * 460 + 12, 12), BOSSES[boss][2].split(" - ")[0] + "  (blue figure = a player)", fill=mm.LBL)
    sheet.save(os.path.join(OUT, "lineup.png"))
    print("lineup ok")
