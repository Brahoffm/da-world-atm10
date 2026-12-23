"""The Leviathan as real blocks: writes src/main/resources/leviathan.json. One cell is one block; it faces north, y 0 is the first block above the water, x and z are counted from the middle of the deck.
usage: python giant_plan.py   (stage5.py runs it too).   python giant_plan.py preview.png draws it"""
import base64, json, math, sys
CX, CZ = 0, -16                                                                                # where the controller stands
CELL, STAGE, FOOT, JIB = {}, {}, [], []; NOW = 1
UNDER = {}                                                                                     # base blocks that a room stands in for: they come back when it goes
ROOMS = {n: 5 + k for k, n in enumerate(('pump', 'engine', 'switch', 'drill', 'workshop', 'bunk', 'control'))}      # rooms are add-ons; 1 to 4 are the platform itself
def rot(o): return ','.join(f'{k}={v}' for k, v in sorted(o.items()))
def put(x, y, z, b, **s):
    old = STAGE.get((x, y, z)); assert not (old and old > 4 and NOW <= 4), ('the platform builds over a room', x, y, z, b)
    if b is None:
        if old and old <= 4 < NOW: UNDER[x, y, z] = (old, CELL[x, y, z])
        CELL.pop((x, y, z), None); STAGE.pop((x, y, z), None); return
    if (x, y, z) in CELL and CELL[x, y, z].split('[')[0] not in ('deck_plating', 'deck_grating', 'safety_rail'): return
    was = CELL.get((x, y, z)); CELL[x, y, z] = b + (f'[{rot(s)}]' if s else '')
    if old and old <= 4 < NOW: UNDER[x, y, z] = (old, was); STAGE[x, y, z] = NOW
    STAGE.setdefault((x, y, z), NOW)
def force(x, y, z, b, **s): put(x, y, z, None); put(x, y, z, b, **s)
def box(x0, y0, z0, x1, y1, z1, b, hollow=False, **s):
    for x in range(x0, x1 + 1):
        for y in range(y0, y1 + 1):
            for z in range(z0, z1 + 1):
                if not hollow or x in (x0, x1) or z in (z0, z1): (force if b else put)(x, y, z, b, **s)
def ring(cx, cz, r, inner=None):
    n = math.ceil(r); return [(cx + a, cz + b) for a in range(-n, n + 1) for b in range(-n, n + 1) if math.hypot(a, b) <= r and (inner is None or math.hypot(a, b) > inner)]
def line(p, q, b, only=None, **s):
    n = max(1, round(max(abs(a - c) for a, c in zip(p, q))))
    for k in range(n + 1): c = tuple(math.floor(a + (e - a) * k / n + .5) for a, e in zip(p, q)); (only or put)(*c, b, **s)
def rails(cells):
    """handrails that join up with each other and with what stands beside them"""
    for x, y, z in cells: put(x, y, z, 'safety_rail')
def join():
    base = {**CELL, **{k: v[1] for k, v in UNDER.items()}}
    def rail(x, y, z, all):
        def on(a, c): k = all.get((x + a, y, z + c)); return bool(k) and not k.startswith(('leviathan_port', 'rig_ladder', 'deck_stairs', 'abyssite'))
        return 'safety_rail[' + rot({'north': str(on(0, -1)).lower(), 'south': str(on(0, 1)).lower(), 'west': str(on(-1, 0)).lower(), 'east': str(on(1, 0)).lower()}) + ']'
    for k, b in list(CELL.items()):
        if b == 'safety_rail': CELL[k] = rail(*k, base)
    for k, (n, b) in UNDER.items():
        if b == 'safety_rail': UNDER[k] = (n, rail(*k, base))
LEGS = [(a, b) for a in (-12, 12) for b in (-12, 12)]; DEEP = -62
# ================================================================ 1 the jacket: legs on the seabed, braces, the landing
for a, b in LEGS:
    for x, z in ring(a, b, 2.3, 1.5):
        for y in range(DEEP, 14): put(x, y, z, 'yellow_hull' if -3 <= y <= 2 else 'orange_hull' if y > 2 else 'leg_casing', **({'axis': 'y'} if y < -3 else {}))
    for y in range(-10, DEEP, -10):
        for x, z in ring(a, b, 3.3, 2.3): put(x, y, z, 'dark_hull')
    for x, z in ring(a, b, 3.7, 1.5): FOOT.append((1, x, z, 'dark_hull', 2))
for k in range(6):
    t, u = -4 - k * 10, -14 - k * 10
    for s in (-12, 12):
        for a, b in ((t, u), (u, t)): line((-10, a, s), (10, b, s), 'steel_truss'); line((s, a, -10), (s, b, 10), 'steel_truss')
        line((-10, t, s), (10, t, s), 'steel_truss'); line((s, t, -10), (s, t, 10), 'steel_truss')
# no landing: a ladder out of the water, up to a walkway between the front legs where everything goes in and out
line((1, -4, -15), (1, 7, -15), 'steel_truss'); line((1, -2, -16), (1, 8, -16), 'rig_ladder', facing='north')
for k, n in ((-7, 'oil'), (-5, 'gas'), (-3, 'brine'), (3, 'power'), (5, 'fuel'), (7, 'cargo')): force(k, 9, -15, 'leviathan_port', kind=n)
NOW = ROOMS['pump']
for z in (-14, -13): force(-9, 9, z, 'teal_hull'); force(-9, 10, z, 'teal_hull'); force(-9, 11, z, 'white_hull_slab', type='bottom')       # the pump room, on top of the sea intake
force(-9, 10, -14, 'leviathan_socket', facing='east', room='pump'); NOW = 1
for z in (-14, -13): line((-9, 7, z), (-9, -7, z), 'rig_pipe', axis='y')
force(9, 9, -14, 'dark_hull'); force(9, 10, -14, 'leviathan_terminal', facing='west')
WALK = [(x, 8, z) for x in range(-9, 10) for z in (-15, -14, -13)]
# ================================================================ 2 the decks
NOW = 2
box(-15, 8, -15, 15, 8, 15, 'deck_grating'); box(-3, 8, -4, 3, 8, 2, None)
for a, b in LEGS:
    for x, z in ring(a, b, 2.3, 1.5): STAGE[x, 8, z] = 1; CELL[x, 8, z] = 'orange_hull'
for k in range(-15, 16):
    for x, z in ((k, -15), (k, 15), (-15, k), (15, k)): force(x, 8, z, 'yellow_hull' if k % 5 == 0 else 'dark_hull')
for q in WALK: STAGE[q] = 1
edge = lambda y, n: [(x, y, z) for x in range(-n, n + 1) for z in range(-n, n + 1) if max(abs(x), abs(z)) == n]
rails([q for q in edge(9, 15) if not (q[2] == -15 and q[0] == 1)]); rails([(x, 9, z) for x in range(-4, 5) for z in range(-5, 4) if x in (-4, 4) or z in (-5, 3)])
for n, x in enumerate((-9, -2, 5)):                                                                      # the power house's three engines
    NOW = ROOMS['engine'] if n == 1 else 2
    box(x, 9, -12, x + 4, 11, -9, 'teal_hull'); box(x + 1, 12, -11, x + 3, 12, -10, 'dark_hull'); force(x + 1, 10, -12, 'hull_window'); force(x + 3, 10, -12, 'hull_window'); force(x + 2, 9, -12, 'deck_grating'); n == 1 and force(x + 2, 10, -12, 'leviathan_socket', facing='north', room='engine')
    for y in (12, 13): put(x + 4, y, -9, 'rig_pipe', axis='y')
NOW = 2
for z in (-6, 0, 6):                                                                                 # tanks lying down
    box(12, 9, z - 2, 14, 11, z + 1, 'white_hull'); box(12, 9, z, 14, 11, z, 'orange_hull')
    for q in (z - 2, z + 1):
        for x, y in ((12, 11), (14, 11)): force(x, y, q, 'white_hull_slab', type='bottom')
for x in (-11, -7, 6, 10):
    for y in (9, 10, 11, 12):
        for a, b in ((0, 0), (1, 0), (0, 1), (1, 1)): force(x + a, y, 10 + b, 'orange_hull' if y != 11 else 'dark_hull')
for z in (-3, 3): line((-13, 9, z), (-6, 9, z), 'rig_pipe', axis='x')
force(-14, 9, 0, 'leviathan_terminal', facing='east')
box(-15, 14, -15, 15, 14, 15, 'deck_plating')
for k in range(-15, 16):
    for x, z in ((k, -15), (k, 15), (-15, k), (15, k)): force(x, 14, z, 'orange_hull')
for x in range(-13, 14, 6):
    for z in range(-13, 14, 6): force(x, 14, z, 'deck_light')
for x, z in ((-8, -5), (8, -5), (-8, 6), (8, 6)): line((x, 9, z), (x, 13, z), 'steel_truss')
box(-1, 14, -2, 1, 14, 0, None); rails(edge(15, 15)); box(-2, 14, 12, 0, 14, 13, None)
for z in (12, 13):
    for k in range(6): force(-4 + k, 9 + k, z, 'deck_stairs', facing='east'); k and put(-4 + k, 8 + k, z, 'steel_truss')
rails([(x, 15, z) for x in range(-3, 1) for z in (11, 14)] + [(-3, 15, 12), (-3, 15, 13)])
NOW = ROOMS['switch']
box(-14, 15, -14, -8, 18, -8, 'teal_hull', True); box(-14, 19, -14, -8, 19, -8, 'dark_hull'); box(-8, 15, -11, -8, 16, -11, None); box(-13, 19, -13, -9, 19, -9, 'dark_hull')       # the switch house
for z in (-13, -9): force(-8, 17, z, 'hull_window')
for x in (-12, -11, -10): force(x, 17, -8, 'hull_window'); force(x, 17, -14, 'hull_window')
force(-11, 18, -11, 'deck_light'); force(-13, 16, -11, 'leviathan_socket', facing='east', room='switch'); force(-13, 15, -11, 'dark_hull')
for z in (-13, -12, -10, -9): force(-13, 15, z, 'dark_hull'); force(-13, 16, z, 'dark_hull' if z in (-13, -9) else 'hull_window')
for x in (-13, -10):
    for y in range(20, 26): put(x, y, -12, 'rig_pipe', axis='y')
    force(x, 25, -12, 'dark_hull')
# ================================================================ 3 the derrick and the crew
NOW = 3
box(-5, 15, -6, 5, 16, 4, 'dark_hull', True); box(-5, 16, -6, 5, 16, 4, 'deck_plating'); box(-1, 16, -2, 1, 16, 0, None)
for k in range(-5, 6):
    for x, z in ((k, -6), (k, 4), (-5, k - 1), (5, k - 1)): force(x, 16, z, 'hazard_hull')
for x in (2, 3): force(x, 15, -7, 'deck_stairs', facing='south'); force(x, 16, -6, 'deck_stairs', facing='south')
rails([(x, 17, z) for x in (-2, 2) for z in range(-3, 2)] + [(x, 17, z) for x in range(-1, 2) for z in (-3, 1)])
def corner(y): w = 5.4 - (y - 17) * (5.4 - 1.6) / 27; return w
for y in range(17, 45):
    w = corner(y); a = math.floor(w + .5)
    for x in (-a, a):
        for z in (-1 - a, -1 + a): force(x, y, z, 'orange_truss')
y = 21
while y < 44:
    a = math.floor(corner(y) + .5); n = max(3, 2 * a - 2); u = min(44, y + n); c = math.floor(corner(u) + .5)
    for s in (-1, 1):
        line((-a, y, -1 + s * a), (a, y, -1 + s * a), 'orange_truss'); line((s * a, y, -1 - a), (s * a, y, -1 + a), 'orange_truss')
        for q in (-1, 1): line((-q * a, y, -1 + s * a), (q * c, u, -1 + s * c), 'orange_truss'); line((s * a, y, -1 - q * a), (s * c, u, -1 + q * c), 'orange_truss')
    y = u
box(-2, 45, -3, 2, 45, 1, 'yellow_hull'); force(0, 45, -1, 'steel_truss')
for x, z in ((-2, -3), (2, -3), (-2, 1), (2, 1)): put(x, 46, z, 'warning_light')
for y in (46, 47, 48, 49): put(0, y, -1, 'steel_truss')
put(0, 50, -1, 'warning_light')
rails([(x, 46, z) for x in range(-2, 3) for z in range(-3, 2) if x in (-2, 2) or z in (-3, 1)])
for y in range(17, 45): put(-2 if y > 40 else -3, y, 0, 'rig_ladder', facing='west') if False else None
NOW = ROOMS['drill']
box(-4, 17, -5, -2, 19, -3, 'white_hull', True); box(-4, 20, -5, -2, 20, -3, 'white_hull'); box(-3, 17, -3, -3, 18, -3, None); force(-4, 18, -4, 'hull_window'); force(-2, 18, -4, 'hull_window'); force(-3, 18, -5, 'leviathan_socket', facing='south', room='drill')
NOW = 3
for y in range(DEEP, 17): put(0, y, -1, 'drill_string', axis='y')
for x, z in ring(0, -1, 1.5, .5): FOOT.append((3, x, z, 'blowout_preventer', 3))
for k in range(16):
    a = k * 2.4; r = 3 + k % 4; FOOT.append((3, round(r * math.cos(a)), -1 + round(r * math.sin(a)), 'abyssite_cluster' if k % 3 else 'abyssite_block', 1))
# the crew's block: three rooms, each on the roof of the one below; the last one has the helipad
for room, f in (('bunk', 15), ('workshop', 19), ('control', 23)):
    NOW = ROOMS[room]; box(-15, f, 4, -7, f + 3, 14, 'white_hull', True); box(-14, f + 3, 5, -8, f + 3, 13, 'deck_plating' if f < 23 else 'white_hull')
    if f < 23: [force(x, f + 3, z, 'orange_hull') for x in range(-15, -6) for z in range(4, 15) if x in (-15, -7) or z in (4, 14)]
    for z in range(5, 14) if f == 23 else (6, 7, 9, 11, 12): force(-15, f + 1, z, 'hull_window'); force(-7, f + 1, z, 'hull_window')
    for x in (-13, -12, -10, -9): force(x, f + 1, 14, 'hull_window'); force(x, f + 1, 4, 'hull_window')
    for z in (6, 12): force(-11, f + 3, z, 'deck_light')
    for y in range(f, f + 4): force(-8, y, 13, 'rig_ladder', facing='west')
NOW = ROOMS['bunk']
for y in (15, 16): put(-7, y, 9, None)
for z in (5, 8, 11): force(-14, 15, z, 'red_hull_slab', type='bottom'); force(-13, 15, z, 'white_hull_slab', type='bottom'); force(-14, 17, z, 'teal_hull_slab', type='bottom'); force(-13, 17, z, 'white_hull_slab', type='bottom')      # bunks, two high
force(-14, 15, 13, 'dark_hull'); force(-14, 16, 13, 'leviathan_socket', facing='east', room='bunk')
NOW = ROOMS['workshop']
for z in range(5, 14): force(-14, 19, z, 'orange_hull' if z in (5, 13) else 'steel_hull_slab', **({} if z in (5, 13) else {'type': 'top'}))       # the workshop's bench
force(-14, 20, 9, 'leviathan_socket', facing='east', room='workshop')
for z in (5, 6, 7): force(-10, 19, z, 'rig_pipe', axis='z')
NOW = ROOMS['control']
for z in range(6, 13): force(-14, 23, z, 'dark_hull_slab', type='top') if z != 9 else force(-14, 23, z, 'leviathan_terminal', facing='east')
force(-14, 23, 8, 'dark_hull'); force(-14, 24, 8, 'leviathan_socket', facing='east', room='control')
force(-11, 23, 5, 'leviathan_terminal', facing='south')
for x, z in ring(-11, 9, 6.6): force(x, 27, z, 'yellow_hull' if 4.4 < math.hypot(x + 11, z - 9) <= 5.4 else 'teal_hull')
for z in range(7, 12): force(-13, 27, z, 'white_hull'); force(-9, 27, z, 'white_hull')
for x in (-12, -11, -10): force(x, 27, 9, 'white_hull')
for q in range(0, 360, 45): x, z = -11 + 6 * math.cos(math.radians(q)), 9 + 6 * math.sin(math.radians(q)); force(round(x), 27, round(z), 'deck_light')
force(-8, 27, 13, 'rig_ladder', facing='west')
for q in (-60, 0, 60): x = 6 * math.cos(math.radians(q)); z = 6 * math.sin(math.radians(q)); line((-6, 23, 9 + z * .5), (-11 + x, 26, 9 + z), 'steel_truss')
NOW = 3
line((6, 15, -1), (6, 15, 6), 'rig_pipe', axis='z')
# ================================================================ 4 topside: crane, silos, gas ball, flare, boats
NOW = 4
box(10, 15, -11, 12, 23, -9, 'yellow_hull'); box(10, 18, -11, 12, 18, -9, 'dark_hull'); box(10, 24, -11, 12, 24, -9, 'dark_hull')
for x, z in ((8, 8), (13, 8)):
    for y in range(15, 22): [force(a, y, b, 'orange_hull' if y in (17, 20) else 'white_hull') for a, b in ring(x, z, 2.3, 1.5) if a <= 15]
    for a, b in ring(x, z, 1.5): force(a, 22, b, 'white_hull')
    for a, b in ring(x, z, 2.3, 1.5): force(a, 22, b, 'white_hull_slab', type='bottom')
    put(x, 23, z, 'warning_light')
for a in range(-3, 4):
    for b in range(-3, 4):
        for c in range(-3, 4):
            if 1.9 < math.sqrt(a * a + b * b + c * c) <= 2.9: put(9, 0, 0, None); force(9 + a, 19 + b, -3 + c, 'red_hull' if b == 0 else 'white_hull')
for a in (-2, 2):
    for b in (-2, 2): line((9 + a, 15, -3 + b), (9 + a, 18, -3 + b), 'steel_truss')
line((9, 16, 0), (9, 16, 4), 'rig_pipe', axis='z'); line((7, 15, -8), (13, 15, -8), 'rig_pipe', axis='x')
for k in range(16):
    t = k / 15; x, y, z = 14 + 10 * t, 15 + 13 * t, 13 + 9 * t
    for a, b in ((0, 0), (1, 0), (0, 1), (1, 1)): put(math.floor(x + a * .9), math.floor(y + b), math.floor(z + a * .3), 'orange_truss')
for a in (0, 1):
    for b in (0, 1): force(24 + a, 29, 22 + b, 'dark_hull')
FLAME = (25, 30, 23)
for x in (-6, 3):
    box(x, 10, 17, x + 4, 10, 18, 'orange_hull'); box(x, 11, 17, x + 4, 11, 18, 'white_hull_slab', type='bottom')
    for q in (x + 1, x + 3): line((q, 12, 16), (q, 12, 17), 'yellow_truss'); put(q, 11, 16, 'yellow_truss')
join()
# ---- the part of the crane that turns, from the middle of its mast; the jib points along +x
def jib(x, y, z, b, **s): JIB.append((x, y, z, b + (f'[{rot(s)}]' if s else '')))
for x in range(-2, 3):
    for z in range(-2, 3):
        for y in range(0, 3):
            if y == 0 or abs(x) == 2 or abs(z) == 2: jib(x, y, z, 'hull_window' if y == 1 and (x == 2 and abs(z) < 2 or abs(z) == 2 and x == 1) else 'yellow_hull')
        jib(x, 3, z, 'dark_hull')
for k in range(3): jib(-3 - k // 2, 1 + k % 2, 0, 'dark_hull')
top = [(2 + k, 2 + round(k * .75)) for k in range(1, 17)]
for x, y in top: jib(x, y, 0, 'yellow_truss'); jib(x, y + 1, 0, 'yellow_truss')
for y in range(4, 8): jib(-1, y, 0, 'yellow_truss')
tx, ty = top[-1]; HOOK = (tx, ty, 9)
def sky(d, cam): import numpy as np; t = np.clip(d[:, 1:2] * 1.2 + .55, 0, 1); return np.array((.80, .88, .94)) * (1 - t) + np.array((.36, .58, .84)) * t
PARTS = [{'platform_frame': 16, 'leg_casing': 64, 'steel_truss': 64, 'mooring_line': 8, 'pump_core': 2, 'pressure_circuit': 4}, {'platform_frame': 24, 'deck_plating': 128, 'safety_rail': 64, 'steel_hull': 64, 'hydraulic_piston': 8, 'high_pressure_pipe': 32, 'battery_bank': 2, 'dusk_processor': 2},
 {'derrick_section': 24, 'drill_string': 64, 'blowout_preventer': 1, 'motor': 8, 'shadesteel_gear': 8, 'dusk_processor': 4}, {'tidesteel_plate': 32, 'derrick_section': 8, 'white_hull': 64, 'orange_hull': 32, 'rig_pipe': 32, 'heat_exchanger': 8, 'dense_cell': 8, 'dusk_processor': 4},
 {'teal_hull': 16, 'pump_core': 2, 'rig_pipe': 8, 'pressure_circuit': 1}, {'teal_hull': 48, 'hull_window': 4, 'motor': 4, 'heat_exchanger': 2, 'pressure_circuit': 2}, {'teal_hull': 64, 'hull_window': 8, 'nightcopper_wire': 32, 'battery_bank': 1, 'pressure_circuit': 2}, {'white_hull': 32, 'hull_window': 4, 'seismic_sensor': 2, 'hydraulic_piston': 4, 'dusk_processor': 1},
 {'white_hull': 64, 'deck_plating': 32, 'hull_window': 16, 'parts_bench': 1, 'rigsteel_gear': 16, 'bearing': 8}, {'white_hull': 64, 'deck_plating': 32, 'hull_window': 16, 'minecraft:white_bed': 6, 'rig_ladder': 8}, {'white_hull': 64, 'teal_hull': 64, 'hull_window': 32, 'memory_chip': 8, 'survey_scanner': 1, 'dusk_processor': 2}]
def write(path='src/main/resources/leviathan.json'):
    pal = sorted({*CELL.values(), *(v[1] for v in UNDER.values()), *(f[3] for f in FOOT), *(j[3] for j in JIB)}); ix = {b: n for n, b in enumerate(pal)}; assert len(pal) < 256
    st = []
    for s in range(1, 12):
        mine = {**{k: CELL[k] for k, v in STAGE.items() if v == s}, **{k: b for k, (n, b) in UNDER.items() if n == s}}; q = sorted(mine, key=lambda k: (k[1], math.hypot(k[0], k[2]), k)); assert all((x, y, z) != (CX, 0, CZ) for x, y, z in q); st.append(base64.b64encode(bytes(v & 255 for x, y, z in q if (x, z) != (CX, CZ) or y != 0 for v in (x - CX, y, z - CZ, ix[mine[x, y, z]]))).decode())
    json.dump({'palette': pal, 'stages': st, 'foot': [[s, x - CX, z - CZ, ix[b], n] for s, x, z, b, n in FOOT], 'jib': [[x, y, z, ix[b]] for x, y, z, b in JIB], 'corners': [[-17, 0, -1], [26, 0, 40]], 'legs': [[-12, 0, 4], [12, 0, 4], [-12, 0, 28], [12, 0, 28]], 'crane': [11 - CX, 25, -10 - CZ], 'hook': HOOK, 'flame': [FLAME[0] - CX, FLAME[1], FLAME[2] - CZ], 'string': [0 - CX, 17, -1 - CZ], 'parts': [{k if ':' in k else 'ironstar:' + k: v for k, v in p.items()} for p in PARTS]}, open(path, 'w', newline='\n'), separators=(',', ':'))
    return pal, [sum(v == s for v in STAGE.values()) for s in range(1, 12)], len(JIB), sorted({(STAGE.get(k), v) for k, v in UNDER.items()})
if __name__ == '__main__':
    print(write())
    if len(sys.argv) > 1:
        sys.path.insert(0, '../../resource-mod'); from vox import *; import vox
        C = {'white': 'white', 'orange': 'orange', 'yellow': 'yellow', 'teal': 'teal', 'red': 'red', 'dark': 'dark', 'steel': 'light', 'hazard': 'yellow'}
        P = {'leg_casing': 'steel', 'deck_plating': 'grate', 'deck_grating': 'steel', 'hull_window': 'window', 'deck_light': 'window', 'warning_light': 'beacon', 'safety_rail': 'yellow', 'rig_pipe': 'light', 'drill_string': 'light', 'blowout_preventer': 'red', 'abyssite_block': 'cyan', 'abyssite_cluster': 'cyan', 'leviathan_port': 'rust', 'leviathan_terminal': 'green', 'leviathan_socket': 'cyan', 'deck_stairs': 'light', 'rig_ladder': 'yellow'}
        v = Vox((-30, -28, -30), (32, 54, 32)); v.box(-28, -28, -28, 28, -25, 28, 'sand')
        def show(x, y, z, b):
            n = b.split('[')[0]
            if y < -25: return
            m = P.get(n) or C[n.split('_')[0]]
            if n.endswith('truss'): v.box(x + .5, y, z + .5, x + 1, y + 1, z + 1, m); v.box(x, y + .5, z, x + 1, y + 1, z + .5, m)
            elif n == 'safety_rail': v.box(x, y + .5, z, x + 1, y + 1, z + 1, m)
            elif n.endswith('slab'): v.box(x, y, z, x + 1, y + .5, z + 1, m)
            elif n in ('rig_pipe', 'drill_string'): v.box(x + (0 if 'axis=x' in b else .25), y + (0 if 'axis=y' in b else .25), z + (0 if 'axis=z' in b else .25), x + (1 if 'axis=x' in b else .75), y + (1 if 'axis=y' in b else .75), z + (1 if 'axis=z' in b else .75), m)
            elif n == 'deck_stairs': v.box(x, y, z, x + 1, y + .5, z + 1, m); v.box(x + .5, y, z, x + 1, y + 1, z + 1, m)
            else: v.box(x, y, z, x + 1, y + 1, z + 1, m)
        for (x, y, z), b in CELL.items(): show(x, y, z, b)
        for s, x, z, b, n in FOOT: [show(x, -25 + k, z, b) for k in range(n)]
        for x, y, z, b in JIB: a = math.radians(-20); show(round(11 + x * math.cos(a) - z * math.sin(a)), 25 + y, round(-10 + x * math.sin(a) + z * math.cos(a)), b)
        show(CX, 0, CZ, 'red_hull'); v.ball((25.5, 32, 23), 1.6, 'flame')
        for n, (yaw, pitch) in enumerate(((158, 14), (-30, 25))): render(v, dict(view=((0, 9, 0), yaw if n else 158 , pitch, 158, 31), sky=sky, sun=(.45, .8, -.75) if not n else (.45, .8, .75), suncol=(.78, .72, .62), amb=(.42, .47, .55), water=((-28, -28, -28), (28, 0, 28)), dens=.03), sys.argv[1].replace('.png', f'_{n}.png'), [], 'Leviathan', '', W=1200, H=1000, ss=1, procs=6)
