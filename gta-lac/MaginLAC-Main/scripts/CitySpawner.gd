extends Node3D

const Car = preload("res://scripts/LACVehicle.gd")
var walkers: Array[Node3D] = []
var materials := {}


func box(parent, pos, size, color, solid = false):
	var mesh := MeshInstance3D.new()
	mesh.mesh = BoxMesh.new()
	mesh.mesh.size = size
	if not materials.has(color):
		var mat := StandardMaterial3D.new()
		mat.albedo_color = Color(color)
		materials[color] = mat
	mesh.material_override = materials[color]
	mesh.position = pos
	parent.add_child(mesh)
	if solid:
		var collider := CollisionShape3D.new()
		collider.shape = BoxShape3D.new()
		collider.shape.size = size
		collider.position = pos
		parent.add_child(collider)
	return mesh


func person(parent, shirt):
	box(parent, Vector3.ZERO, Vector3(.63, .74, .38), shirt)
	box(parent, Vector3.UP * .59, Vector3.ONE * .42, "ad7353")
	for side in [-1, 1]:
		box(parent, Vector3(side * .17, -.59, 0), Vector3(.25, .62, .32), "192844")


func _ready():
	var env := Environment.new()
	env.background_mode = Environment.BG_COLOR
	env.background_color = Color("89cef1")
	env.ambient_light_source = Environment.AMBIENT_SOURCE_COLOR
	env.ambient_light_color = Color("afbcd1")
	env.fog_enabled = true
	env.fog_density = .004
	$Camera.environment = env
	var sun := DirectionalLight3D.new()
	sun.rotation_degrees = Vector3(-48, -32, 0)
	sun.shadow_enabled = true
	add_child(sun)
	var city := StaticBody3D.new()
	add_child(city)
	box(city, Vector3.DOWN, Vector3(164, 2, 164), "39404b", true)
	for i in range(4):
		var axis := Node3D.new()
		axis.rotation.y = i * PI / 2
		city.add_child(axis)
		for j in range(13):
			box(axis, Vector3(0, .01, 6 * j + 3), Vector3(.16, .02, 3), "ffc555")
		var wall := StaticBody3D.new()
		axis.add_child(wall)
		box(wall, Vector3(81, 2, 0), Vector3(1, 4, 164), "d6b596", true)
	for x in [-60, -20, 20, 60]:
		for z in [-60, -20, 20, 60]:
			var center := Vector3(x, 0, z)
			box(city, center, Vector3(28, .09, 28), "cec8be")
			var h := randf_range(6, 31)
			box(
				city,
				center + Vector3.UP * h / 2,
				Vector3(22, h, 22),
				["e8aa86", "f6dfba", "92abbb"].pick_random(),
				true
			)
			for floor_y in range(3, int(h), 4):
				box(city, center + Vector3.UP * floor_y, Vector3(22.1, 1.6, 22.1), "315673")
			var npc := Node3D.new()
			add_child(npc)
			npc.position = center + Vector3(-12, .95, 0)
			person(npc, ["ff684b", "45ceb4", "ffe464"].pick_random())
			walkers.append(npc)
	for p in [Vector3(3, .8, 5), Vector3(-3, .8, -11), Vector3(3, .8, 30), Vector3(-3, .8, -32)]:
		var car := Car.new()
		car.position = p
		car.police = abs(p.z) > 20
		add_child(car)


func _physics_process(delta):
	for npc in walkers:
		npc.position.z += delta * 1.5 * cos(npc.rotation.y)
		if absf(npc.position.z - snappedf(npc.position.z - 20, 40) - 20) > 11:
			npc.rotate_y(PI)
