execute at @e[type=marker,tag=spawnhub_center,limit=1] run forceload add ~-85 ~23 ~-45 ~45
execute at @e[type=marker,tag=spawnhub_center,limit=1] run kill @e[type=block_display,tag=dw_rift_disc_island,distance=..150]
schedule function dwrift:remove_ledge_1 40t
