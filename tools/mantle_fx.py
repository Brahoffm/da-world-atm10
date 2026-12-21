"""The Void Mantle v3, in blocks around a player at the origin facing +z (x = the player's left, y up).
Same maths as mantlePoints() in dw_hollow_merchant.js.
  grow  0..1  unfurls the tendrils and collapses the crown into place (first 1.5 s after putting it on)
  run   0..1  sprinting: the tendrils stream back and flatten
  sneak bool  crouching: everything sits lower and folds in"""
import math

BLACK = (0.02, 0.0, 0.04)
DEEP = (0.10, 0.02, 0.20)
VIOLET = (0.62, 0.22, 0.95)
HOT = (1.0, 0.85, 1.0)
RIM = (0.80, 0.40, 1.0)

# side, root x, root y, rise, droop, reach (out), back, phase
TENDRILS = [(1, 0.07, 1.46, 1.00, 0.90, 1.20, 0.80, 0.0), (-1, 0.07, 1.46, 1.00, 0.90, 1.20, 0.80, 2.1),
            (1, 0.11, 1.30, 0.45, 0.85, 1.00, 1.10, 4.0), (-1, 0.11, 1.30, 0.45, 0.85, 1.00, 1.10, 0.9),
            (1, 0.13, 1.12, 0.05, 1.00, 0.70, 0.95, 3.0), (-1, 0.13, 1.12, 0.05, 1.00, 0.70, 0.95, 5.2)]
SEG = 16
CY = 2.45
TILT = 0.35


def tpoint(k, u, t, run=0.0, sneak=False):
    """a point u (0 root .. 1 tip) along tendril k"""
    side, rx, ry, rise, droop, reach, back, ph = TENDRILS[k]
    reach *= 1 - 0.55 * run; back *= 1 + 1.1 * run; rise *= 1 - 0.7 * run; droop *= 1 - 0.5 * run
    if sneak: reach *= 0.75; rise *= 0.6
    sp = 0.15 + 0.12 * run
    w = math.sin(sp * t - 3.4 * u + ph) * (0.20 + 0.10 * run) * u
    curl = max(0.0, u - 0.7) / 0.3 * (1 - run)
    x = side * (rx + reach * u - 0.25 * curl * curl) + side * 0.30 * w * u
    y = ry + rise * u - droop * u * u + w + 0.22 * curl * curl
    z = -(0.17 + back * u) + 0.10 * math.cos(0.10 * t + ph + 2.2 * u) * u
    if sneak: y -= 0.3; z -= 0.12
    return x, y, z


def tendril(k, t, grow=1.0, run=0.0, sneak=False):
    out = []
    n = max(1, round(SEG * grow))
    for i in range(1, n + 1):
        u = i / SEG
        x, y, z = tpoint(k, u, t, run, sneak)
        s = 1.5 - 1.0 * u
        kind = 'tip' if i == n else ('glow' if i >= n - 2 else 'dust')
        out.append((x, y, z, kind, s))
        if u < 0.45:
            out.append((x + TENDRILS[k][0] * 0.06, y - 0.07, z + 0.04, 'deep', s * 0.9))
    # an energy pulse runs from the back to the tip every 2.5 s, each tendril in turn
    pu = ((t / 50.0 + k * 0.29) % 1.6)
    if pu <= grow:
        for d, kind, s in ((0.0, 'pulse', 1.1), (-0.05, 'glow', 0.9), (-0.10, 'glow', 0.6)):
            if 0 < pu + d <= 1:
                x, y, z = tpoint(k, pu + d, t, run, sneak); out.append((x, y, z, kind, s))
    return out


def crown(t, grow=1.0, sneak=False):
    cy = CY - (0.3 if sneak else 0)
    big = 1 + 2.5 * (1 - grow) ** 2                     # the rings fall inward as it forms
    out = [(0, cy + 0.04, 0, 'core', 3.6 * max(0.2, grow))]
    for j in range(6):
        a = 2 * math.pi * j / 6 + 0.3 * t
        out.append((0.11 * math.cos(a), cy + 0.066 * math.sin(a), 0.11 * math.sin(a), 'core', 1.8 * max(0.2, grow)))
    def disc(n, r, spin, kind, s):
        for j in range(n):
            a = 2 * math.pi * j / n + spin * t
            x, z = r * big * math.cos(a), r * big * math.sin(a)
            out.append((x, cy + z * math.sin(TILT) * 0.5, z * math.cos(TILT), kind, s))
    disc(16, 0.25, 0.30, 'hot', 0.70)
    disc(22, 0.40, 0.14, 'rim', 0.80)
    if grow >= 1:
        for j in range(7):
            a = 2 * math.pi * j / 7 - 0.04 * t
            for h, rr, s in ((0.09, 0.42, 1.0), (0.19, 0.43, 0.8), (0.29, 0.44, 0.6)):
                out.append((rr * math.cos(a), cy + h, rr * math.sin(a), 'deep' if h < 0.25 else 'glow', s))
        ph = t % 60                                           # a thin jet flickers up out of the hole
        if ph < 14:
            for h in range(1, 7):
                out.append((0, cy + 0.08 + 0.09 * h + 0.02 * ph, 0, 'hot' if h < 3 else 'pulse', 0.55 - 0.05 * h))
    return out


def points(t, grow=1.0, run=0.0, sneak=False):
    out = []
    for k in range(len(TENDRILS)):
        if run > 0.2 or (k + t) % 2 == 0: out += tendril(k, t, grow, run, sneak)   # moving: every tick, so it keeps up
    if run > 0.2 or t % 2 == 0: out += crown(t, grow, sneak)
    return out
