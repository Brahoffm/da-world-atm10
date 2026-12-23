"""The Faultbreaker as real blocks: writes src/main/resources/faultbreaker.json. One cell is one block; the well is at 0, 0, y 0 is the first block above the ground (the pad), the controller stands at the north edge.
usage: python fault_plan.py   (stage7.py runs it too)"""
import base64, json, math
CX, CZ = 0, -17                                                                                 # where the controller stands
CELL, STAGE, UNDER = {}, {}, {}; NOW = 1
SHEDS = {n: 5 + k for k, n in enumerate(('water', 'sand', 'boiler', 'quake', 'surge', 'husk', 'light'))}      # add-ons; 1 to 4 are the machine itself
def rot(o): return ','.join(f'{k}={v}' for k, v in sorted(o.items()))
def put(x, y, z, b, **s):
    """an empty place takes the block; an add-on may also stand in for a block of the machine"""
    q = (x, y, z); old = STAGE.get(q); assert not (old and old > 4 and NOW <= 4), ('the machine builds over an add-on', q, b)
    if b is None:
        if old and old <= 4 < NOW: UNDER.setdefault(q, (old, CELL[q]))
        CELL.pop(q, None); STAGE.pop(q, None); return
    if q in CELL: return
    CELL[q] = b + (f'[{rot(s)}]' if s else ''); STAGE[q] = NOW
def force(x, y, z, b, **s):
    q = (x, y, z); old = STAGE.get(q)
    if old and old <= NOW <= 4: CELL[q] = b + (f'[{rot(s)}]' if s else ''); return                   # stays with the stage it came with
    put(x, y, z, None); put(x, y, z, b, **s)
def box(x0, y0, z0, x1, y1, z1, b, hollow=False, **s):
    for x in range(x0, x1 + 1):
        for y in range(y0, y1 + 1):
            for z in range(z0, z1 + 1):
                if not hollow or x in (x0, x1) or z in (z0, z1): (force if b else put)(x, y, z, b, **s)
def line(p, q, b, f=None, **s):
    n = max(1, round(max(abs(a - c) for a, c in zip(p, q))))
    for k in range(n + 1): (f or put)(*(math.floor(a + (e - a) * k / n + .5) for a, e in zip(p, q)), b, **s)
def disc(cx, cz, r, inner=-1):
    n = math.ceil(r); return [(cx + a, cz + b) for a in range(-n, n + 1) for b in range(-n, n + 1) if inner < math.hypot(a, b) <= r]
PAD = 15
def footing(x0, z0, x1, z1):
    """walls down to the ground where it falls away, and a post every five blocks inside"""
    for x in range(x0, x1 + 1):
        for z in range(z0, z1 + 1):
            if x in (x0, x1) or z in (z0, z1) or x % 5 == 0 and z % 5 == 0: [put(x, y, z, 'pad_concrete') for y in range(-7, 0)]
# ================================================================ 1 the pad: tanks, sand silo, cab, and the wall with the ports
box(-PAD, 0, -PAD, PAD, 0, PAD, 'pad_concrete'); footing(-PAD, -PAD, PAD, PAD)
for k in range(-PAD, PAD + 1):
    for x, z in ((k, -PAD), (k, PAD), (-PAD, k), (PAD, k)): force(x, 0, z, 'hazard_hull' if (k + PAD) % 4 < 2 else 'dark_hull')
for k in (-8, 8):
    for x, z in ((k, 0), (0, k)): force(x, 0, z, 'deck_light')
for x, z in ((-6, -13), (6, 13), (-6, 13), (13, 0), (-13, 0)): force(x, 0, z, 'deck_light')
for x in (-4, -3, -2, 2, 3, 4): put(x, 0, -PAD - 1, 'deck_stairs', facing='south')
def tank(x, z, top, hull, band):
    for y in range(1, top + 1):
        for a, b in disc(x, z, 2.5, 1.6 if 1 < y < top else -1): force(a, y, b, band if y in (3, top - 1) else hull)
    for a, b in disc(x, z, 1.5): put(a, top + 1, b, 'deck_grating' if (a, b) != (x, z) else 'hazard_hull')
    for d in (-1, 1): force(x + d * 0, 4, z, 'dark_hull')
    for y in range(4, top - 1): force(x - (3 if x > 0 else -3) + (1 if x > 0 else -1), y, z, 'hull_window')
tank(11, -11, 9, 'teal_hull', 'white_hull'); tank(-11, 11, 9, 'teal_hull', 'white_hull')
for q in ((-13, -13), (-9, -13), (-13, -9), (-9, -9)): line((q[0], 1, q[1]), (q[0], 5, q[1]), 'steel_truss')                                   # the sand silo stands on legs
for y, r in ((3, .8), (4, 1.2), (5, 2.1)): [force(-11 + a, y, -11 + b, 'yellow_hull') for a, b in disc(0, 0, r)]
for y in range(6, 13): [force(a, y, b, 'yellow_hull' if y in (7, 11) else 'white_hull') for a, b in disc(-11, -11, 2.5, 1.6 if y < 12 else -1)]
[force(a, 13, b, 'white_hull') for a, b in disc(-11, -11, 1.5)]; put(-11, 14, -11, 'warning_light'); put(-11, 1, -11, 'sandpile') if False else force(-11, 1, -11, 'dark_hull')
box(9, 1, 9, 13, 4, 13, 'white_hull', True); box(9, 5, 9, 13, 5, 13, 'red_hull'); box(9, 1, 9, 13, 1, 13, 'dark_hull', True)                   # the cab
for y in (2, 3):
    for k in range(10, 13): force(13, y, k, 'hull_window'); force(k, y, 13, 'hull_window'); force(k, y, 9, 'hull_window')
box(9, 1, 11, 9, 2, 11, None); force(12, 1, 11, 'dark_hull'); force(12, 2, 11, 'faultbreaker_terminal', facing='west'); force(11, 4, 11, 'deck_light'); put(12, 6, 12, 'warning_light'); put(10, 6, 10, 'rig_pipe', axis='y')
box(4, 1, -PAD, 13, 2, -PAD, 'steel_hull'); box(4, 3, -PAD, 13, 3, -PAD, 'orange_hull')                                                         # the ports, all in one wall that faces out
for k, n in enumerate(('oil', 'gas', 'brine', 'light', 'water', 'cargo', 'power')): force(6 + k, 1, -PAD, 'faultbreaker_port', kind=n)
force(5, 1, -PAD, 'faultbreaker_terminal', facing='north')
for x in (6, 9, 12): force(x, 2, -PAD, 'deck_light')
# ================================================================ 2 the tower over the well
NOW = 2; TOP = 38
box(-4, 1, -4, 4, 1, 4, 'dark_hull', True); box(-3, 1, -3, 3, 1, 3, 'steel_hull')
for a, b in disc(0, 0, 2.3): force(a, 2, b, 'fault_casing')
for a, b in disc(0, 0, 1.5): force(a, 3, b, 'fault_casing'); force(a, 6, b, 'yellow_hull')
for y in range(4, TOP): force(0, y, 0, 'fault_casing')
half = lambda y: max(2, round(5 - 3 * (y - 1) / 30))
for y in range(1, TOP):
    h = half(y)
    for a in (-h, h):
        for c in (-h, h): force(a, y, c, 'red_truss')
    if y % 6 == 0:
        for k in range(-h, h + 1): [put(a, y, c, 'red_truss') for a, c in ((k, -h), (k, h), (-h, k), (h, k))]
    n = y // 6; t = (y % 6) / 6                                                                    # one brace on each side, turning as it goes up
    if y % 6 and y > 6: k = round(-h + 2 * h * (t if n % 2 else 1 - t)); [put(a, y, c, 'red_truss') for a, c in ((k, -h), (k, h), (-h, k), (h, k))]
for y in range(1, TOP): force(0, y, -6, 'dark_hull' if y % 6 else 'yellow_hull'); put(0, y, -7, 'rig_ladder', facing='north')                 # the ladder has a mast of its own
for y in (12, 24, 36): [put(0, y, z, 'red_truss') for z in range(-5, -half(y))]
for x, z in [(a, b) for a in range(-3, 4) for b in range(-3, 4)]: force(x, TOP, z, 'deck_plating')
for x in (-1, 0, 1): [force(x, TOP, z, 'deck_plating') for z in (-6, -5, -4)]
[put(x, TOP, -7, 'deck_grating') for x in (-1, 1)]; put(0, TOP, -7, 'rig_ladder', facing='north')
for x in range(-3, 4):
    for z in range(-3, 4):
        if (abs(x) == 3 or abs(z) == 3) and not (z == -3 and abs(x) < 2): put(x, TOP + 1, z, 'safety_rail')
for z in (-6, -5, -4): [put(x, TOP + 1, z, 'safety_rail') for x in (-1, 1)]
force(0, TOP + 1, 0, 'dark_hull'); put(0, TOP + 2, 0, 'steel_truss'); put(0, TOP + 3, 0, 'steel_truss'); put(0, TOP + 4, 0, 'warning_light')
# ================================================================ 3 eight pump units round the well
NOW = 3; PUMPS = []
for k, (x, z) in enumerate([(s * 9, t * 4) for s in (1, -1) for t in (1, -1)] + [(t * 4, s * 9) for s in (1, -1) for t in (1, -1)]):
    lx = abs(x) > abs(z); ox, oz = (1 if x > 0 else -1, 0) if lx else (0, 1 if z > 0 else -1); hull = 'red_hull' if k in (0, 3, 4, 7) else 'orange_hull'
    for a in range(-2, 3):
        for b in (-1, 0, 1): px, pz = (x + a, z + b) if lx else (x + b, z + a); force(px, 1, pz, 'dark_hull')
        far = a * (ox + oz)                                                                         # -2 is next to the well
        for b in (-1, 0, 1):
            px, pz = (x + a, z + b) if lx else (x + b, z + a)
            if far >= 0: [force(px, y, pz, hull) for y in (2, 3)]
            elif far == -1: force(px, 2, pz, 'frack_pump')
            else: force(px, 2, pz, 'steel_hull')
    PUMPS.append((x + (0 if not lx else -ox), 3, z + (0 if lx else -oz)))
    rx, rz = x + ox, z + oz; force(rx, 4, rz, 'dark_hull'); put(rx, 5, rz, 'rig_pipe', axis='y')                                                   # exhaust
    ix, iz = (x - 3 * ox, z) if lx else (x, z - 3 * oz); line((ix, 2, iz), (ix - ox * (abs(ix) - 5 if lx else 0), 2, iz - oz * (abs(iz) - 5 if not lx else 0)), 'fault_casing')
    line((ix - ox, 2, iz - oz), (3 * (1 if ix > 0 else -1) if lx else 0 + ix, 2, iz if lx else 3 * (1 if iz > 0 else -1)), 'fault_casing')
for a, b in ((3, 4), (-3, 4), (3, -4), (-3, -4), (4, 3), (-4, 3), (4, -3), (-4, -3)): force(a, 2, b, 'fault_casing')
for a, b in disc(0, 0, 3.5, 2.5): force(a, 4, b, 'red_hull')
for a, b in disc(0, 0, 3.5, 2.5): put(a, 3, b, 'steel_truss') if (a + b) % 3 == 0 else None
# ================================================================ 4 the pressure rings, the relief valve and lamps
NOW = 4; RINGS = [10, 17, 24, 31]
for y in RINGS:
    h = half(y); r = h + 1.7
    for a, b in disc(0, 0, r, r - 1.05): force(a, y, b, 'pressure_ring') if (a, y, b) not in ((0, y, -6), (0, y, -7)) else None
    for a in (-1, 1): line((a * h, y, 0), (a * round(r - .5), y, 0), 'dark_hull'); line((0, y, h), (0, y, round(r - .5)), 'dark_hull')
for a, b in disc(0, 0, 1.5): force(a, TOP + 1, b, 'relief_valve' if (a, b) == (0, 0) else 'dark_hull')
VENTS = [(2, TOP + 1, 2), (-2, TOP + 1, 2)]
for x, y, z in VENTS: force(x, y, z, 'rig_pipe', axis='y'); force(x, y + 1, z, 'rig_pipe', axis='y')
for x, z in ((-14, -14), (14, 14), (-14, 14), (-14, 0), (14, -7)): line((x, 1, z), (x, 5, z), 'steel_truss'); force(x, 6, z, 'star_lamp')
# ================================================================ the rooms, each a shed at the edge of the pad with its door toward the well
HULL = {'water': 'teal', 'sand': 'yellow', 'boiler': 'red', 'quake': 'white', 'surge': 'orange', 'husk': 'dark', 'light': 'white'}
WHERE = {'water': ('e', -6), 'sand': ('w', -6), 'boiler': ('e', 5), 'quake': ('w', 5), 'surge': ('s', 0), 'husk': ('s', -9), 'light': ('s', 9)}
for n, (side, m) in WHERE.items():
    NOW = SHEDS[n]; H = HULL[n] + '_hull'
    def at(u, v): return (16 + u, m + v) if side == 'e' else (-16 - u, m - v) if side == 'w' else (m - v, 16 + u)                                  # u goes away from the pad, v along its edge
    def b(u, y, v, t, **s): x, z = at(u, v); force(x, y, z, t, **s)
    face = {'e': 'west', 'w': 'east', 's': 'north'}[side]
    xs, zs = zip(*(at(u, v) for u in (0, 4) for v in (-3, 3))); footing(min(xs), min(zs), max(xs), max(zs))
    for u in range(5):
        for v in range(-3, 4):
            b(u, 0, v, 'deck_plating' if 0 < u < 4 and abs(v) < 3 else 'dark_hull'); b(u, 4, v, 'dark_hull' if u in (0, 4) or abs(v) == 3 else H)
            if u in (0, 4) or abs(v) == 3: [b(u, y, v, H if y != 2 or (u in (0, 4) and abs(v) == 3) else ('hull_window' if abs(v) in (1, 2) or u in (1, 2, 3) else H)) for y in (1, 2, 3)]
    for y in (1, 2): x, z = at(0, 0); put(x, y, z, None)
    b(4, 1, 0, H); b(4, 2, 0, H); b(3, 1, 0, 'dark_hull'); b(3, 2, 0, 'faultbreaker_socket', facing=face, room=n); b(2, 4, 0, 'deck_light')
    if n == 'water': [b(2, y, v, 'teal_hull' if y < 7 else 'deck_grating') for y in (5, 6, 7) for v in (-2, -1, 1, 2)]; b(2, 6, 0, 'rig_pipe', axis='z'); b(1, 1, 2, 'fault_casing'); b(3, 1, 2, 'fault_casing')
    if n == 'sand': [b(2 + a, y, c, 'yellow_hull') for y, r in ((5, 1.5), (6, 1.5), (7, .9)) for a, c in disc(0, 0, r)]; b(3, 1, 2, 'yellow_hull'); b(3, 1, -2, 'yellow_hull')
    if n == 'boiler':
        for v in (-2, 2): [b(3, y, v, 'dark_hull' if y != 8 else 'orange_hull') for y in range(4, 10)]
        b(1, 5, 0, 'dark_hull'); b(3, 1, 2, 'cindersteel_block') if False else b(3, 1, 2, 'orange_hull'); b(3, 1, -2, 'orange_hull')
    if n == 'quake': b(2, 5, 0, 'dark_hull'); [b(2, y, 0, 'steel_truss') for y in (6, 7, 8)]; [b(2 + a, 9, c, 'white_hull' if (a, c) != (0, 0) else 'warning_light') for a, c in disc(0, 0, 1)]; b(3, 1, 2, 'steel_truss')
    if n == 'surge': [b(2, y, v, 'orange_hull' if abs(v) < 2 else 'dark_hull') for y in (5, 6) for v in range(-2, 3)]; b(2, 7, 0, 'relief_valve'); b(3, 1, 2, 'fault_casing'); b(3, 2, 2, 'fault_casing')
    if n == 'husk': [b(u, 5, v, 'hull_window') for u in (1, 2, 3) for v in (-1, 0, 1)]; b(2, 6, 0, 'plasma_hull'); b(3, 1, 2, 'plasma_hull'); b(3, 1, -2, 'plasma_hull')
    if n == 'light': b(2, 5, 0, 'dark_hull'); b(2, 6, 0, 'faultglow_lamp'); [b(2, 5, v, 'faultglow_lamp') for v in (-2, 2)]; b(3, 1, 2, 'faultglow_lamp')
def join():
    """handrails join up with each other and with what stands beside them"""
    base = {**CELL, **{k: v[1] for k, v in UNDER.items()}}
    for q, b in list(CELL.items()):
        if b == 'safety_rail':
            def on(a, c): k = base.get((q[0] + a, q[1], q[2] + c)); return str(bool(k) and not k.startswith(('rig_ladder', 'rig_pipe'))).lower()
            CELL[q] = 'safety_rail[' + rot({'north': on(0, -1), 'south': on(0, 1), 'west': on(-1, 0), 'east': on(1, 0)}) + ']'
join()
PARTS = [{'pad_concrete': 256, 'fault_casing': 16, 'steel_hull': 64, 'fluid_tank': 6, 'core_processor': 1}, {'red_truss': 128, 'fault_casing': 48, 'deck_plating': 32, 'rig_ladder': 48, 'drill_string': 32, 'core_processor': 1},
 {'frack_pump': 8, 'fault_casing': 32, 'hydraulic_piston': 16, 'gearbox': 8, 'high_pressure_pipe': 64, 'core_processor': 2}, {'pressure_ring': 24, 'relief_valve': 1, 'coreglass_block': 2, 'star_lamp': 5, 'skysteel_plate': 48, 'core_processor': 4},
 {'teal_hull': 64, 'filter': 16, 'pump_core': 4, 'abyssal_processor': 1}, {'yellow_hull': 64, 'conveyor': 16, 'motor': 4, 'abyssal_processor': 1}, {'red_hull': 64, 'heating_coil': 16, 'gas_turbine_part': 1, 'abyssal_processor': 1}, {'white_hull': 64, 'seismic_sensor': 16, 'resonator': 2, 'core_processor': 1},
 {'orange_hull': 64, 'relief_valve': 1, 'hydraulic_piston': 8, 'core_processor': 1}, {'dark_hull': 64, 'plasma_hull': 8, 'cold_core': 1, 'core_processor': 1}, {'white_hull': 64, 'dusk_lens': 4, 'coreglass': 16, 'core_processor': 1}]
PARTS[6].pop('gas_turbine_part'); PARTS[6]['cindersteel_plate'] = 24
def write(path='src/main/resources/faultbreaker.json'):
    for (x, y, z), b in CELL.items():                                                             # nothing may stand before the screen of a console
        if 'faultbreaker_socket' in b: a, c = {'n': (0, -1), 's': (0, 1), 'w': (-1, 0), 'e': (1, 0)}[b.split('facing=')[1][0]]; assert all((x + a * k, y, z + c * k) not in CELL for k in (1, 2, 3)), ('in front of a console', b)
    lost = [v[1] for v in UNDER.values()]; assert not lost, ('a room runs through the machine', lost)
    pal = sorted(set(CELL.values())); ix = {b: n for n, b in enumerate(pal)}; assert len(pal) < 256; st = []
    for s in range(1, 12):
        mine = {k: CELL[k] for k, v in STAGE.items() if v == s}; q = sorted(mine, key=lambda k: (k[1], math.hypot(k[0], k[2]), k)); assert all((x, z) != (CX, CZ) for x, y, z in q)
        assert all(abs(x - CX) <= 24 and -4 <= z - CZ <= 40 for x, y, z in q); st.append(base64.b64encode(bytes(v & 255 for x, y, z in q for v in (x - CX, y, z - CZ, ix[mine[x, y, z]]))).decode())
    mark = {**{f'pump{k}': [x, y, z - CZ] for k, (x, y, z) in enumerate(PUMPS)}, **{f'vent{k}': [x, y + 2, z - CZ] for k, (x, y, z) in enumerate(VENTS)}, 'well': [0, 4, -CZ], 'crown': [0, TOP, -CZ]}
    json.dump({'palette': pal, 'stages': st, 'foot': [], 'jib': [], 'sink': 0, 'side': 24, 'far': 40, 'corners': [[-20, 0, 0], [20, 0, 20 - CZ]], 'legs': [[x, 0, z - CZ] for x in (-14, 0, 14) for z in (-14, 0, 14)], **mark, 'parts': [{'ironstar:' + k: v for k, v in p.items()} for p in PARTS]}, open(path, 'w', newline='\n'), separators=(',', ':'))
    return [sum(v == s for v in STAGE.values()) for s in range(1, 12)], len(pal)
if __name__ == '__main__': print(write())
