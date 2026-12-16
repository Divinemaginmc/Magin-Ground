extends CharacterBody3D

var car = null
var wanted := 0
var heat := 0.0
var yaw := PI
var pitch := -.22
var model := Node3D.new()
var flash := OmniLight3D.new()
var hit := MeshInstance3D.new()
var fallen: RigidBody3D
var recovery := 0.0
var collider := CollisionShape3D.new()
@onready var camera: Camera3D = get_node("../Camera")


func _ready():
	collider.shape = CapsuleShape3D.new()
	collider.shape.radius = .4
	collider.shape.height = 1.8
	add_child(collider)
	add_child(model)
	get_parent().person(model, "14bdb3")
	model.add_child(flash)
	flash.position = Vector3(.45, .3, .68)
	flash.light_color = Color.ORANGE
	flash.light_energy = 6
	flash.hide()
	hit.mesh = SphereMesh.new()
	hit.scale = Vector3.ONE * .18
	get_parent().call_deferred("add_child", hit)
	hit.hide()
	camera.position = position + Vector3(0, 2, -5)


func look(d: Vector2):
	yaw -= d.x * .005
	pitch = clampf(pitch - d.y * .004, -1.1, .45)


func _unhandled_input(event):
	if (
		event is InputEventMouseMotion
		and (event.button_mask & MOUSE_BUTTON_MASK_RIGHT or Input.is_action_pressed("camera_look"))
	):
		look(event.relative)


func focus() -> Vector3:
	if car:
		return car.position
	if fallen:
		return fallen.position
	return position


func _process(delta):
	var aim := Basis.from_euler(Vector3(pitch, yaw, 0))
	var target := focus() + Vector3.UP * (1.7 if car else .84)
	var dest: Vector3 = target + aim.z * (8 if car else 5) + aim.x * (0.0 if car else .72)
	var query := PhysicsRayQueryParameters3D.create(target, dest)
	query.exclude = [get_rid(), car.get_rid() if car else get_rid()]
	var result := get_world_3d().direct_space_state.intersect_ray(query)
	if result:
		dest = result.position + result.normal * .18
	camera.position = camera.position.lerp(dest, 1 - exp(-12 * delta))
	camera.basis = aim


func shoot():
	wanted = mini(5, wanted + 1)
	heat = 20
	flash.show()
	var ray := PhysicsRayQueryParameters3D.create(
		camera.position, camera.position - camera.basis.z * 150, 1, [get_rid()]
	)
	var point := get_world_3d().direct_space_state.intersect_ray(ray)
	if point:
		hit.position = point.position
		hit.show()
	await get_tree().create_timer(.09).timeout
	flash.hide()
	hit.hide()


func interact():
	if car:
		var shape := PhysicsShapeQueryParameters3D.new()
		shape.shape = collider.shape
		for side in [-2, 2]:
			shape.transform = Transform3D(
				Basis.IDENTITY, car.position + car.basis.x * side + Vector3.UP * 1.1
			)
			if get_world_3d().direct_space_state.intersect_shape(shape).is_empty():
				position = shape.transform.origin
				car.driven = false
				car = null
				collider.disabled = false
				show()
				return
	else:
		for candidate in get_tree().get_nodes_in_group("cars"):
			if position.distance_to(candidate.position) < 4:
				car = candidate
				car.driven = true
				yaw = car.rotation.y + PI
				collider.disabled = true
				hide()
				return


func knockdown():
	collider.disabled = true
	fallen = RigidBody3D.new()
	fallen.position = position
	var body := CollisionShape3D.new()
	body.shape = collider.shape
	fallen.add_child(body)
	get_parent().add_child(fallen)
	model.reparent(fallen)
	fallen.apply_impulse(velocity * .4 + Vector3.UP * 2 + camera.basis.z * 3, Vector3.UP * .65)
	recovery = 2.5


func _physics_process(delta):
	heat -= delta
	if heat <= 0:
		wanted = 0
	var toggle := Input.is_action_just_pressed("ragdoll_toggle")
	if fallen:
		recovery -= delta
		if toggle or recovery <= 0:
			position = fallen.position + Vector3.UP * .65
			model.reparent(self)
			create_tween().tween_property(model, "transform", Transform3D.IDENTITY, .32)
			fallen.queue_free()
			fallen = null
			collider.disabled = false
			velocity = Vector3.ZERO
		return
	if Input.is_action_just_pressed("interact"):
		interact()
	if car:
		return
	if toggle:
		knockdown()
		return
	if Input.is_action_just_pressed("shoot"):
		shoot()
	var stick := Input.get_vector("move_left", "move_right", "move_up", "move_down")
	var direction := Vector3(stick.x, 0, stick.y).rotated(Vector3.UP, yaw)
	velocity.x = move_toward(velocity.x, direction.x * 7, delta * 32)
	velocity.z = move_toward(velocity.z, direction.z * 7, delta * 32)
	velocity.y -= delta * 21
	if is_on_floor() and Input.is_action_just_pressed("jump"):
		velocity.y = 8
	rotation.y = yaw + PI
	move_and_slide()
