"""Rounder shapes out of boxes, for the bosses (Minecraft models can only use boxes).

  octo(bone, frm, to, ...)        an eight-sided prism (two crossed boxes) instead of a square one
  taper(bone, base, r0, r1, h)    stacked eight-sided slices narrowing from r0 to r1: tentacles, limbs, spines
  blob(bone, c, rx, ry, rz)       an egg of eight-sided slices: skulls, domes, bulges
  zblob(bone, c, ...)             the same, sliced along z (heads that point forward)
Every helper adds boxes through bone.box, so a scaled bone (SB) still scales them.
"""
import math

AX = {"x": 0, "y": 1, "z": 2}


def octo(bone, frm, to, col, axis="y", bevel=0.29, smooth=None, **kw):
    """an eight-sided prism along `axis`: a wide box and a tall box crossed, corners cut by `bevel` of the width.
    Big parts (or smooth=True) get a third box between them, which rounds the corners off further."""
    a = AX[axis]; u, v = [i for i in range(3) if i != a]
    frm, to = list(frm), list(to)
    if smooth is None: smooth = min(to[u] - frm[u], to[v] - frm[v]) >= 14
    if smooth:
        for bu_, bv_ in ((0.0, 0.36), (0.1, 0.1), (0.36, 0.0)):
            f, t = frm[:], to[:]
            du = (to[u] - frm[u]) * bu_; dv = (to[v] - frm[v]) * bv_
            f[u] += du; t[u] -= du; f[v] += dv; t[v] -= dv
            bone.box(tuple(f), tuple(t), col, **kw)
        return
    bu = (to[u] - frm[u]) * bevel; bv = (to[v] - frm[v]) * bevel
    f1, t1 = frm[:], to[:]; f1[v] += bv; t1[v] -= bv
    f2, t2 = frm[:], to[:]; f2[u] += bu; t2[u] -= bu
    bone.box(tuple(f1), tuple(t1), col, **kw)
    bone.box(tuple(f2), tuple(t2), col, **kw)


def taper(bone, base, r0, r1, h, col, steps=2, axis="y", ry=None, **kw):
    """slices narrowing from radius r0 at `base` to r1 at base + h along `axis` (ry: depth radius scale)"""
    a = AX[axis]; u, v = [i for i in range(3) if i != a]
    for k in range(steps):
        f = (k + 0.5) / steps
        r = r0 + (r1 - r0) * f
        rv = r * (ry if ry else 1)
        frm = list(base); to = list(base)
        frm[a] = base[a] + h * k / steps; to[a] = base[a] + h * (k + 1) / steps + (0.05 if k < steps - 1 else 0)
        frm[u] -= r; to[u] += r; frm[v] -= rv; to[v] += rv
        octo(bone, frm, to, col, axis=axis, **kw)


def blob(bone, c, rx, ry, rz, col, slices=6, axis="y", alt=None, p=2.0, **kw):
    """an ellipsoid of `slices` eight-sided slices along `axis` (alt: a second colour every other slice; p > 2 flattens it)"""
    a = AX[axis]; r3 = [rx, ry, rz]; u, v = [i for i in range(3) if i != a]
    for k in range(slices):
        y0 = -1 + 2 * k / slices; y1 = -1 + 2 * (k + 1) / slices
        ym = (y0 + y1) / 2
        s = max(0.0, 1 - abs(ym) ** p) ** (1 / p)
        if s < 0.15: s = 0.15
        frm = [0, 0, 0]; to = [0, 0, 0]
        frm[a] = c[a] + y0 * r3[a]; to[a] = c[a] + y1 * r3[a]
        frm[u] = c[u] - r3[u] * s; to[u] = c[u] + r3[u] * s
        frm[v] = c[v] - r3[v] * s; to[v] = c[v] + r3[v] * s
        octo(bone, frm, to, alt if (alt and k % 2) else col, axis=axis, **kw)


def zblob(bone, c, rx, ry, rz, col, slices=6, **kw): blob(bone, c, rx, ry, rz, col, slices, axis="z", **kw)
