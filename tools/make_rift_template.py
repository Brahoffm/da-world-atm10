"""Writes data/dwquests/structure/rift.nbt: a 64x40x64 GameTest space with a smooth-stone floor (the boss tests' arena)."""
import gzip, struct, sys
W, H = 64, 40
def s(x): b = x.encode(); return struct.pack(">H", len(b)) + b
def tag(t, name, payload): return bytes([t]) + s(name) + payload
def i(n): return struct.pack(">i", n)
def ilist(name, vals): return tag(9, name, bytes([3]) + i(len(vals)) + b"".join(i(v) for v in vals))
def compound(items): return b"".join(items) + b"\x00"
blocks = [compound([ilist("pos", [x, 0, z]), tag(3, "state", i(0))]) for x in range(W) for z in range(W)]
root = compound([
    ilist("size", [W, H, W]),
    tag(9, "palette", bytes([10]) + i(1) + compound([tag(8, "Name", s("minecraft:smooth_stone"))])),
    tag(9, "blocks", bytes([10]) + i(len(blocks)) + b"".join(blocks)),
    tag(9, "entities", bytes([10]) + i(0)),
    tag(3, "DataVersion", i(3955)),
])
open(sys.argv[1], "wb").write(gzip.compress(tag(10, "", root)))
