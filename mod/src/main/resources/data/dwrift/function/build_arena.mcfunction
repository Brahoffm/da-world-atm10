execute in dwquests:the_hollow run forceload add -64 -64 64 64
tellraw @a[tag=dw_admin_build] {"text":"Building the Hollow...","color":"light_purple"}
schedule function dwrift:build_arena_1 40t
