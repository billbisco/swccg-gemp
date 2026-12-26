import bpy,sys,math,random,mathutils
mode=sys.argv[-1]; random.seed(5)
bpy.ops.wm.read_factory_settings(use_empty=True); S=bpy.context.scene
S.render.engine='CYCLES'; S.cycles.device='CPU'; S.cycles.use_denoising=True; S.view_settings.view_transform='AgX'; S.view_settings.look='AgX - Medium High Contrast'
def metal(n,c,r):
    m=bpy.data.materials.new(n); m.use_nodes=True; t=m.node_tree; b=t.nodes['Principled BSDF']; b.inputs['Metallic'].default_value=1; b.inputs['Base Color'].default_value=(*c,1)
    no=t.nodes.new('ShaderNodeTexNoise'); no.inputs['Scale'].default_value=7; no.inputs['Detail'].default_value=8; mr=t.nodes.new('ShaderNodeMapRange'); mr.inputs['To Min'].default_value=r-.10; mr.inputs['To Max'].default_value=r+.16
    tc=t.nodes.new('ShaderNodeTexCoord'); t.links.new(tc.outputs['Object'],no.inputs['Vector']); t.links.new(no.outputs[0],mr.inputs['Value']); t.links.new(mr.outputs[0],b.inputs['Roughness'])
    bu=t.nodes.new('ShaderNodeBump'); bu.inputs['Strength'].default_value=.12; n2=t.nodes.new('ShaderNodeTexNoise'); n2.inputs['Scale'].default_value=30; t.links.new(tc.outputs['Object'],n2.inputs['Vector']); t.links.new(n2.outputs[0],bu.inputs['Height']); t.links.new(bu.outputs[0],b.inputs['Normal']); return m
gold=metal('gold',(.95,.58,.20),.28); silver=metal('silver',(.72,.74,.78),.26); bronze=metal('bronze',(.70,.36,.18),.32); mats=[gold,gold,gold,silver,silver,bronze]
def prism(shape,z0,z1,bev):
    import bmesh
    bm=bmesh.new(); vs=[bm.verts.new((x,y,z0)) for x,y in shape]; f=bm.faces.new(vs); r=bmesh.ops.extrude_face_region(bm,geom=[f]); bmesh.ops.translate(bm,vec=(0,0,z1-z0),verts=[v for v in r['geom'] if isinstance(v,bmesh.types.BMVert)]); bmesh.ops.recalc_face_normals(bm,faces=bm.faces)
    me=bpy.data.meshes.new('p'); bm.to_mesh(me); bm.free(); o=bpy.data.objects.new('p',me); S.collection.objects.link(o)
    if bev: d=o.modifiers.new('b','BEVEL'); d.width=bev; d.segments=2; d.limit_method='ANGLE'
    return o
def rr(w,h,r,n=6):
    p=[]
    for cx,cy,a in ((w/2-r,h/2-r,0),(-w/2+r,h/2-r,90),(-w/2+r,-h/2+r,180),(w/2-r,-h/2+r,270)):
        for i in range(n+1): t=math.radians(a+90*i/n); p.append((cx+r*math.cos(t),cy+r*math.sin(t)))
    return p
def circ(r,n=56): return [(r*math.cos(2*math.pi*i/n),r*math.sin(2*math.pi*i/n)) for i in range(n)]
def join(obs,name):
    bpy.ops.object.select_all(action='DESELECT')
    for o in obs: o.select_set(True); bpy.context.view_layer.objects.active=o; 
    bpy.ops.object.convert(target='MESH'); bpy.ops.object.join(); o=bpy.context.view_layer.objects.active; o.name=name
    for p in o.data.polygons: p.use_smooth=False
    return o
def chip():
    P=[prism(rr(1.0,.60,.09),-.045,.045,.014)]
    for s in(1,-1):
        z=(.040,.062) if s>0 else (-.062,-.040)
        for x in(-.36,.36): P.append(prism([(a+x,b) for a,b in rr(.12,.44,.03)],*z,.006))
        P.append(prism(rr(.44,.10,.04),*z,.006)); P+= [prism([(a,b+y) for a,b in rr(.44,.05,.02)],*z,.006) for y in(-.17,.17)]
    return join(P,'chip')
def coin():
    P=[prism(circ(.40),-.035,.035,.012)]
    for s in(1,-1):
        z=(.030,.052) if s>0 else (-.052,-.030)
        for k in range(28):
            a=2*math.pi*k/28; q=[(.345*math.cos(a+d),.345*math.sin(a+d)) for d in(-.075,.075)]+[(.300*math.cos(a+d),.300*math.sin(a+d)) for d in(.075,-.075)]; P.append(prism(q,*z,0))
        P.append(prism(circ(.20,6),*z,.006))
        for k in range(6):
            a=2*math.pi*k/6+math.pi/6; P.append(prism([(.25*math.cos(a)+.028*math.cos(t*math.pi/4),.25*math.sin(a)+.028*math.sin(t*math.pi/4)) for t in range(8)],*z,0))
    return join(P,'coin')
C=chip(); K=coin()
def light(loc,to,e,size,col):
    l=bpy.data.lights.new('l','AREA'); l.energy=e; l.size=size; l.color=col; o=bpy.data.objects.new('l',l); o.location=loc; o.rotation_euler=(mathutils.Vector(to)-mathutils.Vector(loc)).to_track_quat('-Z','Y').to_euler(); S.collection.objects.link(o)
wd=bpy.data.worlds.new('w'); S.world=wd; wd.use_nodes=True; bgn=wd.node_tree.nodes['Background']
cam=bpy.data.objects.new('c',bpy.data.cameras.new('c')); S.collection.objects.link(cam); S.camera=cam
def look(loc,to,lens): cam.location=loc; cam.rotation_euler=(mathutils.Vector(to)-mathutils.Vector(loc)).to_track_quat('-Z','Y').to_euler(); cam.data.lens=lens
def inst(o,m):
    n=o.copy(); n.hide_render=False; n.data=o.data.copy(); n.data.materials.clear(); n.data.materials.append(m); S.collection.objects.link(n); return n
if mode=='pile':
    bgn.inputs[0].default_value=(.02,.014,.01,1); bgn.inputs[1].default_value=1
    bpy.ops.mesh.primitive_plane_add(size=60); fl=bpy.context.object; fm=bpy.data.materials.new('f'); fm.use_nodes=True; b=fm.node_tree.nodes['Principled BSDF']; b.inputs['Base Color'].default_value=(.035,.012,.010,1); b.inputs['Roughness'].default_value=.55; fl.data.materials.append(fm)
    bpy.ops.rigidbody.world_add(); bpy.context.view_layer.objects.active=fl; bpy.ops.rigidbody.object_add(type='PASSIVE'); fl.rigid_body.friction=.9
    obs=[]
    for i in range(230):
        r=1.5*math.sqrt(random.random())*(1-i/330); a=random.random()*6.283; o=inst(C if random.random()<.66 else K,random.choice(mats)); o.location=(r*math.cos(a)*1.25,r*math.sin(a),.4+i*.085); o.rotation_euler=[random.uniform(-.8,.8),random.uniform(-.8,.8),random.random()*6.28]; obs.append(o)
    for o in obs: bpy.context.view_layer.objects.active=o; o.select_set(True); bpy.ops.rigidbody.object_add(type='ACTIVE'); o.rigid_body.collision_shape='CONVEX_HULL'; o.rigid_body.friction=.75; o.rigid_body.restitution=.05; o.rigid_body.linear_damping=.25; o.rigid_body.angular_damping=.4; o.rigid_body.collision_margin=.002
    S.rigidbody_world.substeps_per_frame=12; S.rigidbody_world.point_cache.frame_end=230; S.frame_end=230
    for f in range(1,231): S.frame_set(f)
    C.hide_render=K.hide_render=True
    light((-4,-3,6),(0,0,.5),420,2.5,(1,.86,.62)); light((5,2,4),(0,0,.6),260,2,(1,.55,.25)); light((0,6,3),(0,0,1),160,4,(.45,.6,1))
    look((0,-7.2,2.7),(0,0,.62),46); cam.data.dof.use_dof=True; cam.data.dof.focus_distance=6.6; cam.data.dof.aperture_fstop=1.6
    S.render.resolution_x=1440; S.render.resolution_y=860; S.cycles.samples=72; S.render.filepath='/tmp/v/pile.png'; bpy.ops.render.render(write_still=True)
else:
    # single credits lying on the sand, seen from the height the desert is seen from, out of a bright sky
    S.render.film_transparent=True; bgn.inputs[0].default_value=(.75,.80,.95,1); bgn.inputs[1].default_value=.16
    light((-3,4.5,5),(0,0,0),900,1.6,(1,.93,.78)); light((3,-5,2),(0,0,0),150,3,(1,.8,.5))
    C.hide_render=K.hide_render=True; look((0,-6,3.1),(0,0,0),150); S.render.resolution_x=260; S.render.resolution_y=190; S.cycles.samples=96
    for i,(o,m,z,tx) in enumerate(((C,gold,.5,.05),(K,silver,.2,-.08),(C,silver,-.7,-.05),(K,gold,.9,.06))):
        n=inst(o,m); n.rotation_euler=(tx+.05,.10*(-1)**i,z); S.render.filepath=f'/tmp/v/credit{i+1}.png'; bpy.ops.render.render(write_still=True); n.hide_render=True
