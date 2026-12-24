"""Writes the board into the app's assets. From the root of the repository:

blender -b --factory-startup --python-exit-code 1 -P design/blender/scripts/board.py

One unit is a cell, 0.2 / 7 m in AR. The board is 7 x 7 units around the origin, and nothing may stick out of them:
SceneView scales the model on its longest side, so it would shrink the cells away from the pawns.
"""

import re
import sys
import tempfile
from pathlib import Path

sys.dont_write_bytecode = True
sys.path.insert(0, str(Path(__file__).parent))

import addon_utils  # noqa: E402
import bpy  # noqa: E402

import kit  # noqa: E402

COLUMNS = 7
MIDDLE = COLUMNS // 2

BASE_TOP = 0.25
RIM_LOW, RIM_HIGH = 0.31, 0.39
TILE_TOP = 0.4  # BOARD_TILE_TOP in ArBoard.kt: where the pawns stand
PICTOGRAM_LIFT = 0.012
PICTOGRAM_SIZE = 0.52
BULBS_PER_SIDE = 12

PINK, CYAN, GREEN, ORANGE = "#FF3EA5", "#1FE5FF", "#B4FF39", "#FF6A3D"

# The path, as in BoardConfig.kt: ModelAssetsTest checks that they match.
CELLS = {
    8: "START", 9: "TIKTOK", 10: "CHANCE", 11: "VPN", 12: "HACKER",
    15: "BLOCK_PLAYER", 19: "FACEBOOK",
    22: "CHANCE", 26: "CHANCE",
    29: "YOUTUBE", 33: "BLOCK_CONTENT",
    36: "HACKER", 37: "BROKEN_ROUTER", 38: "CHANCE", 39: "WHATSAPP", 40: "HACKER",
}  # fmt: skip

# The pictogram in res/drawable and the colour of every type of cell.
TYPES = {
    "START": ("ic_start", PINK),
    "VPN": ("ic_vpn", PINK),
    "TIKTOK": ("ic_tiktok", CYAN),
    "FACEBOOK": ("ic_facebook", CYAN),
    "YOUTUBE": ("ic_youtube", CYAN),
    "WHATSAPP": ("ic_whatsapp", CYAN),
    "CHANCE": ("ic_chance", GREEN),
    "HACKER": ("ic_hacker", ORANGE),
    "BLOCK_PLAYER": ("ic_block_player", ORANGE),
    "BLOCK_CONTENT": ("ic_stop", ORANGE),
    "BROKEN_ROUTER": ("ic_broken_router", ORANGE),
}


def pictogram(icon, mat, at):
    """The shape of a vector drawable, flat and facing up."""
    xml = (kit.APP / f"res/drawable/{icon}.xml").read_text(encoding="utf-8")
    side = float(re.search(r'viewportWidth="([\d.]+)"', xml).group(1))
    paths = re.findall(r'pathData="([^"]+)"', xml)
    # The frame tells how large the drawable is once imported.
    frame = f"M0 0H{side}V{side}H0z"
    svg = "".join(f'<path d="{d}"/>' for d in [frame, *paths])
    with tempfile.TemporaryDirectory() as folder:
        file = Path(folder) / f"{icon}.svg"
        file.write_text(f'<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 {side} {side}">{svg}</svg>', encoding="utf-8")
        before = set(bpy.data.objects)
        bpy.ops.import_curve.svg(filepath=str(file))
    first, *shapes = sorted(set(bpy.data.objects) - before, key=lambda o: o.name)
    corners = [first.matrix_world @ first.data.splines[0].bezier_points[i].co for i in (0, 2)]
    center = (corners[0] + corners[1]) / 2
    scale = PICTOGRAM_SIZE / abs(corners[1].x - corners[0].x)
    bpy.data.objects.remove(first)
    for shape in shapes:
        shape.data.resolution_u = 8
        shape.data.materials.clear()
        shape.data.materials.append(mat)
        shape.scale *= scale
        shape.location = (at[0] - center.x * scale, at[1] - center.y * scale, TILE_TOP + PICTOGRAM_LIFT)
    return shapes


def cell(index, kind, tile, neons):
    row, column = divmod(index, COLUMNS)
    at = (column - MIDDLE, MIDDLE - row)
    icon, color = TYPES[kind]
    return kit.join(
        [
            kit.loft(kit.slab(0.46, 0.21, BASE_TOP - 0.02, RIM_LOW, 0.02), tile, at=at),
            kit.loft(kit.slab(0.45, 0.2, RIM_LOW - 0.02, RIM_HIGH, 0.02), neons[color], at=at),
            kit.loft(kit.slab(0.39, 0.14, RIM_HIGH - 0.03, TILE_TOP, 0.01), tile, at=at),
            *pictogram(icon, neons[color], at),
        ],
        f"cell_{index}_{kind}",
    )


def bulb_centers():
    """Clockwise along the middle of the outer ring of cells."""
    for side in range(4):
        for i in range(BULBS_PER_SIDE):
            x, y = -MIDDLE + 2 * MIDDLE * i / BULBS_PER_SIDE, MIDDLE
            for _ in range(side):
                x, y = y, -x
            yield x, y


def bulbs(lit, unlit):
    dome = [(r, r, BASE_TOP - 0.02 + z * 0.9) for z, r in kit.arc(0.1)[:-1]]
    return [kit.loft(dome, unlit if i % 2 else lit, sides=4, steps=5, at=at) for i, at in enumerate(bulb_centers())]


def logotype(mat):
    curve = bpy.data.curves.new("logotype", "FONT")
    curve.body = "Cyberopoli"
    curve.font = bpy.data.fonts.load(str(kit.APP / "res/font/bungee_regular.ttf"))
    curve.align_x, curve.align_y = "CENTER", "CENTER"
    curve.size = 0.42
    curve.resolution_u = 4
    curve.materials.append(mat)
    obj = bpy.data.objects.new("logotype", curve)
    obj.location = (0, 0, BASE_TOP + PICTOGRAM_LIFT)
    bpy.context.scene.collection.objects.link(obj)
    return obj


kit.start()
addon_utils.enable("io_curve_svg")
# Mostly metal, or the reflections of a lit room would turn the dark board grey.
base = kit.material("base", "#120B19", roughness=0.6, metallic=0.8)
tile = kit.material("tile", "#2E2737", roughness=0.5, metallic=0.8)
bulb = kit.material("bulb", "#FFE08A", glow=True)
neons = {color: kit.material(f"neon_{name}", color, glow=True) for name, color in (("pink", PINK), ("cyan", CYAN), ("green", GREEN), ("orange", ORANGE))}

for index, kind in CELLS.items():
    cell(index, kind, tile, neons)
kit.join(
    [
        kit.loft(kit.slab(COLUMNS / 2, 0.63, 0.0, BASE_TOP, 0.08), base, steps=10),
        kit.loft(kit.tube(3.3, 0.45, BASE_TOP, 0.05), neons[PINK], steps=10, ring_shaped=True),
        *bulbs(bulb, tile),
        logotype(neons[PINK]),
    ],
    "cabinet",
)
kit.export("board2.glb")
