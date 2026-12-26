scoreboard players add #fast st.timer 1
scoreboard players add #slow st.timer 1
execute if score #fast st.timer matches 40.. run function skilltrees:pulse
execute if score #slow st.timer matches 900.. run function skilltrees:nourish
