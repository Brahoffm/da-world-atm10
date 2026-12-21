import json, math, sys, time
import tex3d as T
import make_hollow_rift as M
v, cells = M.ledge()
isl = json.load(open('preview_blocks_v3.json'))['vox']
vox = {}
for x, y, z, b in isl:
    if math.hypot(x + 66, z - 34) < 60 and y > -45: vox[(x, y, z)] = b
for k, b in v.items():
    if b == "air": vox.pop(k, None)
    else: vox[k] = b
GATE = (M.LEDGE_GATE_X + 3 + 0.5, 0 + 4.4 + 0.5 + 0.5, M.LEDGE[1] + 0.5)
if __name__ == "__main__":
    W = int(sys.argv[1]) if len(sys.argv) > 1 else 640
    t = time.time()
    cam = T.Cam((-59.5, 1.62, 34.5), look_at=GATE, W=W, H=W * 9 // 16, ss=2)
    T.render(vox, cam, out='previews/rift/game_test.png')
    print('ok', round(time.time() - t, 1), 's')


def gate_scene(views, frames_view=None, nframes=0, W=1280):
    import rift_fx as FX
    spr = [T.texture('minecraft:particle/generic_%d' % i) for i in range(8)]
    PX = M.LEDGE_GATE_X + 3 + 0.5
    sim = FX.Sim(PX, GATE[1], GATE[2])
    t = 0
    for _ in range(60): sim.tick(t); t += 1                        # warm up so the swirl is full
    camx = [None]
    def parts():                                                   # particles on the far side of the opaque disc are hidden
        return [(p, s, c, spr[i]) for p, s, c, i in sim.sprites()
                if camx[0] is None or (p[0] - PX) * (camx[0] - PX) > 0 or math.hypot(p[1] - GATE[1], p[2] - GATE[2]) > 4.2]
    # the void surface: one block_display of black concrete per row of the opening, 1/16 block thick
    rows = {}
    for x, y, z in cells: rows.setdefault(y, []).append(z)
    boxes = [(PX - 0.03, y, min(zs), 0.06, 1.0, max(zs) - min(zs) + 1, 'black_concrete') for y, zs in rows.items()]
    for name, pos, look in views:
        cam = T.Cam(pos, look_at=look, W=W, H=W * 9 // 16, ss=2); camx[0] = pos[0]
        T.render(vox, cam, parts(), out='previews/rift/' + name, boxes=boxes); print(name)
    if frames_view:
        from PIL import Image
        name, pos, look, w = frames_view
        cam = T.Cam(pos, look_at=look, W=w, H=w * 9 // 16, ss=2); camx[0] = pos[0]
        frames = []
        for f in range(nframes):
            sim.tick(t); t += 1
            frames.append(T.render(vox, cam, parts(), boxes=boxes).quantize(colors=200, method=Image.Quantize.MEDIANCUT))
        frames[0].save('previews/rift/' + name, save_all=True, append_images=frames[1:], duration=50, loop=0); print(name)
