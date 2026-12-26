scoreboard players set #fast st.timer 0
effect give @a[tag=st_has_darksight,y=-64,dy=104] minecraft:night_vision 15 0 true
effect give @a[tag=st_has_spelunker,y=-64,dy=63] minecraft:haste 4 0 true
effect give @a[tag=st_has_bedrockborn,y=-64,dy=63] minecraft:resistance 4 0 true
execute as @a[tag=st_has_pickhaste] if items entity @s weapon.mainhand #minecraft:pickaxes run effect give @s minecraft:haste 4 0 true
execute as @a[tag=st_has_dolphin] at @s if block ~ ~ ~ minecraft:water run effect give @s minecraft:dolphins_grace 3 0 true
execute as @a[tag=st_has_aquaeyes] at @s anchored eyes if block ^ ^ ^ minecraft:water run effect give @s minecraft:night_vision 15 0 true
execute as @a[tag=st_has_waterbreathing] at @s if block ~ ~1 ~ minecraft:water run effect give @s minecraft:water_breathing 4 0 true
