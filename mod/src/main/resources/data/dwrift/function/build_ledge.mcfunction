execute unless entity @e[type=marker,tag=spawnhub_center,limit=1] run tellraw @a {"text":"No spawnhub marker found.","color":"red"}
execute at @e[type=marker,tag=spawnhub_center,limit=1] run forceload add ~-85 ~23 ~-45 ~45
tellraw @a {"text":"Opening the Hollow Rift...","color":"light_purple"}
schedule function dwrift:build_ledge_1 40t
