"""The Worldeater as real blocks: writes src/main/resources/worldeater.json. One cell is one block; its length runs along x with the wheel at -x, y 0 is the first block above the ground, the controller stands at the north side.
usage: python eater_plan.py   (stage6.py runs it too)"""
import base64, json, math
CX, CZ = 2, -15                                                                                 # where the controller stands
CELL, STAGE, UNDER, WHEEL = {}, {}, {}, []; NOW = 1
DECKS = {n: 5 + k for k, n in enumerate(('air', 'cooler', 'sorter', 'crusher', 'teeth', 'relay', 'lens'))}     # add-ons; 1 to 4 are the machine itself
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
def rails(cells): [put(*q, 'safety_rail') for q in cells]
LEGS = [(x, z) for x in (-7, 14) for z in (-12, 12)]; DEEP = -26
# ================================================================ 1 the anchors: four legs, a chassis on top, and the service tower
for x, z in LEGS:
    s = 1 if z > 0 else -1
    for y in range(DEEP, 6): [put(x + a, y, z + b, 'leg_casing', axis='y') for a in (0, 1) for b in (0, -s)]
    for a, b in disc(x, z, 2.9): put(a, 0, b, 'dark_hull')
    for a, b in disc(x, z, 2.2): put(a, 1, b, 'yellow_hull')
    for y in (4, 5): [force(a, y, b, 'orange_hull') for a, b in disc(x, z, 1.5)]
    for d in (0, 1): line((x + d, 5, z), (x + d, 8, z - 5 * s), 'orange_hull'); line((x + d, 6, z), (x + d, 8, z - 3 * s), 'orange_hull')
box(-10, 8, -8, 17, 8, 8, 'deck_plating'); box(-10, 7, -7, 17, 7, 7, None)
for x in range(-10, 18):
    for z in (-8, 8): force(x, 8, z, 'hazard_hull' if x % 6 == 0 else 'orange_hull')
    for z in (-6, 0, 6): put(x, 7, z, 'steel_truss')
for z in range(-8, 9):
    for x in (-10, 17): force(x, 8, z, 'orange_hull')
    for x in (-8, 15): put(x, 7, z, 'steel_truss')
for x in (-6, 0, 6, 12):
    for z in (-7, 7): force(x, 8, z, 'deck_light')
box(-1, 0, -12, 5, 0, -10, 'dark_hull'); box(-1, 1, -12, 5, 2, -10, 'steel_hull'); box(-1, 3, -12, 5, 3, -10, 'yellow_hull')                       # the service tower
for x, z in ((-1, -12), (5, -12), (-1, -10), (5, -10)): line((x, 4, z), (x, 8, z), 'yellow_truss')
box(-1, 8, -12, 5, 8, -9, 'deck_grating')
for x, k in ((0, 'ore'), (1, 'ore'), (3, 'parts'), (4, 'power')): force(x, 1, -12, 'worldeater_port', kind=k)
force(4, 2, -12, 'worldeater_terminal', facing='north'); force(0, 2, -12, 'hull_window'); force(1, 2, -12, 'deck_light')
for y in range(0, 9): force(2, y, -12, 'steel_hull' if y < 4 else 'yellow_truss'); put(2, y, -13, 'rig_ladder', facing='north')
force(2, 8, -12, 'deck_grating')
rails([(x, 9, z) for x in range(-10, 18) for z in (-8, 8) if not (z == -8 and -1 < x < 5)] + [(x, 9, z) for z in range(-7, 8) for x in (-10, 17)] + [(x, 9, z) for x in (-1, 5) for z in range(-12, -8)] + [(x, 9, -12) for x in range(-1, 6) if x != 2])
# ================================================================ 2 the hull, the cab and the reactor
NOW = 2
box(-8, 9, -6, 14, 15, 6, 'steel_hull', True); box(-8, 9, -6, 14, 9, 6, 'dark_hull', True); box(-8, 13, -6, 14, 13, 6, 'orange_hull', True); box(-8, 16, -6, 14, 16, 6, 'deck_plating')
for x in range(-8, 15):
    for z in (-6, 6): force(x, 16, z, 'orange_hull')
    if x % 4 != 2 and -8 < x < 14:
        for z in (-6, 6): force(x, 11, z, 'hull_window'); force(x, 14, z, 'plasma_hull') if x % 4 == 0 else None
for z in range(-6, 7):
    for x in (-8, 14): force(x, 16, z, 'orange_hull')
for x, y, z in ((-8, 9, -6), (14, 9, -6), (-8, 9, 6), (14, 9, 6)): line((x, y, z), (x, 15, z), 'yellow_hull', force)
box(1, 9, -6, 3, 11, -6, None); [force(x, 12, -6, 'hazard_hull') for x in range(0, 5)]                                                          # the door
for x in (-5, 0, 5, 10):
    for z in (-3, 3): force(x, 16, z, 'deck_light')
for y in range(9, 17): force(12, y, -5, 'rig_ladder', facing='south')
rails([(x, 17, z) for x in range(-8, 15) for z in (-6, 6)] + [(x, 17, z) for z in range(-5, 6) for x in (-8, 14)])
box(-9, 17, 2, -4, 17, 6, 'dark_hull'); box(-9, 18, 2, -4, 20, 6, 'yellow_hull', True); box(-9, 21, 2, -4, 21, 6, 'dark_hull')                         # the cab, looking at the wheel
for y in (19, 20):
    for z in range(3, 6): force(-9, y, z, 'hull_window')
    for x in range(-8, -4): force(x, y, 6, 'hull_window'); y == 19 and force(x, y, 2, 'hull_window')
box(-5, 18, 2, -5, 19, 2, None); force(-5, 17, 1, 'deck_stairs', facing='south'); force(-8, 18, 4, 'worldeater_terminal', facing='east'); force(-8, 18, 3, 'dark_hull_slab', type='top'); force(-8, 18, 5, 'dark_hull_slab', type='top'); force(-6, 20, 4, 'deck_light') if False else None
BALL = (6, 21, 0)
for a in range(-4, 5):
    for b in range(-4, 5):
        for c in range(-4, 5):
            r = math.sqrt(a * a + b * b + c * c)
            if 2.6 < r <= 3.6: force(6 + a, 21 + b, c, 'dark_hull' if b == 0 or a == 0 and c % 2 == 0 and abs(b) > 2 else 'plasma_hull')
for a, b in disc(6, 0, 3.4, 2.2): put(a, 17, b, 'dark_hull')
for q in range(0, 360, 60): x, z = 6 + 4.4 * math.cos(math.radians(q)), 4.4 * math.sin(math.radians(q)); line((x, 17, z), (x, 22, z), 'steel_truss')
for q in range(0, 360, 12): put(round(6 + 4.4 * math.cos(math.radians(q))), 21, round(4.4 * math.sin(math.radians(q))), 'dark_hull')
# ================================================================ 3 the boom, the wheel and the belt
NOW = 3
WX, WY = -27, 7
for z in (-4, 4):
    for d in (0, 2): line((WX, WY + d, z), (-9, 13 + d, z), 'orange_truss')
    for k in range(0, 19, 3): y = round(k / 3) + WY; put(WX + k, y + 1, z, 'orange_truss')
    box(WX - 1, WY - 1, z, WX + 1, WY + 1, z, 'yellow_hull'); force(WX, WY, z, 'dark_hull')
for k in range(10, 19, 4): line((WX + k, round(k / 3) + WY + 2, -4), (WX + k, round(k / 3) + WY + 2, 4), 'orange_truss')
for x in range(-17, -8):
    for z in (-1, 0, 1): put(x, 13, z, 'dark_hull')
    for z in (-2, 2): put(x, 14, z, 'safety_rail')
box(-8, 14, -1, -8, 15, 1, None)
for x in range(-8, 14):
    for z in (-1, 0, 1): force(x, 13, z, 'dark_hull')
for x in (-4, 3, 10):
    for z in (-1, 1): line((x, 9, z), (x, 12, z), 'steel_truss')
# the part that turns, from the middle of its axle; it lies in x and y
def wheel(x, y, z, b, **s): WHEEL.append((x, y, z, b + (f'[{rot(s)}]' if s else '')))
for x in range(-8, 9):
    for y in range(-8, 9):
        r = math.hypot(x, y); q = (math.degrees(math.atan2(y, x)) + 360) % 30; hoop = 5.4 < r <= 6.5
        for z in (-1, 0, 1):
            if hoop and z: wheel(x, y, z, 'steel_hull')
            elif 6.5 < r <= 8.3 and (q < 11): wheel(x, y, z, 'yellow_hull' if z else 'coreglass_block' if False else 'dark_hull')
            elif r <= 1.6: wheel(x, y, z, 'yellow_hull' if r > .5 else 'plasma_hull')
        if 1.6 < r <= 5.4 and min(abs(x), abs(y), abs(abs(x) - abs(y)) * .8) < .6: wheel(x, y, 0, 'orange_hull')
for z in (-3, -2, 2, 3): wheel(0, 0, z, 'steel_hull')
# ================================================================ 4 the crown: mast, stays, counterweight, thrusters, and the way out for the ore
NOW = 4
for y in range(17, 33):
    n = 1 if y < 26 else 0
    for a in (-n, n):
        for c in (-n, n): put(-1 + a, y, c, 'orange_truss')
    if n and y % 4 == 1: [put(-1 + a, y, c, 'orange_truss') for a in (-1, 0, 1) for c in (-1, 0, 1) if a or c]
box(-2, 33, -1, 0, 33, 1, 'yellow_hull'); put(-1, 34, 0, 'warning_light')
for z in (-4, 4): line((-2, 32, z / 4), (-18, 13, z), 'rig_pipe', axis='y'); line((0, 32, z / 4), (22, 23, z * .75), 'rig_pipe', axis='x')
for z in (-3, 3):
    line((13, 17, z), (23, 20, z), 'orange_truss'); line((13, 19, z), (23, 22, z), 'orange_truss')
    for x in (14, 17, 20): line((x, 17 + (x - 13) // 3, z), (x, 19 + (x - 13) // 3, z), 'orange_truss')
box(22, 18, -4, 28, 24, 4, 'dark_hull'); box(22, 20, -4, 28, 20, 4, 'yellow_hull', True); box(22, 23, -4, 28, 23, 4, 'yellow_hull', True); box(24, 21, -4, 26, 22, -4, 'hazard_hull'); box(24, 21, 4, 26, 22, 4, 'hazard_hull'); put(25, 25, 0, 'warning_light')
box(14, 13, -1, 14, 15, 1, None)
for z in (-2, 2): line((15, 13, z - 1), (29, 5, z - 6), 'yellow_truss')
for d in (-1, 0, 1): line((14, 13, d), (29, 5, d - 6), 'dark_hull')
for x in (20, 26): t = (x - 14) / 15; y = round(13 - 8 * t); line((x, y - 1, round(-6 * t)), (x, 0, round(-6 * t)), 'steel_truss')
box(27, 0, -10, 32, 4, -5, 'orange_hull', True); box(27, 4, -10, 32, 4, -5, 'yellow_hull', True); box(28, 0, -9, 31, 2, -6, 'dark_hull'); box(28, 3, -9, 31, 3, -6, 'deck_grating')
JETS = [(-13, -6), (-13, 6), (20, -6), (20, 6)]
for x, z in JETS:
    s = 1 if x > 0 else -1; line((x - 2 * s, 7, z), (x, 7, z), 'orange_hull'); line((x - 3 * s, 7, z), (x - 2 * s, 7, z), 'orange_hull')
    for a, b in disc(x, z, 1.5): force(a, 7, b, 'dark_hull'); force(a, 6, b, 'steel_hull')
    for a, b in disc(x, z, 1.1): force(a, 5, b, 'plasma_hull')
    put(x, 8, z, 'yellow_hull')
# ================================================================ the add-ons
def deck(n): global NOW; NOW = DECKS[n]
def socket(x, y, z, f, n): force(x, y, z, 'worldeater_socket', facing=f, room=n)
deck('air')                                                                                      # a cabin behind the stern, south of the chute, with tanks on its roof
box(18, 8, 2, 23, 8, 8, 'deck_plating'); box(18, 9, 2, 23, 12, 8, 'white_hull', True); box(18, 12, 2, 23, 12, 8, 'white_hull'); [put(17, 9, z, None) for z in (4, 5, 6)]; box(18, 9, 5, 18, 10, 5, None)
for x in (20, 21): force(x, 10, 2, 'hull_window'); force(x, 10, 8, 'hull_window')
for z in (4, 5, 6): force(23, 10, z, 'hull_window')
socket(22, 9, 3, 'south', 'air'); force(22, 9, 7, 'red_hull_slab', type='bottom'); force(21, 9, 7, 'white_hull_slab', type='bottom'); force(20, 12, 5, 'deck_light')
for z in (3, 6): line((19, 13, z), (22, 13, z), 'teal_hull'); line((19, 13, z + 1), (22, 13, z + 1), 'white_hull')
deck('cooler')                                                                                   # fins beside the reactor
for z in range(-4, 5, 2): box(11, 17, z, 13, 20, z, 'teal_hull')
for z in range(-3, 4, 2): box(12, 17, z, 12, 19, z, 'white_hull')
line((11, 21, -4), (11, 21, 4), 'rig_pipe', axis='z'); line((13, 21, -4), (13, 21, 4), 'rig_pipe', axis='z'); socket(11, 18, 3, 'west', 'cooler') if False else None
force(11, 18, 4, 'worldeater_socket', facing='west', room='cooler')
deck('sorter')                                                                                   # inside, on the south wall: screens one over the other
box(-1, 9, 3, 3, 9, 5, 'dark_hull'); box(-1, 10, 4, 3, 11, 5, 'teal_hull'); [force(x, 10, 4, 'deck_grating') for x in (-1, 0, 2, 3)]; box(-1, 12, 3, 3, 12, 5, 'steel_hull_slab', type='bottom'); socket(1, 10, 4, 'north', 'sorter'); line((1, 13, 2), (1, 13, 4), 'dark_hull')
deck('crusher')
box(6, 9, 3, 11, 9, 5, 'dark_hull'); box(6, 10, 4, 11, 12, 5, 'red_hull'); [force(x, 11, 4, 'hazard_hull') for x in (6, 7, 10, 11)]; [force(x, 12, 4, 'steel_hull') for x in (7, 8, 9, 10)]; socket(8, 10, 4, 'north', 'crusher'); line((8, 13, 2), (8, 13, 4), 'dark_hull')
deck('teeth')                                                                                    # a workshop hanging off the south side
box(-3, 8, 9, 5, 8, 14, 'deck_plating'); box(-3, 9, 9, 5, 12, 14, 'white_hull', True); box(-3, 12, 9, 5, 12, 14, 'orange_hull'); box(0, 9, 8, 2, 9, 8, None); box(1, 9, 9, 1, 10, 9, None)
for x in (-1, 0, 2, 3): force(x, 10, 14, 'hull_window')
for z in (11, 12): force(-3, 10, z, 'hull_window'); force(5, 10, z, 'hull_window')
for x in range(-2, 5): force(x, 9, 13, 'steel_hull_slab', type='top')
force(1, 9, 13, 'orange_hull'); force(1, 10, 13, 'worldeater_socket', facing='north', room='teeth'); force(1, 12, 11, 'deck_light')
for x in (-3, 5): line((x, 8, 13), (x, 6, 8), 'steel_truss')
deck('relay')                                                                                    # the sender: a dish on a small house at the north side
box(8, 8, -13, 13, 8, -9, 'deck_plating'); box(8, 9, -13, 13, 11, -9, 'teal_hull', True); box(8, 12, -13, 13, 12, -9, 'dark_hull'); box(10, 9, -8, 11, 9, -8, None); box(10, 9, -9, 10, 10, -9, None)
for x in (9, 10, 11, 12): force(x, 10, -13, 'hull_window')
socket(12, 9, -12, 'south', 'relay'); force(9, 9, -12, 'plasma_hull'); force(9, 10, -12, 'steel_truss'); force(11, 12, -11, 'deck_light')
for y in (13, 14): put(10, y, -11, 'steel_truss')
for a, b in disc(10, -11, 2.4): put(a, 15 if math.hypot(a - 10, b + 11) < 1.6 else 16, b, 'white_hull')
put(10, 16, -11, 'steel_truss'); put(10, 17, -11, 'plasma_hull')
deck('lens')                                                                                     # a great eye under the chassis, and its console on the floor above it
for y, r, b in ((7, 2.9, 'dark_hull'), (6, 2.9, 'yellow_hull'), (5, 2.4, 'dark_hull')): [force(a, y, c, b) for a, c in disc(-4, 0, r, 1.6)]
for a, c in disc(-4, 0, 1.6): force(a, 6, c, 'coreglass_block'); force(a, 8, c, 'hull_window')
box(-7, 9, -5, -5, 9, -3, 'dark_hull'); force(-6, 9, -3, 'dark_hull') ; force(-6, 10, -4, 'worldeater_socket', facing='south', room='lens'); force(-6, 9, -3, None); force(-5, 9, -3, None); force(-7, 9, -3, None)
def join():
    """handrails join up with each other and with what stands beside them"""
    base = {**CELL, **{k: v[1] for k, v in UNDER.items()}}
    def rail(x, y, z):
        def on(a, c): k = base.get((x + a, y, z + c)); return str(bool(k) and not k.startswith(('worldeater_port', 'rig_ladder', 'deck_stairs'))).lower()
        return 'safety_rail[' + rot({'north': on(0, -1), 'south': on(0, 1), 'west': on(-1, 0), 'east': on(1, 0)}) + ']'
    for k, b in list(CELL.items()):
        if b == 'safety_rail': CELL[k] = rail(*k)
    for k, (n, b) in UNDER.items():
        if b == 'safety_rail': UNDER[k] = (n, rail(*k))
join()
PARTS = [{'excavator_frame': 16, 'leg_casing': 64, 'steel_hull': 64, 'deck_plating': 64, 'mooring_line': 16, 'abyssal_processor': 1}, {'excavator_frame': 16, 'steel_hull': 128, 'plasma_hull': 32, 'cold_core': 1, 'heat_exchanger': 8, 'battery_bank': 4, 'high_pressure_pipe': 32, 'abyssal_processor': 2},
 {'boom_section': 16, 'digger_bucket': 12, 'wheel_hub': 1, 'hydraulic_piston': 16, 'motor': 16, 'abyssal_processor': 2}, {'plasma_jet': 4, 'boom_section': 16, 'skysteel_plate': 32, 'dark_hull': 64, 'excavator_frame': 16, 'dense_cell': 16, 'abyssal_processor': 4},
 {'white_hull': 48, 'hull_window': 8, 'filter': 4, 'pressure_circuit': 2}, {'teal_hull': 48, 'heat_exchanger': 4, 'rig_pipe': 16, 'pressure_circuit': 2}, {'teal_hull': 24, 'motor': 4, 'filter': 8, 'dusk_processor': 1}, {'red_hull': 32, 'motor': 8, 'shadesteel_gear': 8, 'dusk_processor': 1},
 {'white_hull': 64, 'deck_plating': 32, 'parts_bench': 1, 'bearing': 8, 'dusk_processor': 1}, {'teal_hull': 48, 'star_shard': 16, 'memory_chip': 8, 'relay_pad': 1, 'abyssal_processor': 1}, {'coreglass_block': 1, 'hull_window': 8, 'skysteel_plate': 8, 'abyssal_processor': 1}]
def write(path='src/main/resources/worldeater.json'):
    for (x, y, z), b in CELL.items():                                                             # nothing may stand before the screen of a console
        if 'worldeater_socket' in b: a, c = {'n': (0, -1), 's': (0, 1), 'w': (-1, 0), 'e': (1, 0)}[b.split('facing=')[1][0]]; assert (x + a, y, z + c) not in CELL, ('in front of a console', b, CELL[x + a, y, z + c])
    lost = [v[1] for q, v in UNDER.items() if not v[1].startswith('safety_rail')]; assert len(lost) <= 12, ('a room runs through the machine', lost)
    pal = sorted({*CELL.values(), *(v[1] for v in UNDER.values()), *(j[3] for j in WHEEL)}); ix = {b: n for n, b in enumerate(pal)}; assert len(pal) < 256; st = []
    for s in range(1, 12):
        mine = {**{k: CELL[k] for k, v in STAGE.items() if v == s}, **{k: b for k, (n, b) in UNDER.items() if n == s}}; q = sorted(mine, key=lambda k: (k[1], math.hypot(k[0], k[2]), k)); assert all((x, z) != (CX, CZ) for x, y, z in q)
        assert all(abs(x - CX) <= 40 and -4 <= z - CZ <= 32 for x, y, z in q); st.append(base64.b64encode(bytes(v & 255 for x, y, z in q for v in (x - CX, y, z - CZ, ix[mine[x, y, z]]))).decode())
    jet = {f'jet{k}': [x - CX, 5, z - CZ] for k, (x, z) in enumerate(JETS)}
    json.dump({'palette': pal, 'stages': st, 'foot': [], 'jib': [[x, y, z, ix[b]] for x, y, z, b in WHEEL], 'side': 40, 'far': 32, 'corners': [[-37 - CX, 0, -15 - CZ], [33 - CX, 0, 15 - CZ]], 'legs': [[x - CX, 0, z - CZ] for x, z in LEGS], 'wheel': [WX - CX, WY, -CZ], 'ball': [BALL[0] - CX, BALL[1], -CZ], 'belt': [-17 - CX, 14, -CZ], 'chute': [14 - CX, 14, -CZ], **jet,
      'parts': [{'ironstar:' + k: v for k, v in p.items()} for p in PARTS]}, open(path, 'w', newline='\n'), separators=(',', ':'))
    return [sum(v == s for v in STAGE.values()) for s in range(1, 12)], len(WHEEL), len(UNDER), len(pal)
if __name__ == '__main__': print(write())
