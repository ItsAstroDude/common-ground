# Blender scene for the Common Ground icon: a floating grass island with an oak (the common
# ground) and two small islands (the instances) linked to it by glowing cyan beams.
# Real Minecraft textures, nearest filtering. Run through tools/make_icon.py, not directly:
#   blender -b -P tools/icon_scene.py -- <out.png> <texture dir>
import bpy, bmesh, math, os, sys
from mathutils import Vector

OUT, TEX = sys.argv[sys.argv.index("--") + 1:][:2]
bpy.ops.wm.read_factory_settings(use_empty=True)
scene = bpy.context.scene

def mat_tex(name, file, rough=0.85):
    m = bpy.data.materials.new(name); m.use_nodes = True
    nt = m.node_tree; bsdf = nt.nodes["Principled BSDF"]
    img = nt.nodes.new("ShaderNodeTexImage")
    img.image = bpy.data.images.load(os.path.join(TEX, file)); img.interpolation = "Closest"
    nt.links.new(img.outputs["Color"], bsdf.inputs["Base Color"])
    nt.links.new(img.outputs["Alpha"], bsdf.inputs["Alpha"])
    bsdf.inputs["Roughness"].default_value = rough
    return m

def mat_glow(name, rgb, strength):
    m = bpy.data.materials.new(name); m.use_nodes = True
    nt = m.node_tree; nt.nodes.clear()
    em = nt.nodes.new("ShaderNodeEmission"); em.inputs["Color"].default_value = (*rgb, 1); em.inputs["Strength"].default_value = strength
    out = nt.nodes.new("ShaderNodeOutputMaterial"); nt.links.new(em.outputs[0], out.inputs[0])
    return m

M = {k: mat_tex(k, f"{k}.png") for k in ("grass_top", "grass_side", "dirt", "stone", "leaves", "log", "log_top")}
GLOW = mat_glow("glow", (0.0, 0.85, 1.0), 2.2)

def cube(pos, kind):
    """kind 'grass' gets grass top / grass sides / dirt bottom; others use one texture."""
    me = bpy.data.meshes.new("b"); bm = bmesh.new()
    bmesh.ops.create_cube(bm, size=1.0)
    uv = bm.loops.layers.uv.new()
    mats = {"grass": [M["grass_top"], M["grass_side"], M["dirt"]], "log": [M["log_top"], M["log"], M["log_top"]]}.get(kind) or [M[kind]]
    for f in bm.faces:
        n = f.normal
        f.material_index = 0 if len(mats) == 1 else (0 if n.z > 0.5 else 2 if n.z < -0.5 else 1)
        # UV: project onto the face plane, keep texture upright on side faces
        for l in f.loops:
            co = l.vert.co
            if abs(n.z) > 0.5:   u, v = co.x + 0.5, co.y + 0.5
            elif abs(n.x) > 0.5: u, v = (co.y if n.x < 0 else -co.y) + 0.5, co.z + 0.5
            else:                u, v = (co.x if n.y > 0 else -co.x) + 0.5, co.z + 0.5
            l[uv].uv = (u, v)
    bm.to_mesh(me); bm.free()
    ob = bpy.data.objects.new("b", me); scene.collection.objects.link(ob)
    for m in mats: me.materials.append(m)
    ob.location = pos
    return ob

def island(cx, cy, cz, layers):
    for dz, kind, cells in layers:
        for x, y in cells:
            cube((cx + x, cy + y, cz + dz), kind)

full = [(x, y) for x in (-1, 0, 1) for y in (-1, 0, 1)]
plus = [(0, 0), (1, 0), (-1, 0), (0, 1), (0, -1)]
island(0, 0, 0, [(0, "grass", full), (-1, "dirt", full), (-2, "dirt", plus), (-3, "stone", [(0, 0)])])
small = [(0, "grass", [(0, 0)]), (-1, "dirt", [(0, 0)])]
L, R = Vector((-1.9, -3.3, -0.2)), Vector((3.4, 1.9, -1.6))
island(*L, small); island(*R, small)
# a small oak, off-centre so the island isn't symmetric
TX, TY = 0, 1
for z in (1, 2, 3): cube((TX, TY, z), "log")
for dx in (-1, 0, 1):
    for dy in (-1, 0, 1):
        if (dx, dy) != (0, 0): cube((TX + dx, TY + dy, 3), "leaves")
for dx, dy in [(0, 0), (1, 0), (-1, 0), (0, 1), (0, -1)]: cube((TX + dx, TY + dy, 4), "leaves")

def beam(a, b, r=0.07):
    d = b - a
    bpy.ops.mesh.primitive_cylinder_add(radius=r, depth=d.length, location=(a + b) / 2, vertices=24)
    ob = bpy.context.object
    ob.rotation_mode = "QUATERNION"; ob.rotation_quaternion = Vector((0, 0, 1)).rotation_difference(d.normalized())
    ob.data.materials.append(GLOW)
    for end in (a, b):
        bpy.ops.mesh.primitive_uv_sphere_add(radius=r * 2.2, location=end, segments=24, ring_count=12)
        bpy.context.object.data.materials.append(GLOW)

top = 0.5
beam(L + Vector((0.0, 0.5, top)), Vector((-0.5, -1.5, top)))
beam(R + Vector((-0.5, 0.0, top)), Vector((1.5, 0.5, top)))

# Lighting: warm key sun, cool soft world, like a calm overworld morning.
sun = bpy.data.lights.new("sun", "SUN"); sun.energy = 3.2; sun.angle = math.radians(8); sun.color = (1.0, 0.96, 0.88)
so = bpy.data.objects.new("sun", sun); scene.collection.objects.link(so)
so.rotation_euler = (math.radians(50), math.radians(-12), math.radians(-35))
world = bpy.data.worlds.new("w"); scene.world = world; world.use_nodes = True
world.node_tree.nodes["Background"].inputs["Color"].default_value = (0.55, 0.65, 0.85, 1)
world.node_tree.nodes["Background"].inputs["Strength"].default_value = 0.55

cam = bpy.data.cameras.new("cam"); cam.type = "ORTHO"; cam.ortho_scale = 10.3
co = bpy.data.objects.new("cam", cam); scene.collection.objects.link(co); scene.camera = co
target = Vector((0.7, -0.7, 0.6))
co.location = target + Vector((10, -10, 8.2))
co.rotation_euler = (target - co.location).to_track_quat("-Z", "Y").to_euler()

scene.render.engine = "CYCLES"
scene.cycles.samples = 128; scene.cycles.use_denoising = True
try:
    prefs = bpy.context.preferences.addons["cycles"].preferences
    for t in ("OPTIX", "CUDA", "HIP"):
        try:
            prefs.compute_device_type = t; prefs.get_devices()
            if any(d.type == t for d in prefs.devices):
                for d in prefs.devices: d.use = d.type == t
                scene.cycles.device = "GPU"; break
        except Exception: pass
except Exception: pass
scene.view_settings.view_transform = "Standard"
scene.render.film_transparent = True
scene.render.resolution_x = scene.render.resolution_y = 1024
scene.render.filepath = OUT
bpy.ops.render.render(write_still=True)
print("RENDERED", OUT, scene.cycles.device)
