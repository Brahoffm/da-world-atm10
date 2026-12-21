"""Builds server/datapacks/VoidMetal.zip: the Void Metal for Silent Gear, and the Void Ingot's and Void Scythe's recipes.

Balance (from the pack's own files: Uru Metal and Unobtainium both have 35 attack damage):
  - pure Void Metal: 43 attack damage, 18.5 speed, 16,000 durability, 12 magic damage, Unobtainium mining tier
  - it alloys (category "metal"); an alloy is the average of its metals x synergy (2 metals start at 119%,
    minus 0.1% per point of rarity gap). Rarity 230 against Uru's 200 makes Uru + Void about 39 x 1.16 = ~45,
    the best alloy in the pack, and Void + Unobtainium (rarity 99) about 39 x 1.06 = ~41.
  - on a katana (blade: material x 1.15 + 4, +1 base in the tooltip): pure Void ~54.5, Uru + Void ~57,
    against ~49 for an Uru + Unobtainium alloy.
The Void Ingot item itself is registered in kubejs/startup_scripts/dw_villagers.js (version 4).
Run from the repo root: python tools/make_void_metal_pack.py
"""
import json, zipfile, os

OUT = os.path.join('server', 'datapacks', 'VoidMetal.zip')
material = {
    'type': 'silentgear:simple',
    'parent': 'silentgear:empty',
    'crafting': {
        'can_salvage': True,
        'categories': ['metal', 'endgame'],
        'gear_type_blacklist': [],
        'ingredient': {'item': 'dwquests:void_ingot'},
        'part_substitutes': {},
    },
    'display': {
        'color': '#FF3A1A66',
        'main_texture_type': 'HIGH_CONTRAST',
        'name': {'translate': 'material.dwquests.void_metal', 'fallback': 'Void Metal'},
        'name_prefix': '',
    },
    'properties': {
        'silentgear:main': {
            'attack_damage': 43.0,
            'attack_speed': 18.5,
            'durability': 16000.0,
            'magic_damage': 12.0,
            'enchantment_value': 1500.0,
            'harvest_speed': 30.0,
            'harvest_tier': {'incorrect_blocks_for_tool': 'c:incorrect_for_unobtainium_tool', 'level_hint': '7', 'name': 'unobtainium'},
            'armor': 92.0, 'armor/helmet': 20.0, 'armor/chestplate': 26.0, 'armor/leggings': 26.0, 'armor/boots': 20.0,
            'armor_durability': 125.0,
            'armor_toughness': 100.0,
            'magic_armor': 620.0,
            'ranged_damage': 9.0,
            'projectile_speed': 2.0,
            'projectile_accuracy': 2.5,
            'draw_speed': 0.5,
            'charging_value': 1.5,
            'repair_value': 0.5,
            'rarity': 230.0,
            'traits': [
                {'trait': 'silentgear:malleable', 'level': 5, 'conditions': []},
                {'trait': 'silentgear:void_ward', 'level': 1, 'conditions': []},
            ],
        },
        'silentgear:rod': {
            'durability': {'operation': 'MULTIPLY_TOTAL', 'value': 3.5},
            'enchantment_value': {'operation': 'ADD', 'value': 23.0},
            'rarity': {'operation': 'MULTIPLY_TOTAL', 'value': 99.0},
            'traits': [{'trait': 'silentgear:hard', 'level': 5, 'conditions': [{'type': 'silentgear:material_ratio', 'ratio': 0.66}]}],
        },
        'silentgear:tip': {
            'durability': {'operation': 'ADD', 'value': 16.0},
            'armor_durability': {'operation': 'ADD', 'value': 10.0},
            'harvest_speed': {'operation': 'ADD', 'value': 6.0},
            'magic_damage': {'operation': 'ADD', 'value': 2.0},
            'rarity': {'operation': 'ADD', 'value': 60.0},
            'traits': [
                {'trait': 'silentgear:malleable', 'level': 5, 'conditions': []},
                {'trait': 'silentgear:hard', 'level': 5, 'conditions': []},
            ],
        },
    },
}
recipe = {
    'type': 'minecraft:crafting_shaped',
    'category': 'misc',
    'pattern': ['EME', 'ONO', 'EME'],
    'key': {
        'E': {'item': 'minecraft:echo_shard'},
        'M': {'item': 'dwquests:hollow_mark'},
        'O': {'item': 'allthecompressed:obsidian_4x'},
        'N': {'item': 'minecraft:netherite_ingot'},
    },
    'result': {'id': 'dwquests:void_ingot', 'count': 1},
}
files = {
    'pack.mcmeta': {'pack': {'pack_format': 48, 'description': 'Da World Inc. - the Void Metal for Silent Gear, and the Void Ingot and Void Scythe recipes'}},
    'data/dwquests/silentgear_materials/void_metal.json': material,
    'data/dwquests/recipe/void_ingot.json': recipe,
    # the Void Scythe: five Void Ingots for the blade, a Hollow Mark for the black hole, an Unobtainium rod for the snath
    'data/dwquests/recipe/void_scythe.json': {
        'type': 'minecraft:crafting_shaped', 'category': 'equipment',
        'pattern': ['VVV', ' MV', 'R  '],
        'key': {'V': {'item': 'dwquests:void_ingot'}, 'M': {'item': 'dwquests:hollow_mark'},
                'R': {'item': 'allthemodium:unobtainium_rod'}},
        'result': {'id': 'dwquests:void_scythe', 'count': 1}},
}
os.makedirs(os.path.dirname(OUT), exist_ok=True)
with zipfile.ZipFile(OUT, 'w', zipfile.ZIP_DEFLATED) as z:
    for name, data in files.items():
        z.writestr(name, json.dumps(data, indent=2))
print(OUT, os.path.getsize(OUT), 'bytes')
