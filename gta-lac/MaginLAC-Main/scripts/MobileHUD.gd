extends CanvasLayer

const MOVES = ["move_left", "move_right", "move_up", "move_down"]
var fingers := {}
var buttons := {}
var stars := Label.new()
var knob: Label
var origin: Vector2
@onready var player = get_node("../Player")


func badge(text, diameter, tint):
	var label := Label.new()
	label.text = text
	label.horizontal_alignment = HORIZONTAL_ALIGNMENT_CENTER
	label.vertical_alignment = VERTICAL_ALIGNMENT_CENTER
	label.size = Vector2.ONE * diameter
	label.mouse_filter = Control.MOUSE_FILTER_IGNORE
	var style := StyleBoxFlat.new()
	style.bg_color = Color(tint)
	style.set_corner_radius_all(int(diameter / 2))
	style.set_border_width_all(2)
	style.border_color = Color("ffffff77")
	label.add_theme_stylebox_override("normal", style)
	add_child(label)
	return label


func _ready():
	var screen := get_viewport().get_visible_rect().size
	origin = Vector2(158, screen.y - 156)
	badge("", 190, "10233688").position = origin - Vector2.ONE * 95
	knob = badge("", 80, "42dccec0")
	knob.position = origin - Vector2.ONE * 40
	var actions := ["shoot", "jump", "interact", "ragdoll_toggle"]
	var offsets := [Vector2(106, 117), Vector2(237, 109), Vector2(114, 252), Vector2(258, 230)]
	for i in 4:
		var button = badge(
			["SHOOT", "JUMP", "ENTER CAR", "RAGDOLL"][i], 112, "c34432dd" if i == 0 else "102336bb"
		)
		button.position = screen - offsets[i] - Vector2.ONE * 56
		button.pivot_offset = Vector2.ONE * 56
		buttons[actions[i]] = button
	add_child(stars)
	stars.position = Vector2(screen.x - 270, 30)
	stars.add_theme_font_size_override("font_size", 26)
	stars.modulate = Color("ffda57")
	badge("+", 28, "10233655").position = screen / 2 - Vector2.ONE * 14


func _process(_delta):
	buttons.interact.text = "EXIT CAR" if player.car else "ENTER CAR"
	stars.text = "WANTED  " + "★".repeat(player.wanted) + "☆".repeat(5 - player.wanted)


func steer(offset: Vector2):
	var v := (offset / 72).limit_length()
	knob.position = origin - Vector2.ONE * 40 + v * 72
	var values := [-v.x, v.x, -v.y, v.y]
	for i in 4:
		if values[i] > .1:
			Input.action_press(MOVES[i], values[i])
		else:
			Input.action_release(MOVES[i])


func release(id):
	var action = fingers.get(id)
	fingers.erase(id)
	if not action or action in fingers.values():
		return
	if action == "stick":
		steer(Vector2.ZERO)
	else:
		Input.action_release(action)
		if buttons.has(action):
			buttons[action].scale = Vector2.ONE


func _notification(what):
	if what == NOTIFICATION_APPLICATION_FOCUS_OUT:
		for id in fingers.keys():
			release(id)


func _input(event):
	if event is InputEventScreenTouch:
		if not event.pressed:
			release(event.index)
			return
		for action in buttons:
			if buttons[action].get_rect().has_point(event.position):
				fingers[event.index] = action
				buttons[action].scale = Vector2.ONE * .9
				Input.action_press(action)
				Input.vibrate_handheld(24)
				return
		if event.position.distance_to(origin) < 128:
			fingers[event.index] = "stick"
			steer(event.position - origin)
		elif event.position.x > get_viewport().get_visible_rect().size.x / 2:
			fingers[event.index] = "camera_look"
			Input.action_press("camera_look")
	elif event is InputEventScreenDrag:
		match fingers.get(event.index):
			"stick":
				steer(event.position - origin)
			"camera_look":
				player.look(event.relative)
