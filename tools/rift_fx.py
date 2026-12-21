"""The Rift's swirl: what dw_hollow_rift.js spawns each tick, and a simulation of how Minecraft's dust and portal
particles then behave (lifetime, size, colour shift, sprite), for the in-game-looking preview.
Coordinates: the gate's plane is x = PX; (y, z) around the centre (CY, CZ)."""
import math, random

def spawns(t, rng, R=3.8):
    """-> [(kind, (dx, dy, dz) offset from the gate centre, scale, colours)]; kinds: 'dust' (from, to) or 'portal'.
    dx is across the gate's plane: just in front of the black disc on either side (alternate ticks)."""
    out = []
    side = 0.18 if t % 2 == 0 else -0.18
    for arm in range(3):                                             # three bright spiral arms turning slowly
        for i in range(14):
            s = (i + 1) / 14; r = 0.35 + (R - 0.35) * s
            a = arm * math.tau / 3 + 2.6 * s - 0.09 * t
            inner = (1.0, 0.80, 1.0); outer = (0.62, 0.20, 0.95)
            c = tuple(inner[k] + (outer[k] - inner[k]) * s for k in range(3))
            out.append(('dust', (side, r * math.sin(a), r * math.cos(a)), 1.7 - 0.8 * s, (c, (0.30, 0.05, 0.55))))
    for _ in range(6):                                               # violet haze drifting in the void
        a = rng.uniform(0, math.tau); r = R * math.sqrt(rng.random())
        out.append(('dust', (side * 1.3, r * math.sin(a), r * math.cos(a)), 2.6, ((0.32, 0.08, 0.55), (0.10, 0.0, 0.20))))
    for j in range(8):                                               # a glowing ring round the heart
        a = j * math.tau / 8 + 0.2 * t
        out.append(('dust', (side, 0.6 * math.sin(a), 0.6 * math.cos(a)), 1.2, ((1.0, 0.9, 1.0), (0.7, 0.3, 1.0))))
    if t % 2 == 0:
        for _ in range(5): out.append(('portal', (0, 0, 0), 1.3, None))          # motes drawn in from all round
    if t % 3 == 0:
        for _ in range(6):                                           # sparks along the rim
            a = rng.uniform(0, math.tau)
            out.append(('dust', (side, (R + 0.25) * math.sin(a), (R + 0.25) * math.cos(a)), 1.0, ((0.85, 0.45, 1.0), (0.35, 0.05, 0.60))))
    return out


class Sim:
    """particles as the client runs them (ClientLevel, DustParticleBase, PortalParticle in 1.21.1)"""
    def __init__(self, PX, CY, CZ, seed=1):
        self.P = (PX, CY, CZ); self.rng = random.Random(seed); self.parts = []
    def tick(self, t):
        rng = self.rng
        for kind, (dx, dy, dz), sc, cols in spawns(t, rng):
            x, y, z = self.P[0] + dx, self.P[1] + dy, self.P[2] + dz
            if kind == 'dust':
                life = max(1, int(int(8.0 / (rng.random() * 0.8 + 0.2)) * sc))
                q = 0.1 * (rng.random() * 0.5 + 0.5) * 2 * 0.75 * sc
                # Particle(): random kick, normalised, then *0.1 for dust; drifts a little and slows (friction 0.96)
                vx, vy, vz = (rng.uniform(-0.4, 0.4) for _ in range(3))
                n = math.sqrt(vx * vx + vy * vy + vz * vz) or 1; sp = (rng.random() + rng.random() + 1.0) * 0.15
                vel = [vx / n * sp * 0.4 * 0.1, (vy / n * sp * 0.4 + 0.1) * 0.1, vz / n * sp * 0.4 * 0.1]
                self.parts.append(dict(k='dust', p=[x, y, z], v=vel, age=0, life=life, q=q, c=cols))
            else:
                # sendParticles(count>0): velocity = gaussian * speed on each axis; PortalParticle flies from pos+vel back to pos
                vel = (rng.gauss(0, 1) * sc * 0.35, rng.gauss(0, 1) * sc, rng.gauss(0, 1) * sc)
                j = rng.random() * 0.6 + 0.4
                self.parts.append(dict(k='portal', s=(x, y, z), v=vel, age=0, life=int(rng.random() * 10) + 40,
                                       q=0.1 * (rng.random() * 0.2 + 0.5), c=(j * 0.9, j * 0.3, j), spr=rng.randrange(8)))
        for p in self.parts:
            p['age'] += 1
            if p['k'] == 'dust':
                for i in range(3): p['p'][i] += p['v'][i]; p['v'][i] *= 0.96
        self.parts = [p for p in self.parts if p['age'] < p['life']]
    def sprites(self):
        """-> [(pos, side_blocks, rgba, sprite_index)]"""
        out = []
        for p in self.parts:
            f = p['age'] / p['life']
            if p['k'] == 'dust':
                c0, c1 = p['c']; k = (p['age']) / (p['life'] + 1)
                c = tuple(c0[i] + (c1[i] - c0[i]) * k for i in range(3))
                idx = min(7, int(p['age'] * 8 / (p['life'] + 1)))        # SpriteSet.get(age, lifetime): generic_7 .. generic_0 as it ages
                out.append((tuple(p['p']), 2 * p['q'], tuple(int(255 * v) for v in c) + (255,), 7 - idx))
            else:
                g = -f + f * f * 2; g = 1 - g
                pos = tuple(p['s'][i] + p['v'][i] * g for i in range(3))
                h = 1 - f; h = 1 - h * h
                out.append((pos, 2 * p['q'] * h, tuple(int(255 * v) for v in p['c']) + (255,), p['spr']))
        return out
