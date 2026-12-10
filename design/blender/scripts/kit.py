"""Shapes, materials and glTF export shared by board.py and pawns.py (Blender 5.3)."""

import math
from pathlib import Path

import bmesh
import bpy
from mathutils import Matrix, Vector

ROOT = Path(__file__).resolve().parents[3]
APP = ROOT / "Cyberopoli/app/src/main"
MODELS = APP / "assets/models"

# How bright the neon parts are on the screen, out of 1. To be tuned on a phone in a lit room: above 0.8 SceneView washes
# their colour out.
NEON_BRIGHTNESS = 0.8

# Below this angle two faces are one rounded surface, above it there is an edge.
SMOOTH_ANGLE = math.radians(35)


def linear(color):
    """The linear value that glTF wants for a sRGB colour such as "#FF3EA5"."""
    channels = [int(color[i : i + 2], 16) / 255 for i in (1, 3, 5)]
    return (*(c / 12.92 if c <= 0.04045 else ((c + 0.055) / 1.055) ** 2.4 for c in channels), 1.0)


def emission(color):
    """The light to emit for `color` to come out on the screen: in AR, SceneView squeezes every channel in the Rec. 2020 space.

    It undoes the Filmic tone mapper of Filament. What it cannot reach is clipped, so the neon is slightly paler than the palette.
    """
    a, b, c, d, e = 2.51, 0.03, 2.43, 0.59, 0.14
    to_rec2020 = Matrix(((0.6274, 0.3293, 0.0433), (0.0691, 0.9195, 0.0114), (0.0164, 0.0880, 0.8956)))
    rgb = Vector(linear(color)[:3])
    seen = to_rec2020 @ (rgb * NEON_BRIGHTNESS / max(rgb))
    emitted = Vector(((d * y - b) + math.sqrt((d * y - b) ** 2 + 4 * (a - c * y) * e * y)) / (2 * (a - c * y)) for y in seen)
    return (*(max(0.0, x) for x in to_rec2020.inverted() @ emitted), 1.0)


def material(name, color, roughness=0.5, metallic=0.0, glow=False):
    mat = bpy.data.materials.new(name)
    mat.use_nodes = True
    mat.use_backface_culling = True
    shader = mat.node_tree.nodes["Principled BSDF"]
    shader.inputs["Roughness"].default_value = roughness
    shader.inputs["Metallic"].default_value = metallic
    shader.inputs["Base Color"].default_value = linear(color)
    if glow:
        # A rough black metal reflects nothing: the light of the room would wash the neon out.
        shader.inputs["Roughness"].default_value = 1.0
        shader.inputs["Metallic"].default_value = 1.0
        shader.inputs["Base Color"].default_value = (0.0, 0.0, 0.0, 1.0)
        shader.inputs["Emission Color"].default_value = emission(color)
        shader.inputs["Emission Strength"].default_value = 1.0
    return mat


def outline(sides, apothem, corner, steps):
    """A regular polygon with its sides `apothem` away from the centre and rounded corners: a circle if corner == apothem."""
    half = math.pi / sides
    reach = (apothem - corner) / math.cos(half)
    points = []
    for side in range(sides):
        middle = (2 * side + 1) * half
        for step in range(steps + 1):
            angle = middle - half + 2 * half * step / steps
            points.append((reach * math.cos(middle) + corner * math.cos(angle), reach * math.sin(middle) + corner * math.sin(angle)))
    return points


def loft(rings, mat, sides=4, steps=6, at=(0.0, 0.0), ring_shaped=False):
    """The surface through `rings`, outlines (apothem, corner, z) from the bottom up, or all around if `ring_shaped`."""
    mesh = bpy.data.meshes.new("loft")
    bm = bmesh.new()
    loops = [[bm.verts.new((at[0] + x, at[1] + y, z)) for x, y in outline(sides, a, c, steps)] for a, c, z in rings]
    for low, high in zip(loops, loops[1:] + loops[:1] if ring_shaped else loops[1:]):
        for i in range(len(low)):
            j = (i + 1) % len(low)
            bm.faces.new((low[i], low[j], high[j], high[i]))
    if not ring_shaped:
        bm.faces.new(reversed(loops[0]))
        bm.faces.new(loops[-1])
    bmesh.ops.remove_doubles(bm, verts=bm.verts, dist=1e-5)
    bm.to_mesh(mesh)
    bm.free()
    mesh.shade_smooth()
    mesh.set_sharp_from_angle(angle=SMOOTH_ANGLE)
    mesh.materials.append(mat)
    obj = bpy.data.objects.new("loft", mesh)
    bpy.context.scene.collection.objects.link(obj)
    # Flat faces stay flat next to their rounded edges.
    obj.modifiers.new("normals", "WEIGHTED_NORMAL").keep_sharp = True
    return obj


def slab(apothem, corner, low, high, bevel, bottom_bevel=0.0):
    """Rings of a box with rounded corners and rounded edges."""
    bottom = [(apothem - bottom_bevel + dx, corner - bottom_bevel + dx, low + bottom_bevel - dz) for dx, dz in arc(bottom_bevel)]
    top = [(apothem - bevel + dx, corner - bevel + dx, high - bevel + dz) for dz, dx in arc(bevel)]
    return (bottom if bottom_bevel else [(apothem, corner, low)]) + top


def arc(radius, steps=4):
    """A quarter of a circle, as (sine, cosine) pairs from 0 to 90 degrees."""
    return [(radius * math.sin(math.pi / 2 * i / steps), radius * math.cos(math.pi / 2 * i / steps)) for i in range(steps + 1)]


def tube(apothem, corner, z, radius, steps=8):
    """Rings of a tube bent along an outline."""
    turns = [2 * math.pi * i / steps for i in range(steps)]
    return [(apothem + radius * math.cos(t), corner + radius * math.cos(t), z + radius * math.sin(t)) for t in turns]


def join(objects, name):
    """One object out of many, with their modifiers and transforms applied."""
    bpy.ops.object.select_all(action="DESELECT")
    for obj in objects:
        obj.select_set(True)
    bpy.context.view_layer.objects.active = objects[0]
    bpy.ops.object.convert(target="MESH")
    bpy.ops.object.transform_apply(location=True, rotation=True, scale=True)
    bpy.ops.object.join()
    objects[0].name = objects[0].data.name = name
    return objects[0]


def start():
    bpy.ops.wm.read_factory_settings(use_empty=True)


def export(filename):
    bpy.ops.export_scene.gltf(
        filepath=str(MODELS / filename),
        export_format="GLB",
        export_yup=True,
        export_apply=True,
        export_texcoords=False,
        export_animations=False,
    )
