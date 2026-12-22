"""Before / after renders of the bosses' detail pass (round_parts): previews/bosses/detail/."""
import math, os, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import merchant_mod_mock as mm
import unmade_mock as um
import devourer_echo_mock as de
from PIL import Image, ImageDraw
OUT = os.path.join(um.OUT, "detail"); os.makedirs(OUT, exist_ok=True)

def one_tentacle():
    um.CFG.clear()
    root = mm.Bone("root", (0, 0, 0)); um.SB.k = 1.0
    um.tentacle(root, "t", (0, 0, 0), (0, 0, 0), 14, 15, 2.6, 13, eye_at=10)
    root.kids[0].box((-15, -30, -15), (15, 0, 15), um.SKIN2, tex="cloth")
    return root
def tent_anim(name, t):
    if "_s" in name: return (-7 - 3 * math.sin(2 * math.pi * t + int(name.split("_s")[1]) * 0.5), 0, 0), (0, 0, 0)
    return (0, 0, 0), (0, 0, 0)

def shot(builder, an, view, t=0.3, label=""):
    if builder is one_tentacle: mm.ROOT = one_tentacle(); mm.anim = lambda n, t, w: tent_anim(n, t)
    elif builder is um.closeup or builder is um.slam_scene: um.use(builder)
    else: de.use(builder, view[5], an)
    yaw, pitch, sc, size, centre = view[:5]
    im = mm.render(t, yaw, pitch, sc, size, centre, particles=False, ground=False, frame=3, bgcol=um.BG)
    return um.label(im, label)

JOBS = {
    "unmade": (um.closeup, None, (20, 6, 3.0, (560, 640), (0, 160, -10), None)),
    "tentacle": (one_tentacle, None, (70, 4, 2.6, (560, 640), (0, 95, -20), None)),
    "devourer": (de.devourer_scene, de.d_anim, (30, 10, 6.0, (620, 480), (0, 4, 4), "head")),
    "echo": (de.echo_scene, de.e_anim, (30, 6, 7.5, (500, 620), (0, 28, 0), "closeup")),
}
only = [a for a in sys.argv[1:] if not a.startswith("--")]
if "--sleek" in sys.argv:
    # the Devourer redesign: the current model against the eel, close up and in the arena
    um.ROUND = True
    for kind, view in (("head", (30, 10, 6.0, (620, 480), (0, 4, 4))), ("head3q", (-40, 6, 3.6, (700, 480), (0, 0, 40))), ("breach", (0, 6, 0.55, (900, 480), (0, 160, 0)))):
        ims = []
        for sl in (False, True):
            de.use_sleek(sl)
            k = "head" if kind == "head3q" else kind
            de.use(de.devourer_scene, k, de.d_anim)
            yaw, pitch, sc, size, centre = view
            im = mm.render(0.42 if kind == "breach" else 0.3, yaw, pitch, sc, size, centre, particles=False, ground=False, frame=3, bgcol=um.BG)
            ims.append(um.label(im, "NOW" if not sl else "REDESIGN: sleek, all mouth"))
        S = Image.new("RGB", (ims[0].width * 2, ims[0].height), um.BG); S.paste(ims[0], (0, 0)); S.paste(ims[1], (ims[0].width, 0))
        S.save(os.path.join(OUT, f"devourer_sleek_{kind}.png")); print(kind, flush=True)
    de.use_sleek(True); de.use(de.devourer_scene, "head", de.d_anim)
    fr = [mm.render(f / 40, 20 + 50 * math.sin(f / 40 * 2 * math.pi), 8, 4.6, (640, 480), (0, 0, 30), particles=False, ground=False, frame=f, bgcol=um.BG) for f in range(40)]
    fr[0].save(os.path.join(OUT, "devourer_sleek.gif"), save_all=True, append_images=fr[1:], duration=90, loop=0)
    sys.exit()
for name, (b, an, view) in JOBS.items():
    if only and name not in only: continue
    ims = []
    for rnd in (False, True):
        um.ROUND = rnd
        ims.append(shot(b, an, view, label=("AFTER: rounder, tapered" if rnd else "BEFORE")))
    W = sum(i.width for i in ims); S = Image.new("RGB", (W, ims[0].height), um.BG)
    S.paste(ims[0], (0, 0)); S.paste(ims[1], (ims[0].width, 0))
    S.save(os.path.join(OUT, f"{name}_before_after.png")); print(name, "ok", flush=True)
    if "--gif" in sys.argv:
        um.ROUND = True
        if b is one_tentacle: mm.ROOT = one_tentacle(); mm.anim = lambda n, t, w: tent_anim(n, t)
        elif b is um.closeup or b is um.slam_scene: um.use(b)
        else: de.use(b, view[5], an)
        fr = []
        for f in range(36):
            t = f / 36; yaw, pitch, sc, size, centre = view[:5]
            fr.append(mm.render(t, yaw + 360 * t if name in ("unmade", "echo", "devourer") else yaw, pitch, sc, size, centre, particles=False, ground=False, frame=f, bgcol=um.BG))
        fr[0].save(os.path.join(OUT, f"{name}_after.gif"), save_all=True, append_images=fr[1:], duration=90, loop=0)
