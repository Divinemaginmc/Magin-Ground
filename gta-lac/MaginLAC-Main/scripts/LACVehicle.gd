extends VehicleBody3D

var police := false
var driven := false
var motor := AudioStreamPlayer3D.new()


func _ready():
	mass = 850
	can_sleep = false
	var city = get_parent()
	if not police:
		add_to_group("cars")
	city.box(
		self,
		Vector3.UP * .44,
		Vector3(1.85, .65, 4),
		"172136" if police else ("ff5533" if position.x > 0 else "26bbcf"),
		true
	)
	city.box(self, Vector3.UP * .99, Vector3(1.58, .55, 2.1), "25394b", true)
	for side in [-1, 1]:
		city.box(self, Vector3(side * .64, .5, 2), Vector3(.42, .2, .08), "fff5cc")
		if police:
			city.box(
				self,
				Vector3(side * .33, 1.36, 0),
				Vector3(.66, .2, .3),
				"ff2233" if side > 0 else "2266ff"
			)
		for end in [-1, 1]:
			var wheel := VehicleWheel3D.new()
			wheel.position = Vector3(side * .88, .31, end * 1.32)
			wheel.wheel_radius = .36
			wheel.wheel_rest_length = .29
			wheel.suspension_stiffness = 45
			wheel.use_as_traction = true
			wheel.use_as_steering = end > 0
			add_child(wheel)
			var tire := MeshInstance3D.new()
			var cylinder := CylinderMesh.new()
			cylinder.top_radius = .36
			cylinder.bottom_radius = .36
			cylinder.height = .27
			tire.mesh = cylinder
			tire.material_override = city.materials["192844"]
			tire.rotation.z = PI / 2
			wheel.add_child(tire)
	var sound := AudioStreamWAV.new()
	sound.format = AudioStreamWAV.FORMAT_8_BITS
	sound.mix_rate = 8000
	sound.loop_mode = AudioStreamWAV.LOOP_FORWARD
	sound.loop_end = 160
	var data := PackedByteArray()
	for i in 160:
		data.append(int(32 * sin(i * TAU / 160) + 12 * sin(i * TAU / 40)) & 255)
	sound.data = data
	motor.stream = sound
	add_child(motor)


func _physics_process(delta):
	var player = get_parent().get_node("Player")
	var gas := 0.0
	var turn := 0.0
	brake = 25
	if driven:
		gas = Input.get_axis("move_down", "move_up")
		turn = -Input.get_axis("move_left", "move_right")
		brake = 35 if gas * linear_velocity.dot(basis.z) < -1 else 0
	elif police and player.wanted > 0:
		var goal: Vector3 = player.focus()
		# Approach along the nearest cross street rather than cutting through blocks.
		if absf(position.z - goal.z) > 6 and absf(position.x - goal.x) > 6:
			if absf(position.z - snappedf(position.z, 40)) > 4:
				goal.x = snappedf(position.x, 40)
				goal.z = snappedf(goal.z, 40)
			else:
				goal.z = snappedf(position.z, 40)
		var local := to_local(goal)
		turn = clampf(atan2(local.x, local.z), -.55, .55)
		gas = 1 if linear_velocity.length() < 12 else 0
		brake = 0
	steering = move_toward(steering, turn * .49, delta * 2)
	engine_force = gas * 1500 if linear_velocity.length() < 26 else 0
	motor.pitch_scale = .85 + linear_velocity.length() * .09
	if driven != motor.playing:
		if driven:
			motor.play()
		else:
			motor.stop()
