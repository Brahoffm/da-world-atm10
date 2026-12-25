"""How the craft tabs flow: what hangs on what, and where each quest stands.
quest_flow.json says which quest items go into which (from the real recipes), and which metals exist in several mods."""
import json, math, os
DATA = json.load(open(os.path.join(os.path.dirname(os.path.abspath(__file__)), 'quest_flow.json'), encoding='utf-8'))

def items(q):
    if q[3] == 'check': return []
    out = [i for w in q[3] if not (w[0] if isinstance(w, tuple) else w).startswith(('kill ', 'place ', 'comb ')) for i in (w[0] if isinstance(w, tuple) else w).replace('any ', '').split() if i[0] != '#']
    return out

def q_kill(q): return q[3][0][0] if q[3] != 'check' and isinstance(q[3][0], tuple) and q[3][0][0].startswith('kill ') else None

def link(parts, Q, own, first):
    """parts: [[key, ...], ...]; own: links the author set by hand. Returns key -> the one quest it hangs on, by recipe where there is one"""
    up = {}; seen = [first]
    def made(k, among):                       # the latest of the earlier quests that this one is really made from
        if q_kill(Q[k]): return next((o for o in reversed(among) if q_kill(Q[o]) == q_kill(Q[k])), None)       # more of the same
        need = {x for i in items(Q[k]) for x in DATA['made'].get(i, [])}
        return next((o for o in reversed(among) if o != first and need & set(items(Q[o]))), None)
    for part in parts:
        head = part[0]; stone = head
        up[head] = own.get(head) or made(head, seen) or first; seen.append(head); here = [head]
        for k in part[1:]:
            up[k] = own.get(k) or made(k, here) or stone
            if Q[k][8]: stone = k             # a big one: what follows hangs on it
            here.append(k); seen.append(k)
    return up

def tree(k, kids):
    """a part, growing upwards from k: {key: (across, up)}"""
    out = {k: (0.0, 0.0)}; leaves = [c for c in kids.get(k, []) if not kids.get(c)]; blocks = []
    for c in kids.get(k, []):
        if kids.get(c): blocks.append(tree(c, kids))
    if leaves:                                # a bunch: rows that stand between each other, so every line can be seen
        n = len(leaves); wide = 1 if n == 1 else 3 if n <= 7 else 4 if n <= 11 else 5; b = {}; row = 0
        while leaves:
            here = leaves[:wide + row % 2]; leaves = leaves[len(here):]
            for i, c in enumerate(here): b[c] = ((i - (len(here) - 1) / 2) * 1.5, row * 1.3)
            row += 1
        blocks.insert(len(blocks) // 2, b)
    x = 0; done = []
    for b in blocks:
        lo = min(p[0] for p in b.values()); hi = max(p[0] for p in b.values()); done.append((b, x - lo)); x += hi - lo + 1.5
    mid = (x - 1.5) / 2
    if len(done) == 1: mid = done[0][1]       # straight on
    for b, at in done:
        for c, (u, v) in b.items(): out[c] = (u + at - mid, v + 1.6)
    return out

TURN = [lambda u, v: (u, -v), lambda u, v: (u, v), lambda u, v: (v, u), lambda u, v: (-v, u)]
def near(p, a, b):
    dx, dy = b[0] - a[0], b[1] - a[1]; L = dx * dx + dy * dy; t = max(0, min(1, ((p[0] - a[0]) * dx + (p[1] - a[1]) * dy) / L)) if L else 0
    return math.hypot(p[0] - a[0] - t * dx, p[1] - a[1] - t * dy)
def cross(a, b, c, d):
    s = lambda p, q, r: (q[0] - p[0]) * (r[1] - p[1]) - (q[1] - p[1]) * (r[0] - p[0])
    return s(a, b, c) * s(a, b, d) < -1e-9 and s(c, d, a) * s(c, d, b) < -1e-9

def place(parts, up, first):
    """each part is a small tree; put them one by one where they are close to what they hang on and in nobody's way"""
    P = {first: (0.0, 0.0)}; lines = []; every = []
    for part in parts:                        # what hangs on another part goes and stands there, with its own followers
        group = {}
        for k in part: group[k] = group[up[k]] if k != part[0] and up[k] in group else group.setdefault(k, k)
        every += [[k for k in part if group[k] == h] for h in dict.fromkeys(group.values())]
    parts = []
    while every:
        ready = next(p for p in every if p[0] not in up or up[p[0]] == first or any(up[p[0]] in d for d in parts)); every.remove(ready); parts.append(ready)
    for part in parts:
        head = part[0]; mine = set(part); kids = {}
        for k in part[1:]: kids.setdefault(up[k], []).append(k)
        T = tree(head, {a: b for a, b in kids.items() if a in mine}); assert set(T) == mine, (head, mine - set(T))
        o = P[up[head]]; inner = [(k, up[k]) for k in part[1:]]; best = None; taken = [(p, 2.8 if k == first else 1.7) for k, p in P.items()]; tries = []
        shapes = []
        for turn in TURN:
            S = {k: turn(*p) for k, p in T.items()}; shapes.append((S, (min(p[0] for p in S.values()), max(p[0] for p in S.values()), min(p[1] for p in S.values()), max(p[1] for p in S.values()))))
        ext = [min(p[0] for p in P.values()), max(p[0] for p in P.values()), min(p[1] for p in P.values()), max(p[1] for p in P.values())]
        for n, (S, box) in enumerate(shapes):
            for ix in range(-30, 31):
                for iy in range(-24, 25):
                    x, y = o[0] + ix * .75, o[1] + iy * .75; far = math.hypot(ix * .75, iy * .75)
                    if far < 1.6: continue
                    w = max(ext[1], x + box[1]) - min(ext[0], x + box[0]); h = max(ext[3], y + box[3]) - min(ext[2], y + box[2])
                    tries.append((far * .8 + w * .5 + h * .9, n, x, y))
        for cost, n, x, y in sorted(tries):
            if best and cost >= best[0]: break
            S = shapes[n][0]; at = {k: (u + x, v + y) for k, (u, v) in S.items()}
            if any(abs(a[0] - p[0]) < r and abs(a[1] - p[1]) < r for a in at.values() for p, r in taken): continue
            new = [(at[head], o)] + [(at[a], at[b]) for a, b in inner]
            cost += 4 * sum(near(p, *new[0]) < .75 for k, p in P.items() if k != up[head]) + 4 * sum(near(p, *new[0]) < .75 for k, p in at.items() if k != head)
            if best and cost >= best[0]: continue
            cost += 4 * sum(near(p, *l) < .75 for p in at.values() for l in lines) + 2.5 * sum(cross(*new[0], *l) for l in lines)
            if not best or cost < best[0]: best = (cost, at, new)
        assert best, head
        P.update(best[1]); lines += best[2]
    mx = (min(p[0] for p in P.values()) + max(p[0] for p in P.values())) / 2; my = (min(p[1] for p in P.values()) + max(p[1] for p in P.values())) / 2
    return {k: (round(x - mx, 2), round(y - my, 2)) for k, (x, y) in P.items()}
