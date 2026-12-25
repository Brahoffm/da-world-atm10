"""Builds the Hollow Merchant files.

  HollowMerchant.zip          - server datapack: the Hollow Gate fight (Gateways to Eternity)
  hollow_assets/kubejs/...    - player-side textures and names, copied into the player pack

Run hollow_merchant_art.py first (it draws the textures).
"""
import json, os, shutil, sys, zipfile
# Needs: pip install pillow
from PIL import Image

HERE = os.path.dirname(os.path.abspath(__file__))
ART = os.path.join(HERE, "previews", "hollow")

def mods(hp, armor, dmg, kb=0.0, speed=0.0):
    m = [{"attribute": "generic.max_health", "operation": "add_multiplied_total", "value": hp},
         {"attribute": "generic.armor", "operation": "add_value", "value": armor},
         {"attribute": "generic.attack_damage", "operation": "add_multiplied_total", "value": dmg}]
    if kb: m.append({"attribute": "generic.knockback_resistance", "operation": "add_value", "value": kb})
    if speed: m.append({"attribute": "generic.movement_speed", "operation": "add_multiplied_total", "value": speed})
    return m

def named(entity, name, color="dark_purple"):
    return {"CustomNameVisible": 1, "CustomName": json.dumps({"text": name, "color": color})}

def stack(item, count):
    return {"type": "gateways:stack", "stack": {"id": item, "count": count}}

gate = {
    "size": "large",
    "color": "#6a3cc2",
    "waves": [
        {   # wave 1: echoes of the end
            "entities": [{"entity": "minecraft:enderman", "count": 4},
                         {"entity": "minecraft:phantom", "count": 3}],
            "modifiers": mods(0.25, 4, 0.25),
            "rewards": [{"type": "gateways:entity_loot", "entity": "minecraft:enderman", "rolls": 20},
                        {"type": "gateways:experience", "experience": 150, "orb_size": 10}],
            "max_wave_time": 1200, "setup_time": 120},
        {   # wave 2: the hollowed
            "entities": [{"entity": "minecraft:wither_skeleton", "count": 5},
                         {"entity": "minecraft:vex", "count": 4},
                         {"entity": "minecraft:enderman", "count": 3}],
            "modifiers": mods(0.5, 6, 0.4, 0.1),
            "rewards": [{"type": "gateways:entity_loot", "entity": "minecraft:wither_skeleton", "rolls": 20},
                        {"type": "gateways:experience", "experience": 250, "orb_size": 10}],
            "max_wave_time": 1600, "setup_time": 160},
        {   # wave 3: his guard
            "entities": [{"entity": "minecraft:wither_skeleton", "count": 4, "nbt": named("minecraft:wither_skeleton", "Hollow Sentinel"),
                          "modifiers": [{"type": "gateways:gear_set", "gear_set": "gateways:iron_with_diamond"}]},
                         {"entity": "minecraft:evoker", "count": 2, "nbt": named("minecraft:evoker", "Hollow Caller")},
                         {"entity": "minecraft:phantom", "count": 4}],
            "modifiers": mods(0.8, 8, 0.5, 0.2),
            "rewards": [{"type": "gateways:entity_loot", "entity": "minecraft:evoker", "rolls": 4},
                        {"type": "gateways:experience", "experience": 400, "orb_size": 20}],
            "max_wave_time": 2000, "setup_time": 200},
        {   # wave 4: the boss
            "entities": [{"entity": "minecraft:wither_skeleton", "count": 1, "desc": "The Remnant",
                          "nbt": dict(named("minecraft:wither_skeleton", "The Remnant", "light_purple"), PersistenceRequired=1),
                          "modifiers": [{"type": "gateways:gear_set", "gear_set": "gateways:iron_with_diamond"},
                                        {"attribute": "generic.max_health", "operation": "add_value", "value": 380},
                                        {"attribute": "generic.armor", "operation": "add_value", "value": 14},
                                        {"attribute": "generic.armor_toughness", "operation": "add_value", "value": 8},
                                        {"attribute": "generic.attack_damage", "operation": "add_multiplied_total", "value": 1.5},
                                        {"attribute": "generic.knockback_resistance", "operation": "add_value", "value": 0.8},
                                        {"attribute": "generic.scale", "operation": "add_value", "value": 0.6}]},
                         {"entity": "minecraft:vex", "count": 6}],
            "modifiers": mods(0.5, 6, 0.5),
            "rewards": [{"type": "gateways:experience", "experience": 1000, "orb_size": 25}],
            "max_wave_time": 3000, "setup_time": 240},
    ],
    "rewards": [stack("minecraft:netherite_scrap", 4), stack("minecraft:echo_shard", 8),
                stack("minecraft:ender_pearl", 16), stack("minecraft:experience_bottle", 32),
                stack("minecraft:enchanted_golden_apple", 1)],
    "failures": [{"type": "gateways:summon", "entity": {"entity": "minecraft:vex", "count": 4}}],
}

zp = os.path.join(HERE, "HollowMerchant.zip")
with zipfile.ZipFile(zp, "w", zipfile.ZIP_DEFLATED) as z:
    z.writestr("pack.mcmeta", json.dumps({"pack": {"pack_format": 48, "description": "Event Horizon - the Hollow Merchant's Hollow Gate"}}, indent=1))
    z.writestr("data/dwquests/gateways/hollow_gate.json", json.dumps(gate, indent=1))
print("HollowMerchant.zip", os.path.getsize(zp), "bytes")

# ---------------- player-side assets ----------------
A = os.path.join(HERE, "hollow_assets", "kubejs", "assets", "dwquests")
shutil.rmtree(os.path.join(HERE, "hollow_assets"), ignore_errors=True)
for d in ("textures/entity/villager/profession", "textures/entity/zombie_villager/profession", "textures/item", "lang"):
    os.makedirs(os.path.join(A, d), exist_ok=True)
tex = Image.open(os.path.join(ART, "hollow_merchant.png"))
tex.save(os.path.join(A, "textures/entity/villager/profession/hollow_merchant.png"))
tex.save(os.path.join(A, "textures/entity/zombie_villager/profession/hollow_merchant.png"))
Image.open(os.path.join(ART, "items", "hollow_mark.png")).save(os.path.join(A, "textures/item/hollow_mark.png"))
Image.open(os.path.join(ART, "items", "emptiness_blade.png")).save(os.path.join(A, "textures/item/emptiness.png"))
lang = {
    "entity.minecraft.villager.dwquests.engineer": "Engineer",
    "entity.minecraft.villager.dwquests.network_tech": "Network Tech",
    "entity.minecraft.villager.dwquests.technician": "Technician",
    "entity.minecraft.villager.dwquests.hollow_merchant": "The Hollow Merchant",
    "item.dwquests.hollow_mark": "Hollow Mark",
    "item.dwquests.emptiness": "Emptiness, the Hollow Blade",
    "gateways.hollow_gate": "The Hollow Gate",
    "gateways.dwquests.hollow_gate": "The Hollow Gate",
    "dwquests.hollow_gate": "The Hollow Gate",
}
json.dump(lang, open(os.path.join(A, "lang/en_us.json"), "w", encoding="utf-8"), indent=1)
print("assets:", sorted(os.path.relpath(os.path.join(r, f), A) for r, _, fs in os.walk(A) for f in fs))
