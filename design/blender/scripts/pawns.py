"""Writes the five pawns into the app's assets. From the root of the repository:

blender -b --factory-startup --python-exit-code 1 -P design/blender/scripts/pawns.py

One unit is 20 mm in AR. A pawn is one unit tall, its base 0.6 wide, and its origin is the middle of the base.
"""

import math
import sys
from pathlib import Path

sys.dont_write_bytecode = True
sys.path.insert(0, str(Path(__file__).parent))

import kit  # noqa: E402

ROUND = {"sides": 8, "steps": 4}  # 32 points: a circle
INK = "#14091F"

TOP = 1.0


def circles(profile):
    return [(r, r, z) for r, z in profile]


def body(neck):
    """A bell, from the foot to a collar under the head, which starts at `neck`."""
    bell = []
    for i in range(13):
        t = i / 12
        bell.append((0.095 + 0.14 * (0.5 + 0.5 * math.cos(math.pi * t)), 0.09 + (neck - 0.15) * t))
    collar = [(0.11, -0.058), (0.145, -0.053), (0.16, -0.035), (0.16, -0.02), (0.145, -0.002), (0.11, 0.005)]
    return circles(bell + [(r, neck + dz) for r, dz in collar])


def hexagon(neck, mat):
    # Low and wide, or from the side it would look like the cube.
    return kit.loft(kit.slab(0.25, 0.06, neck, TOP, 0.06, bottom_bevel=0.06), mat, sides=6, steps=3)


def triangle(neck, mat):
    # From a wide base with rounded edges to a blunt tip.
    base = [(0.12, 0.04, neck), (0.148, 0.055, neck + 0.012), (0.158, 0.06, neck + 0.04), (0.152, 0.058, neck + 0.07)]
    tip = [(0.032, 0.028, TOP - 0.03), (0.022, 0.02, TOP - 0.008), (0.006, 0.005, TOP)]
    return kit.loft(base + tip, mat, sides=3, steps=6)


def circle(neck, mat):
    radius = (TOP - neck) / 2 + 0.01
    turns = [math.pi * i / 16 for i in range(17)]
    return kit.loft(circles([(radius * math.sin(t), TOP - radius - radius * math.cos(t)) for t in turns]), mat, **ROUND)


def diamond(neck, mat):
    # Its lower tip is hidden in the collar, so it does not look balanced on a pin.
    low, middle = neck - 0.06, 0.755
    half = 0.2
    edge = [(half - 0.015, middle - 0.035), (half, middle - 0.012), (half, middle + 0.012), (half - 0.015, middle + 0.035)]
    profile = [(0.02, low), *edge, (0.02, TOP - 0.008), (0.006, TOP)]
    return kit.loft([(a, min(0.03, a * 0.8), z) for a, z in profile], mat, steps=4)


def square(neck, mat):
    return kit.loft(kit.slab(0.205, 0.06, neck, TOP, 0.055, bottom_bevel=0.055), mat, steps=4)


# The colour and the shape of every player, as in PlayerColorUtils.kt, and where the head starts.
PAWNS = {
    "purple": ("#6D00C0", hexagon, 0.68),
    "red": ("#E50019", triangle, 0.55),
    "green": ("#00D865", circle, 0.55),
    "yellow": ("#FDD400", diamond, 0.57),
    "blue": ("#008CDC", square, 0.58),
}

for name, (color, head, neck) in PAWNS.items():
    kit.start()
    plastic = kit.material("plastic", color, roughness=0.25)
    neon = kit.material("neon", color, glow=True)
    ink = kit.material("ink", INK, roughness=0.25)
    kit.join(
        [
            kit.loft(kit.slab(0.28, 0.28, 0.0, 0.1, 0.04), ink, **ROUND),
            kit.loft(kit.tube(0.276, 0.276, 0.05, 0.024), neon, ring_shaped=True, **ROUND),
            kit.loft(body(neck), plastic, **ROUND),
            head(neck, plastic),
        ],
        "pawn",
    )
    kit.export(f"{name}_pawn.glb")
