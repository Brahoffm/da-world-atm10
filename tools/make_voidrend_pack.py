"""Builds server/datapacks/Voidrend.zip: the Voidrend sword enchantment (levels I-III).

The enchantment itself does nothing on its own: dw_voidrend.js reads its level and runs the charge and the slash.
It is left out of every enchantment tag (enchanting table, loot, villager trades), so the Hollow Merchant is the
only place to get it. It fits every sword (#minecraft:enchantable/sword) and Emptiness, the Hollow Blade.
Run from the repo root: python tools/make_voidrend_pack.py
"""
import json, zipfile, os

OUT = os.path.join('server', 'datapacks', 'Voidrend.zip')
files = {
    'pack.mcmeta': {'pack': {'pack_format': 48, 'description': 'Event Horizon - Voidrend, the Hollow Merchant\'s sword enchantment'}},
    'data/dwquests/tags/item/voidrend_able.json': {'values': ['#minecraft:enchantable/sword', {'id': 'dwquests:emptiness', 'required': False}]},
    'data/dwquests/enchantment/voidrend.json': {
        'description': {'translate': 'enchantment.dwquests.voidrend', 'fallback': 'Voidrend', 'color': 'light_purple'},
        'supported_items': '#dwquests:voidrend_able',
        'weight': 1,
        'max_level': 3,
        'min_cost': {'base': 30, 'per_level_above_first': 10},
        'max_cost': {'base': 60, 'per_level_above_first': 10},
        'anvil_cost': 4,
        'slots': ['mainhand'],
    },
}
os.makedirs(os.path.dirname(OUT), exist_ok=True)
with zipfile.ZipFile(OUT, 'w', zipfile.ZIP_DEFLATED) as z:
    for name, data in files.items():
        z.writestr(name, json.dumps(data, indent=2))
print(OUT, os.path.getsize(OUT), 'bytes')
