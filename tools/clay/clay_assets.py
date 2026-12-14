"""Migo kil (clay) görsel seti. Kullanım:
blender -b -P clay_assets.py -- <çıktı_klasörü> [asset_adı ...]
Her asset şeffaf arka planlı 512x512 PNG olarak render edilir."""
import bpy, bmesh, math, sys, os
from mathutils import Vector

argv = sys.argv[sys.argv.index("--") + 1:] if "--" in sys.argv else []
OUT = argv[0] if argv else os.path.join(os.path.dirname(__file__), "out")
ONLY = set(argv[1:])
os.makedirs(OUT, exist_ok=True)

PAL = {
    "orange": "#FF7A45", "sun": "#FFC43D", "mint": "#2EC4A0", "sky": "#5AA9FF",
    "pink": "#FF7AA8", "cream": "#FFF3DD", "ink": "#2B2340", "stone": "#B5AA97", "stone2": "#938873",
    "white": "#FFFDF7", "red": "#FF5A4F", "brown": "#B9784A", "violet": "#9B7BFF",
}

def hex_rgb(h):
    h = h.lstrip("#")
    c = [int(h[i:i + 2], 16) / 255 for i in (0, 2, 4)]
    return tuple(((x + 0.055) / 1.055) ** 2.4 if x > 0.04045 else x / 12.92 for x in c) + (1,)

_mats = {}
def clay(name):
    if name in _mats:
        return _mats[name]
    m = bpy.data.materials.new("clay_" + name)
    m.use_nodes = True
    nt = m.node_tree
    bsdf = nt.nodes["Principled BSDF"]
    bsdf.inputs["Base Color"].default_value = hex_rgb(PAL[name])
    bsdf.inputs["Roughness"].default_value = 0.62
    bsdf.inputs["Subsurface Weight"].default_value = 0.12
    bsdf.inputs["Subsurface Radius"].default_value = (0.3, 0.2, 0.15)
    # parmak izi / hamur dokusu
    noise = nt.nodes.new("ShaderNodeTexNoise")
    noise.inputs["Scale"].default_value = 16.0
    noise.inputs["Detail"].default_value = 6.0
    bump = nt.nodes.new("ShaderNodeBump")
    bump.inputs["Strength"].default_value = 0.32
    bump.inputs["Distance"].default_value = 0.02
    nt.links.new(noise.outputs["Fac"], bump.inputs["Height"])
    nt.links.new(bump.outputs["Normal"], bsdf.inputs["Normal"])
    _mats[name] = m
    return m

def finish(obj, mat, sub=2, bevel=0.0):
    if bevel:
        b = obj.modifiers.new("bev", "BEVEL"); b.width = bevel; b.segments = 3
    s = obj.modifiers.new("sub", "SUBSURF"); s.levels = sub; s.render_levels = sub
    obj.data.materials.clear(); obj.data.materials.append(clay(mat))
    for p in obj.data.polygons:
        p.use_smooth = True
    return obj

def wobble(obj, amount=0.025, seed=1):
    d = obj.modifiers.new("wob", "DISPLACE")
    t = bpy.data.textures.new("wob%d" % seed, "CLOUDS"); t.noise_scale = 0.6
    d.texture = t; d.strength = amount
    return obj

def sphere(loc, r, mat, scale=(1, 1, 1)):
    bpy.ops.mesh.primitive_uv_sphere_add(radius=r, location=loc, segments=32, ring_count=16)
    o = bpy.context.object; o.scale = scale
    return finish(o, mat, sub=1)

def cyl(loc, r, depth, mat, rot=(0, 0, 0), verts=48, bevel=0.05):
    bpy.ops.mesh.primitive_cylinder_add(radius=r, depth=depth, location=loc, rotation=rot, vertices=verts)
    return finish(bpy.context.object, mat, sub=2, bevel=bevel)

def box(loc, size, mat, rot=(0, 0, 0), bevel=0.06):
    bpy.ops.mesh.primitive_cube_add(size=1, location=loc, rotation=rot)
    o = bpy.context.object; o.scale = size
    bpy.ops.object.transform_apply(scale=True)
    return finish(o, mat, sub=2, bevel=bevel)

def torus(loc, R, r, mat, rot=(0, 0, 0)):
    bpy.ops.mesh.primitive_torus_add(major_radius=R, minor_radius=r, location=loc, rotation=rot,
                                     major_segments=48, minor_segments=16)
    return finish(bpy.context.object, mat, sub=1)

def tube(points, r, mat):
    """Yumuşak, hamur fitili gibi kalın çizgi (tik, kulp, gülümseme)."""
    cu = bpy.data.curves.new("tube", "CURVE"); cu.dimensions = "3D"
    cu.bevel_depth = r; cu.bevel_resolution = 6; cu.use_fill_caps = True
    sp = cu.splines.new("BEZIER"); sp.bezier_points.add(len(points) - 1)
    for bp, p in zip(sp.bezier_points, points):
        bp.co = p; bp.handle_left_type = bp.handle_right_type = "AUTO"
    o = bpy.data.objects.new("tube", cu); bpy.context.collection.objects.link(o)
    o.data.materials.append(clay(mat))
    return o

def star(loc, r, mat, depth=0.22, points=5, inner=0.48, rot=(math.pi / 2, 0, 0)):
    bm = bmesh.new()
    vs = []
    for i in range(points * 2):
        a = math.pi / 2 + i * math.pi / points
        rr = r if i % 2 == 0 else r * inner
        vs.append(bm.verts.new((rr * math.cos(a), rr * math.sin(a), 0)))
    f = bm.faces.new(vs)
    ext = bmesh.ops.extrude_face_region(bm, geom=[f])
    for v in ext["geom"]:
        if isinstance(v, bmesh.types.BMVert):
            v.co.z += depth
    bmesh.ops.translate(bm, verts=bm.verts, vec=(0, 0, -depth / 2))
    me = bpy.data.meshes.new("star"); bm.to_mesh(me); bm.free()
    o = bpy.data.objects.new("star", me); bpy.context.collection.objects.link(o)
    o.location = loc; o.rotation_euler = rot
    return finish(o, mat, sub=2, bevel=0.06)

def eyes(cx, y, z, gap, size=0.11):
    for sx in (-1, 1):
        sphere((cx + sx * gap, y, z), size, "white", scale=(1, 0.6, 1.2))
        sphere((cx + sx * gap + 0.02, y - 0.06, z - 0.01), size * 0.55, "ink", scale=(1, 0.6, 1.2))

def metaball(parts, mat, res=0.04):
    """Yumuşakça kaynaşan hamur topları: [(x,y,z,r,(sx,sy,sz)), ...]"""
    mb = bpy.data.metaballs.new("mb"); mb.resolution = res; mb.render_resolution = res * 0.6
    for x, y, z, r, sc in parts:
        el = mb.elements.new(type="ELLIPSOID"); el.co = (x, y, z); el.radius = r
        el.size_x, el.size_y, el.size_z = sc
    o = bpy.data.objects.new("mb", mb); bpy.context.collection.objects.link(o)
    mb.materials.append(clay(mat))
    return o

# ------------------------------------------------------------------ sahne
def reset():
    bpy.ops.wm.read_factory_settings(use_empty=True)
    _mats.clear()
    sc = bpy.context.scene
    sc.render.engine = "CYCLES"
    prefs = bpy.context.preferences.addons["cycles"].preferences
    try:
        prefs.compute_device_type = "OPTIX"; prefs.get_devices()
        for d in prefs.devices: d.use = True
        sc.cycles.device = "GPU"
    except Exception:
        pass
    sc.cycles.samples = 96; sc.cycles.use_denoising = True
    sc.render.film_transparent = True
    sc.render.resolution_x = sc.render.resolution_y = 512
    sc.render.image_settings.file_format = "PNG"; sc.render.image_settings.color_mode = "RGBA"
    sc.view_settings.view_transform = "Standard"
    w = bpy.data.worlds.new("w"); sc.world = w; w.use_nodes = True
    w.node_tree.nodes["Background"].inputs["Color"].default_value = (1, 0.97, 0.92, 1)
    w.node_tree.nodes["Background"].inputs["Strength"].default_value = 0.55
    for loc, e, s in (((-3, -4, 5), 700, 7), ((4, -2, 2), 220, 6), ((0, 4, 3), 300, 5)):
        bpy.ops.object.light_add(type="AREA", location=loc)
        L = bpy.context.object; L.data.energy = e; L.data.size = s
        L.rotation_euler = (Vector((0, 0, 0.3)) - Vector(loc)).to_track_quat("-Z", "Y").to_euler()
    bpy.ops.object.camera_add(location=(0, -8, 2.2))
    cam = bpy.context.object; sc.camera = cam
    cam.data.type = "ORTHO"
    cam.rotation_euler = (Vector((0, 0, 0)) - cam.location).to_track_quat("-Z", "Y").to_euler()

def frame(scale=2.6, target=(0, 0, 0), elev=15):
    cam = bpy.context.scene.camera
    cam.data.ortho_scale = scale
    a = math.radians(elev)
    cam.location = Vector(target) + Vector((0, -8 * math.cos(a), 8 * math.sin(a)))
    cam.rotation_euler = (Vector(target) - cam.location).to_track_quat("-Z", "Y").to_euler()

def shadow_disc(z=-0.9, r=1.0):
    """Hafif temas gölgesi: yalnızca gölge yakalayan zemin."""
    bpy.ops.mesh.primitive_circle_add(radius=r * 1.15, fill_type="NGON", location=(0, 0, z))
    g = bpy.context.object; g.is_shadow_catcher = True

def ground_shadows():
    dg = bpy.context.evaluated_depsgraph_get()
    zs = []
    for o in bpy.context.scene.objects:
        if o.type in ("MESH", "CURVE", "META") and not o.is_shadow_catcher:
            ev = o.evaluated_get(dg)
            if o.type == "CURVE":
                # Eğri nesnelerinin bound_box'u güvenilmez (ör. -1.25 gibi sahte bir alt sınır): gerçek köşeleri kullan.
                me = ev.to_mesh()
                zs += [(ev.matrix_world @ v.co).z for v in me.vertices]
                ev.to_mesh_clear()
            else:
                zs += [(ev.matrix_world @ Vector(c)).z for c in ev.bound_box]
    if zs:
        for o in bpy.context.scene.objects:
            if o.is_shadow_catcher:
                o.location.z = min(zs) + 0.005

def render(name):
    ground_shadows()
    p = os.path.join(OUT, name + ".png")
    bpy.context.scene.render.filepath = p
    bpy.ops.render.render(write_still=True)
    print("WROTE", p)

# ------------------------------------------------------------------ assetler
def glow(base, strength):
    """Kil malzemesinin içten parlayan kopyası (fenerin camı, ekran ışıkları)."""
    key = "glow_%s_%s" % (base, strength)
    if key in _mats:
        return key
    m = clay(base).copy(); m.name = key
    b = next(n for n in m.node_tree.nodes if n.type == "BSDF_PRINCIPLED")
    b.inputs["Emission Color"].default_value = hex_rgb(PAL[base])
    b.inputs["Emission Strength"].default_value = strength
    _mats[key] = m
    return key

def mascot(pose="idle"):
    """Migo: yolu aydınlatan küçük kil fener. Camı içten parlar, yüzü camın üzerindedir."""
    lit = glow("sun", 0.55 if pose == "think" else 0.9)
    cyl((0, 0, -0.12), 0.55, 0.95, lit, bevel=0.24)                      # parlayan cam gövde
    sphere((0, 0, 0.46), 0.5, "ink", scale=(1, 1, 0.45))                   # kubbe
    cyl((0, 0, 0.38), 0.61, 0.12, "ink", bevel=0.04)                      # üst çember
    sphere((0, 0, 0.7), 0.09, "orange")                                    # tepe topuzu
    torus((0, 0, 0.86), 0.2, 0.05, "ink", rot=(math.pi / 2, 0, 0))        # tutamak
    cyl((0, 0, -0.66), 0.61, 0.16, "ink", bevel=0.05)                     # taban
    torus((0, 0, 0.3), 0.6, 0.045, "orange")                               # turuncu bant
    for sx in (-1, 1):
        cyl((sx * 0.56, 0, -0.12), 0.05, 0.95, "ink", bevel=0.01)           # yan çubuklar
        sphere((sx * 0.26, -0.05, -0.86), 0.16, "ink", scale=(1.2, 1.4, 0.6))  # ayak
        sphere((sx * 0.3, -0.53, -0.22), 0.07, "pink", scale=(1, 0.4, 0.7))   # yanak
    # gözler
    for sx in (-1, 1):
        sphere((sx * 0.18, -0.52, 0.02), 0.12, "white", scale=(1, 0.6, 1.2))
        dz = 0.06 if pose == "think" else -0.01
        dx = 0.03 if pose == "think" else 0.02
        sphere((sx * 0.18 + dx, -0.58, 0.02 + dz), 0.066, "ink", scale=(1, 0.6, 1.2))
    if pose == "wave":
        sphere((0, -0.55, -0.24), 0.09, "ink", scale=(1.3, 0.4, 0.9))      # açık ağız sevinç
        sphere((-0.68, -0.15, -0.22), 0.13, "ink", scale=(0.8, 0.8, 1.2))   # sol kol aşağıda
        sphere((0.72, -0.14, 0.02), 0.13, "ink", scale=(0.75, 0.75, 1.6))   # sağ kol el sallıyor
        bpy.context.object.rotation_euler = (0, 0.55, 0)
    elif pose == "think":
        tube([(-0.09, -0.57, -0.22), (0.09, -0.57, -0.2)], 0.03, "ink")       # düşünceli ağız
        sphere((-0.68, -0.15, -0.22), 0.13, "ink", scale=(0.8, 0.8, 1.2))
        sphere((0.36, -0.6, -0.36), 0.12, "ink", scale=(0.9, 0.8, 0.9))     # çenede el
        for x, z, r in ((0.78, 0.72, 0.07), (0.95, 0.9, 0.1), (1.14, 1.1, 0.14)):
            sphere((x, -0.3, z), r, "white")                                 # düşünce baloncukları
    else:
        tube([(-0.11, -0.55, -0.17), (0, -0.59, -0.25), (0.11, -0.55, -0.17)], 0.03, "ink")  # gülümseme
        for sx in (-1, 1):
            sphere((sx * 0.68, -0.15, -0.22), 0.13, "ink", scale=(0.8, 0.8, 1.2))
    shadow_disc(-0.95, 0.8)
    if pose == "think":
        frame(2.85, (0.17, 0, 0.12))   # düşünce baloncukları için yer
    else:
        frame(2.45, (0.04 if pose == "wave" else 0, 0, 0.04))

def app_icon():
    """Uygulama ikonu ön planı: adaptive icon güvenli alanına (108dp içinde ~66dp) sığan maskot."""
    mascot("idle")
    frame(3.75, (0, 0, -0.02), elev=10)

def coin(mat, edge):
    cyl((0, 0, -0.18), 1.0, 0.36, edge, bevel=0.12)  # alt kalınlık (basılabilir his)
    return cyl((0, 0, 0.06), 0.96, 0.24, mat, bevel=0.1)

def on_top(o):
    """Simgeyi düğmenin üst yüzüne yatır."""
    return o

def node_done():
    coin("sun", "orange")
    tube([(-0.42, 0.05, 0.2), (-0.1, -0.25, 0.2), (0.45, 0.35, 0.2)], 0.11, "white")
    shadow_disc(-0.38, 0.95); frame(2.4, (0, 0, -0.05), elev=48)

def node_now():
    coin("orange", "red")
    star((0, 0, 0.26), 0.55, "white", depth=0.14, rot=(0, 0, 0))
    shadow_disc(-0.38, 0.95); frame(2.4, (0, 0, -0.05), elev=48)

def node_locked():
    coin("stone", "stone2")
    box((0, 0.05, 0.3), (0.6, 0.45, 0.14), "ink", bevel=0.06)
    tube([(-0.18, 0.32, 0.3), (-0.18, 0.32, 0.6), (0, 0.32, 0.72), (0.18, 0.32, 0.6), (0.18, 0.32, 0.3)], 0.06, "ink")
    shadow_disc(-0.38, 0.95); frame(2.4, (0, 0, -0.05), elev=48)

def chest():
    box((0, 0, -0.25), (1.5, 1.0, 0.8), "brown", bevel=0.1)
    lid = cyl((0, 0, 0.18), 0.52, 1.5, "brown", rot=(0, math.pi / 2, 0), bevel=0.06)
    box((0, 0, -0.1), (1.56, 1.06, 0.12), "sun", bevel=0.04)
    box((0, -0.52, 0.0), (0.26, 0.1, 0.34), "sun", bevel=0.05)
    for sx in (-1, 1):
        box((sx * 0.6, 0, -0.1), (0.14, 1.08, 1.05), "sun", bevel=0.04)
    star((0.15, -0.3, 0.95), 0.22, "sun", depth=0.1, rot=(math.pi / 2, 0.3, 0))
    shadow_disc(-0.68); frame(2.4, (0, 0, 0.05))

def puffy(points, mat, loc=(0, 0, 0), extrude=0.14, bevel=0.12):
    """Kapalı 2B siluetten kabarık hamur parçası (kameraya bakan XZ düzleminde)."""
    cu = bpy.data.curves.new("puff", "CURVE"); cu.dimensions = "2D"; cu.fill_mode = "BOTH"
    cu.extrude = extrude; cu.bevel_depth = bevel; cu.bevel_resolution = 8
    sp = cu.splines.new("BEZIER"); sp.bezier_points.add(len(points) - 1); sp.use_cyclic_u = True
    for bp, (x, y) in zip(sp.bezier_points, points):
        bp.co = (x, y, 0); bp.handle_left_type = bp.handle_right_type = "AUTO"
    o = bpy.data.objects.new("puff", cu); bpy.context.collection.objects.link(o)
    o.location = loc; o.rotation_euler = (math.pi / 2, 0, 0)
    cu.materials.append(clay(mat))
    return o

def flame():
    outer = [(0, -0.85), (0.6, -0.6), (0.72, -0.05), (0.5, 0.35), (0.38, 0.1), (0.3, 0.55),
             (0.1, 0.95), (-0.05, 0.55), (-0.3, 0.7), (-0.6, 0.15), (-0.72, -0.4), (-0.45, -0.75)]
    inner = [(0, -0.75), (0.34, -0.55), (0.38, -0.15), (0.16, 0.25), (0.02, 0.05), (-0.16, 0.2),
             (-0.38, -0.2), (-0.32, -0.6)]
    puffy(outer, "orange", (0, 0, 0))
    puffy(inner, "sun", (0, -0.22, -0.02), extrude=0.06, bevel=0.08)
    shadow_disc(-0.95, 0.6); frame(2.6, (0, 0, -0.05))

def xp_star():
    star((0, 0, 0), 0.95, "sun", depth=0.36)
    sphere((-0.28, -0.22, 0.32), 0.06, "white", scale=(1, 0.4, 1))
    shadow_disc(-1.0, 0.8); frame(2.4)

def heart():
    k = 1 / 0.62
    metaball([(-0.36, 0, 0.22, 0.48 * k, (1, 0.75, 1)), (0.36, 0, 0.22, 0.48 * k, (1, 0.75, 1)),
              (0, 0, -0.12, 0.45 * k, (1, 0.75, 1)), (0, 0, -0.5, 0.22 * k, (1, 0.75, 1))], "red")
    sphere((-0.42, -0.36, 0.38), 0.08, "white", scale=(1, 0.4, 1))
    shadow_disc(-0.95, 0.6); frame(2.4)

def tab_home():
    box((0, 0, -0.25), (1.2, 1.0, 0.9), "cream", bevel=0.1)
    bpy.ops.mesh.primitive_cone_add(vertices=4, radius1=1.05, depth=0.8, location=(0, 0, 0.55), rotation=(0, 0, math.pi / 4))
    finish(bpy.context.object, "orange", sub=1, bevel=0.08)
    box((0, -0.5, -0.42), (0.34, 0.06, 0.55), "brown", bevel=0.05)
    shadow_disc(-0.75, 0.9); frame(2.4, (0, 0, 0.05))

def tab_map():
    for i, (x, m) in enumerate(((-0.55, "sky"), (0, "cream"), (0.55, "sky"))):
        box((x, -0.02 * (i % 2), 0), (0.56, 0.08, 1.4), m, rot=(0, 0, 0.12 if i % 2 else -0.12), bevel=0.03)
    tube([(-0.6, -0.15, -0.4), (-0.1, -0.2, 0.1), (0.2, -0.2, -0.2), (0.6, -0.15, 0.4)], 0.045, "orange")
    sphere((0.6, -0.2, 0.42), 0.12, "red")
    shadow_disc(-0.8, 0.9); frame(2.4)

def tab_tools():
    box((0, 0.08, -0.05), (1.25, 0.16, 1.55), "orange", bevel=0.12)  # pano
    box((0, -0.02, 0.72), (0.5, 0.14, 0.22), "sun", bevel=0.06)  # kıskaç
    box((0, -0.06, -0.08), (0.95, 0.08, 1.15), "white", bevel=0.04)  # CV kâğıdı
    for i, w in enumerate((0.6, 0.45, 0.55)):
        box((-0.12 - (0.6 - w) / 2, -0.12, 0.3 - i * 0.22), (w, 0.04, 0.08), "stone", bevel=0.02)
    tube([(-0.28, -0.14, -0.45), (-0.12, -0.14, -0.58), (0.28, -0.14, -0.28)], 0.07, "mint")
    shadow_disc(-0.85, 0.85); frame(2.3)

def tab_coach():
    b = sphere((0, 0, 0.1), 0.85, "violet", scale=(1.15, 0.6, 0.85)); wobble(b, 0.02, 4)
    bpy.ops.mesh.primitive_cone_add(radius1=0.25, depth=0.5, location=(-0.45, 0, -0.62), rotation=(0, 2.7, 0))
    finish(bpy.context.object, "violet", sub=2)
    for x in (-0.35, 0, 0.35):
        sphere((x, -0.5, 0.1), 0.12, "white", scale=(1, 0.5, 1))
    shadow_disc(-0.9, 0.9); frame(2.4)

def tab_profile():
    sphere((0, 0, 0.42), 0.45, "sky");
    sphere((0, 0, -0.45), 0.75, "sky", scale=(1, 0.7, 0.55))
    eyes(0, -0.38, 0.47, 0.15, 0.07)
    shadow_disc(-0.85, 0.8); frame(2.3)

def laptop():
    box((0, 0, -0.45), (1.6, 1.0, 0.1), "stone", bevel=0.04)
    box((0, 0.45, 0.15), (1.6, 0.1, 1.05), "stone", rot=(-0.18, 0, 0), bevel=0.04)
    box((0, 0.39, 0.16), (1.4, 0.04, 0.86), "ink", rot=(-0.18, 0, 0), bevel=0.02)
    tube([(-0.35, 0.34, 0.15), (-0.5, 0.34, 0.15)], 0.03, "mint")
    tube([(0.3, 0.34, 0.3), (0.45, 0.34, 0.15), (0.3, 0.34, 0.0)], 0.03, "sun")
    shadow_disc(-0.55, 1.0); frame(2.5, (0, 0, -0.05))

def microphone():
    sphere((0, 0, 0.45), 0.45, "stone", scale=(1, 1, 1.15))
    cyl((0, 0, -0.25), 0.18, 0.7, "ink", bevel=0.04)
    torus((0, 0, 0.12), 0.48, 0.05, "pink", rot=(0, 0, 0))
    cyl((0, 0, -0.68), 0.45, 0.12, "ink", bevel=0.04)
    shadow_disc(-0.75, 0.6); frame(2.4)

ASSETS = {
    "migo_mascot": mascot, "migo_mascot_wave": lambda: mascot("wave"), "migo_mascot_think": lambda: mascot("think"), "node_done": node_done, "node_current": node_now, "node_locked": node_locked,
    "node_chest": chest, "stat_streak": flame, "stat_xp": xp_star, "stat_heart": heart,
    "tab_home": tab_home, "tab_plan": tab_map, "tab_tools": tab_tools, "tab_coach": tab_coach,
    "tab_profile": tab_profile, "obj_laptop": laptop, "obj_mic": microphone,
    "app_icon": app_icon,
}

for name, fn in ASSETS.items():
    if ONLY and name not in ONLY:
        continue
    reset(); fn(); render(name)
