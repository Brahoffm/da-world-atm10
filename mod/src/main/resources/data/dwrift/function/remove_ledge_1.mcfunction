execute at @e[type=marker,tag=spawnhub_center,limit=1] run function dwrift:remove_ledge_1_blocks
execute at @e[type=marker,tag=spawnhub_center,limit=1] run forceload remove ~-85 ~23 ~-45 ~45
tellraw @a {"text":"The Hollow Rift ledge was removed.","color":"gray"}
