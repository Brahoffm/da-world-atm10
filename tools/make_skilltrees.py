"""Builds SkillTrees.zip: five gated Pufferfish's Skills trees for ATM10 (MC 1.21.1).

Every tree: root -> 4 branches. Each branch has 3 tiers; each tier ends in that branch's god-tier perk.
Tier 1 opens from the root. Tier 2 and 3 of a branch open only through a Link node that needs the
previous tier's god perk in BOTH neighbouring branches (required_skills = 2). Tier 3 has an either/or
choice. Capstones need CAP_SHARE of the tree's points already spent.

Rewards are attributes (vanilla, Pufferfish's Attributes, Apothic Attributes, FTB Ultimine, NeoForge)
or player tags "st_<key>_<value>_<node>" that kubejs/server_scripts/skilltrees_perks.js and the
datapack's tick functions read.
"""
import json, os, zipfile

NS = "skilltrees"
HERE = os.path.dirname(os.path.abspath(__file__))
OUT = os.path.join(HERE, "SkillTrees.zip")
TIER_COST = {1: 1, 2: 2, 3: 3}
LINK_COST = {2: 2, 3: 3}
CAP_COST = 5
CAP_SHARE = 0.55
# Points come at 35% of the original rate (65% slower): each level costs 1/0.35 = 2.857x the original XP.
XP_CURVE = "min(30 + 6 * level + 0.08 * level ^ 2, 3000) * 2.857"
BG = "minecraft:textures/gui/advancements/backgrounds/%s.png"
files = {}

def put(path, obj):
    files[path] = obj if isinstance(obj, str) else json.dumps(obj, indent=1)

# ---------------- reward helpers ----------------
ATTR = {  # short key -> (attribute id, operation)
 "attack_speed": ("minecraft:generic.attack_speed", "multiply_base"),
 "max_health": ("minecraft:generic.max_health", "addition"),
 "armor": ("minecraft:generic.armor", "addition"),
 "toughness": ("minecraft:generic.armor_toughness", "addition"),
 "kb_resist": ("minecraft:generic.knockback_resistance", "addition"),
 "attack_reach": ("minecraft:player.entity_interaction_range", "addition"),
 "block_reach": ("minecraft:player.block_interaction_range", "addition"),
 "sweep": ("minecraft:player.sweeping_damage_ratio", "addition"),
 "walk": ("minecraft:generic.movement_speed", "multiply_base"),
 "jump": ("minecraft:generic.jump_strength", "addition"),
 "safe_fall": ("minecraft:generic.safe_fall_distance", "addition"),
 "fall_dmg": ("minecraft:generic.fall_damage_multiplier", "multiply_base"),
 "step": ("minecraft:generic.step_height", "addition"),
 "oxygen": ("minecraft:generic.oxygen_bonus", "addition"),
 "water_move": ("minecraft:generic.water_movement_efficiency", "addition"),
 "sneak": ("minecraft:player.sneaking_speed", "multiply_base"),
 "slow_blocks": ("minecraft:generic.movement_efficiency", "addition"),
 "underwater_mine": ("minecraft:player.submerged_mining_speed", "addition"),
 "burn_time": ("minecraft:generic.burning_time", "multiply_base"),
 "luck": ("minecraft:generic.luck", "addition"),
 "swim": ("neoforge:swim_speed", "addition"),
 "melee": ("puffish_attributes:melee_damage", "multiply_base"),
 "sword": ("puffish_attributes:sword_damage", "multiply_base"),
 "axe_dmg": ("puffish_attributes:axe_damage", "multiply_base"),
 "ranged": ("puffish_attributes:ranged_damage", "multiply_base"),
 "regen": ("puffish_attributes:natural_regeneration", "multiply_base"),
 "pickaxe": ("puffish_attributes:pickaxe_speed", "multiply_base"),
 "shovel": ("puffish_attributes:shovel_speed", "multiply_base"),
 "axe_speed": ("puffish_attributes:axe_speed", "multiply_base"),
 "mining": ("puffish_attributes:mining_speed", "multiply_base"),
 "breaking": ("puffish_attributes:breaking_speed", "multiply_base"),
 "fortune": ("puffish_attributes:fortune", "addition"),
 "orb_xp": ("puffish_attributes:experience", "multiply_base"),
 "sprint": ("puffish_attributes:sprinting_speed", "multiply_base"),
 "eat": ("puffish_attributes:consuming_speed", "multiply_base"),
 "stamina": ("puffish_attributes:stamina", "addition"),
 "mount": ("puffish_attributes:mount_speed", "multiply_base"),
 "stealth": ("puffish_attributes:stealth", "addition"),
 "pet_dmg": ("puffish_attributes:tamed_damage", "multiply_base"),
 "anvil": ("puffish_attributes:repair_cost", "multiply_base"),
 "crit_chance": ("apothic_attributes:crit_chance", "addition"),
 "crit_dmg": ("apothic_attributes:crit_damage", "addition"),
 "pierce": ("apothic_attributes:armor_pierce", "addition"),
 "life_steal": ("apothic_attributes:life_steal", "addition"),
 "dodge": ("apothic_attributes:dodge_chance", "addition"),
 "healing": ("apothic_attributes:healing_received", "addition"),
 "overheal": ("apothic_attributes:overheal", "addition"),
 "xp": ("apothic_attributes:experience_gained", "addition"),
 "draw": ("apothic_attributes:draw_speed", "addition"),
 "arrow": ("apothic_attributes:arrow_damage", "addition"),
 "elytra": ("apothic_attributes:elytra_flight", "addition"),
 "ult_blocks": ("ftbultimine:max_blocks_modifier", "addition"),
 "ult_hunger": ("ftbultimine:exhaustion_modifier", "addition"),
}

def A(key, v):
    a, op = ATTR[key]
    return ("attr", a, op, v)

def T(key, v=1):
    """Perk tag read by the KubeJS script / tick functions. v is a whole number (usually a percent)."""
    return ("tag", key, int(v))

HUNGER = lambda pct: A("stamina", round(4 / (1 - pct) - 4, 3))   # stamina value that cuts hunger by pct

def S(title, desc, icon, *rewards):
    return dict(title=title, desc=desc, icon=icon, rewards=list(rewards))

# ---------------- tree builder ----------------
class Tree:
    def __init__(self, cid, title, desc, icon, bg):
        self.cid, self.title, self.desc, self.icon, self.bg = cid, title, desc, icon, bg
        self.defs, self.skills, self.uni, self.excl = {}, {}, [], []
        self.n = 0
        self.add("root", S(title, desc, icon), 0, 0, cost=1, frame="goal", size=1.7, root=True)

    def rewards(self, sid, rs):
        out = []
        for r in rs:
            if r[0] == "attr":
                out.append({"type": "puffish_skills:attribute",
                            "data": {"attribute": r[1], "value": r[3], "operation": r[2]}})
            else:
                out.append({"type": "puffish_skills:tag",
                            "data": {"tag": "st_%s_%d_%s_%s" % (r[1], r[2], self.cid[:3], sid)}})
        return out

    def add(self, sid, sk, x, y, cost, frame="task", size=1.0, root=False, **extra):
        d = {"title": sk["title"], "description": sk["desc"],
             "icon": {"type": "item", "data": {"item": sk["icon"]}},
             "frame": {"type": "advancement", "data": {"frame": frame}},
             "size": size, "cost": cost, "rewards": self.rewards(sid, sk["rewards"])}
        d.update(extra)
        self.defs[sid] = d
        self.skills[sid] = {"definition": sid, "x": round(x), "y": round(y), "root": root}
        return sid

    def build(self, branches, links):
        dirs = [(0, -1), (1, 0), (0, 1), (-1, 0)]
        STEP, START, GAP, SIDE = 42, 70, 95, 30
        ends = {}     # (b, tier) -> god sid
        starts = {}   # (b, tier) -> first sid
        reach = {}    # (b, tier) -> distance of god node
        for b, br in enumerate(branches):
            dx, dy = dirs[b]; px, py = -dy, dx
            along = START
            for tier in (1, 2, 3):
                items = br["t%d" % tier]
                prev, first = None, None
                for i, it in enumerate(items):
                    is_god = i == len(items) - 1
                    if isinstance(it, tuple):              # either/or choice
                        sa = self.add("%s_t%d_c1" % (br["name"], tier), it[0],
                                      dx * along + px * SIDE, dy * along + py * SIDE, TIER_COST[tier])
                        sb = self.add("%s_t%d_c2" % (br["name"], tier), it[1],
                                      dx * along - px * SIDE, dy * along - py * SIDE, TIER_COST[tier])
                        self.excl.append([sa, sb])
                        for s in (sa, sb):
                            if prev: self.uni.append([prev, s])
                        prev = (sa, sb)
                    else:
                        sid = "%s_t%d_%s" % (br["name"], tier, "god" if is_god else i + 1)
                        self.add(sid, it, dx * along, dy * along, TIER_COST[tier],
                                 frame="challenge" if is_god else "task", size=1.35 if is_god else 1.0)
                        if isinstance(prev, tuple):
                            for s in prev: self.uni.append([s, sid])
                        elif prev:
                            self.uni.append([prev, sid])
                        prev = sid
                        first = first or sid
                    along += STEP
                ends[(b, tier)], starts[(b, tier)] = prev, first
                reach[(b, tier)] = along - STEP
                along += GAP - STEP
            self.uni.append(["root", starts[(b, 1)]])
            cap = self.add("%s_cap" % br["name"], br["cap"], dx * (along + 10), dy * (along + 10), CAP_COST,
                           frame="challenge", size=1.8)
            self.uni.append([ends[(b, 3)], cap])
        for tier in (2, 3):
            for b in range(4):
                c = (b + 1) % 4
                r = (reach[(b, tier - 1)] + reach[(c, tier - 1)]) / 2 * 0.72
                (bx, by), (cx, cy) = dirs[b], dirs[c]
                sk = dict(links[tier][b])
                sk["desc"] += ". Opens tier %d of %s and %s; needs tier %d of both." % (
                    tier, branches[b]["title"], branches[c]["title"], tier - 1)
                sid = self.add("link_t%d_%s_%s" % (tier, branches[b]["name"], branches[c]["name"]), sk,
                               (bx + cx) * r, (by + cy) * r, LINK_COST[tier], frame="goal", size=1.4,
                               required_skills=2)
                self.uni += [[ends[(b, tier - 1)], sid], [ends[(c, tier - 1)], sid],
                             [sid, starts[(b, tier)]], [sid, starts[(c, tier)]]]
        self.total = sum(d["cost"] for d in self.defs.values())
        need = int(self.total * CAP_SHARE)
        for br in branches:
            d = self.defs["%s_cap" % br["name"]]
            d["required_spent_points"] = need
            d["description"] += ". Needs %d points spent in this tree." % need
        self.branches = branches

    def write(self, sources):
        base = "data/%s/puffish_skills/categories/%s/" % (NS, self.cid)
        put(base + "category.json", {"title": self.title, "description": self.desc,
            "icon": {"type": "item", "data": {"item": self.icon}}, "background": BG % self.bg,
            "unlocked_by_default": True, "starting_points": 1})
        put(base + "definitions.json", self.defs)
        put(base + "skills.json", self.skills)
        put(base + "connections.json", {"normal": {"unidirectional": self.uni},
                                        "exclusive": {"bidirectional": self.excl}})
        put(base + "experience.json", {"experience_per_level": {"type": "expression", "data": {"expression": XP_CURVE}},
                                       "level_limit": self.total - 1, "sources": sources})

# ---------------- experience helpers ----------------
def var(*ops): return {"operations": list(ops)}
def op(t): return {"type": t}
def test(**d): return {"type": "puffish_skills:test", "data": d}
def stat_src(pairs):
    v, e = {}, []
    for i, (s, x) in enumerate(pairs):
        v["s%d" % i] = var(op("get_stat"), test(stat="minecraft.custom:minecraft." + s))
        e.append({"condition": "s%d" % i, "expression": str(x)})
    return {"type": "puffish_skills:increase_stat", "data": {"variables": v, "experience": e}}
def item_src(kind, getter, pairs):
    v, e = {}, []
    for i, (it, x) in enumerate(pairs):
        v["i%d" % i] = var(op(getter), test(item=it))
        e.append({"condition": "i%d" % i, "expression": str(x)})
    return {"type": "puffish_skills:" + kind, "data": {"variables": v, "experience": e}}

TREES = []
P = "minecraft:"

# =========================== COMBAT ===========================
combat = Tree("combat", "Combat", "Fight to earn Combat points. Tiers 2 and 3 open through Links between neighbouring branches.",
              P + "iron_sword", "nether")
combat.build([
 dict(name="blade", title="Blade",
  t1=[S("Brute Force", "+4% melee damage", P + "iron_sword", A("melee", 0.04)),
      S("Swordsman", "+4% sword damage", P + "diamond_sword", A("sword", 0.04)),
      S("Shield Bash", "Blocking a melee hit knocks the attacker back", P + "shield", T("shieldbash")),
      S("Crushing Blow I", "5% chance a hit deals bonus damage equal to 10% of the target's max health", P + "mace", T("crush", 5))],
  t2=[S("Axeman", "+6% axe damage", P + "iron_axe", A("axe_dmg", 0.06)),
      S("Quick Hands", "+5% attack speed", P + "feather", A("attack_speed", 0.05)),
      S("Riposte", "Your next hit after blocking deals +25% damage", P + "golden_sword", T("riposte", 25)),
      S("Crushing Blow II", "10% chance for bonus damage equal to 10% of the target's max health", P + "mace", T("crush", 10))],
  t3=[S("Sweeping Edge", "+20% sweep damage", P + "netherite_sword", A("sweep", 0.2)),
      (S("Duelist", "+0.5 attack reach and +5% attack speed", P + "trident", A("attack_reach", 0.5), A("attack_speed", 0.05)),
       S("Berserker", "+6% melee damage, -1 armor", P + "redstone", A("melee", 0.06), A("armor", -1))),
      S("Crushing Blow III", "20% chance for bonus damage equal to 10% of the target's max health (5s cooldown per boss)", P + "mace", T("crush", 20))],
  cap=S("Warlord", "+6% melee damage and +5% attack speed", P + "netherite_sword", A("melee", 0.06), A("attack_speed", 0.05))),
 dict(name="precision", title="Precision",
  t1=[S("Keen Eye", "+4% crit chance", P + "spyglass", A("crit_chance", 0.04)),
      S("Steady Draw", "+10% bow draw speed", P + "bow", A("draw", 0.10)),
      S("Arrow Ward", "-8% projectile damage taken", P + "arrow", T("projred", 8)),
      S("Ember Ward", "-10% fire and lava damage taken", P + "magma_cream", T("firered", 10)),
      S("Execute I", "5% chance to instantly kill a non-boss below 20% health", P + "wither_skeleton_skull", T("execute", 5))],
  t2=[S("Brutal Crits", "+20% crit damage", P + "netherite_axe", A("crit_dmg", 0.20)),
      S("Marksman", "+8% ranged damage", P + "crossbow", A("ranged", 0.08)),
      S("Armor Piercer", "Ignore 2 points of armor", P + "spectral_arrow", A("pierce", 2)),
      S("Execute II", "10% chance to instantly kill a non-boss below 20% health", P + "wither_skeleton_skull", T("execute", 10))],
  t3=[S("Long Arm", "+0.5 attack reach", P + "end_rod", A("attack_reach", 0.5)),
      (S("Sniper", "+15% arrow damage", P + "target", A("arrow", 0.15)),
       S("Deflection", "10% chance to completely deflect a projectile", P + "shield", T("deflect", 10))),
      S("Execute III", "20% chance to instantly kill a non-boss below 20% health", P + "wither_skeleton_skull", T("execute", 20))],
  cap=S("Executioner", "+5% crit chance and +20% crit damage", P + "wither_skeleton_skull", A("crit_chance", 0.05), A("crit_dmg", 0.20))),
 dict(name="bulwark", title="Bulwark",
  t1=[S("Toughened", "+1 heart", P + "apple", A("max_health", 2)),
      S("Iron Skin", "+1 armor", P + "iron_chestplate", A("armor", 1)),
      S("Shield Bearer", "-20% knockback while blocking", P + "shield", T("shieldbearer", 20)),
      S("Quench", "-25% burn time", P + "water_bucket", A("burn_time", -0.25)),
      S("Last Stand I", "5% chance to survive a killing blow on 1 heart (60s cooldown)", P + "totem_of_undying", T("laststand", 5))],
  t2=[S("Hardened", "+2 armor toughness", P + "diamond_chestplate", A("toughness", 2)),
      S("Quick Guard", "A shield disabled by an axe recovers 50% faster", P + "shield", T("quickguard")),
      S("Hardened Hide", "-10% projectile damage taken", P + "leather_chestplate", T("projred", 10)),
      S("Steadfast", "+20% knockback resistance", P + "anvil", A("kb_resist", 0.20)),
      S("Last Stand II", "10% chance to survive a killing blow on 1 heart (60s cooldown)", P + "totem_of_undying", T("laststand", 10))],
  t3=[S("Spiked Shield", "Blocking a melee hit reflects 30% of it back at the attacker", P + "cactus", T("spiked", 30)),
      S("Spell Guard", "-10% magic damage taken", P + "enchanted_book", T("magicred", 10)),
      (S("Fortress", "+2 armor and +2 armor toughness", P + "netherite_chestplate", A("armor", 2), A("toughness", 2)),
       S("Salamander", "-25% fire and lava damage, immune to magma blocks", P + "magma_cream", T("firered", 25), T("magma"))),
      S("Last Stand III", "20% chance to survive a killing blow on 1 heart (60s cooldown)", P + "totem_of_undying", T("laststand", 20))],
  cap=S("Juggernaut", "+2 hearts, +2 armor, -15% fire and -10% projectile damage", P + "netherite_chestplate",
        A("max_health", 4), A("armor", 2), T("firered", 15), T("projred", 10))),
 dict(name="survival", title="Survival",
  t1=[S("Bloodthirst", "+2% life steal", P + "redstone", A("life_steal", 0.02)),
      S("Recovery", "+15% natural regeneration", P + "glistering_melon_slice", A("regen", 0.15)),
      S("Warded Blood", "-8% magic damage taken", P + "potion", T("magicred", 8)),
      S("Fire Walker", "-10% fire and lava damage taken", P + "blaze_powder", T("firered", 10)),
      S("Second Wind I", "5% chance to heal 2 hearts on a kill", P + "golden_apple", T("secondwind", 5))],
  t2=[S("Vitality", "+10% healing received", P + "glistering_melon_slice", A("healing", 0.10)),
      S("Evasion", "+3% dodge chance", P + "phantom_membrane", A("dodge", 0.03)),
      S("Shield Regen", "Blocking a hit heals half a heart (5s cooldown)", P + "shield", T("shieldregen")),
      S("Second Wind II", "10% chance to heal 2 hearts on a kill", P + "golden_apple", T("secondwind", 10))],
  t3=[S("Hex Breaker", "25% chance to shrug off a harmful effect", P + "milk_bucket", T("cleanse", 25)),
      (S("Vampire", "+3% life steal", P + "fermented_spider_eye", A("life_steal", 0.03)),
       S("Phoenix", "Survive a fire or lava death on 1 heart with Fire Resistance (5 min cooldown)", P + "blaze_powder", T("phoenix"))),
      S("Second Wind III", "20% chance to heal 2 hearts on a kill", P + "enchanted_golden_apple", T("secondwind", 20))],
  cap=S("Undying", "+25% overheal, +3% dodge, -10% magic damage", P + "totem_of_undying",
        A("overheal", 0.25), A("dodge", 0.03), T("magicred", 10))),
], {2: [S("Blade & Precision Link", "+3% crit chance", P + "spyglass", A("crit_chance", 0.03)),
        S("Precision & Bulwark Link", "Heat Shield: -10% fire and -10% projectile damage", P + "blaze_powder", T("firered", 10), T("projred", 10)),
        S("Bulwark & Survival Link", "+1 heart", P + "golden_apple", A("max_health", 2)),
        S("Survival & Blade Link", "+2% life steal", P + "redstone", A("life_steal", 0.02))],
    3: [S("Blade & Precision Link", "+15% crit damage", P + "netherite_sword", A("crit_dmg", 0.15)),
        S("Precision & Bulwark Link", "+1 armor and -10% fire damage", P + "iron_chestplate", A("armor", 1), T("firered", 10)),
        S("Bulwark & Survival Link", "Shield Mastery: +1 heart and +10% knockback resistance", P + "shield", A("max_health", 2), A("kb_resist", 0.10)),
        S("Survival & Blade Link", "+4% melee damage", P + "iron_sword", A("melee", 0.04))]})
combat.write([{"type": "puffish_skills:kill_entity", "data": {
    "variables": {"dropped_xp": var(op("get_dropped_experience")),
                  "max_health": var(op("get_killed_living_entity"), op("get_max_health"))},
    "experience": "min(dropped_xp, 10) + min(max_health / 4, 50)",
    "anti_farming": {"limit_per_chunk": 15, "reset_after_seconds": 300}}}])
TREES.append(combat)

# =========================== MINING ===========================
mining = Tree("mining", "Mining", "Mine ores to earn Mining points. Tiers 2 and 3 open through Links between neighbouring branches.",
              P + "iron_pickaxe", "stone")
mining.build([
 dict(name="excavation", title="Excavation",
  t1=[S("Swift Pick", "+10% pickaxe speed", P + "iron_pickaxe", A("pickaxe", 0.10)),
      S("Digger", "+15% shovel speed", P + "iron_shovel", A("shovel", 0.15)),
      S("Honed Edge", "+5% mining speed with the right tool", P + "grindstone", A("mining", 0.05)),
      S("Instabreak I", "5% chance to break a block instantly", P + "tnt", T("instabreak", 5))],
  t2=[S("Demolisher", "+10% breaking speed with any tool", P + "piston", A("breaking", 0.10)),
      S("Lumberjack", "+15% axe speed", P + "iron_axe", A("axe_speed", 0.15)),
      S("Aquatic Miner", "+50% mining speed underwater", P + "prismarine_shard", A("underwater_mine", 0.5)),
      S("Instabreak II", "10% chance to break a block instantly", P + "tnt", T("instabreak", 10))],
  t3=[S("Swift Pick II", "+15% pickaxe speed", P + "diamond_pickaxe", A("pickaxe", 0.15)),
      (S("Precision", "+1 block reach", P + "end_rod", A("block_reach", 1)),
       S("Brute Force", "+15% breaking speed with any tool", P + "anvil", A("breaking", 0.15))),
      S("Instabreak III", "20% chance to break a block instantly", P + "tnt", T("instabreak", 20))],
  cap=S("Excavator", "+15% pickaxe speed and Haste I while holding a pickaxe", P + "netherite_pickaxe",
        A("pickaxe", 0.15), T("pickhaste"))),
 dict(name="ultimine", title="Ultimine",
  t1=[S("Vein Mastery", "+8 Ultimine blocks", P + "raw_iron", A("ult_blocks", 8)),
      S("Efficient Veins", "-10% Ultimine hunger", P + "bread", A("ult_hunger", -2)),
      S("Long Arm", "+0.5 block reach", P + "stick", A("block_reach", 0.5)),
      S("Smelting Touch I", "5% chance mined ores drop smelted", P + "furnace", T("smelt", 5))],
  t2=[S("Vein Mastery II", "+16 Ultimine blocks", P + "raw_gold", A("ult_blocks", 16)),
      S("Tunnel Rat", "+8 Ultimine blocks and +10% pickaxe speed", P + "rail", A("ult_blocks", 8), A("pickaxe", 0.10)),
      S("Efficient Veins II", "-20% Ultimine hunger", P + "cooked_beef", A("ult_hunger", -4)),
      S("Smelting Touch II", "10% chance mined ores drop smelted", P + "blast_furnace", T("smelt", 10))],
  t3=[S("Vein Mastery III", "+24 Ultimine blocks", P + "raw_copper_block", A("ult_blocks", 24)),
      (S("Strip Miner", "+16 Ultimine blocks", P + "tnt_minecart", A("ult_blocks", 16)),
       S("Frugal", "-15% Ultimine hunger", P + "golden_carrot", A("ult_hunger", -3))),
      S("Smelting Touch III", "20% chance mined ores drop smelted", P + "blast_furnace", T("smelt", 20))],
  cap=S("Mountain Mover", "+32 Ultimine blocks and -15% Ultimine hunger", P + "tnt", A("ult_blocks", 32), A("ult_hunger", -3))),
 dict(name="prospector", title="Prospector",
  t1=[S("Fortune I", "+1 Fortune", P + "emerald", A("fortune", 1)),
      S("Ore Wisdom", "+15% XP from orbs", P + "experience_bottle", A("orb_xp", 0.15)),
      S("Lucky Strike", "+1 luck", P + "rabbit_foot", A("luck", 1)),
      S("Gem Hunter I", "2% chance an ore also drops a gem", P + "diamond", T("gem", 2))],
  t2=[S("Fortune II", "+1.5 Fortune", P + "emerald", A("fortune", 1.5)),
      S("Scholar", "+10% experience gained", P + "book", A("xp", 0.10)),
      S("Keen Eye", "+0.5 Fortune and +10% XP from orbs", P + "spyglass", A("fortune", 0.5), A("orb_xp", 0.10)),
      S("Gem Hunter II", "4% chance an ore also drops a gem", P + "diamond", T("gem", 4))],
  t3=[S("Fortune III", "+1.5 Fortune", P + "emerald_block", A("fortune", 1.5)),
      (S("Geologist", "+0.5 Fortune", P + "amethyst_shard", A("fortune", 0.5)),
       S("Sage", "+20% experience gained", P + "enchanted_book", A("xp", 0.20))),
      S("Gem Hunter III", "7% chance an ore also drops a gem", P + "diamond_block", T("gem", 7))],
  cap=S("Motherlode", "+1 Fortune and +10% XP from orbs", P + "emerald_block", A("fortune", 1), A("orb_xp", 0.10))),
 dict(name="delver", title="Deep Delver",
  t1=[S("Reinforced Tools", "10% chance a mined block costs no durability", P + "iron_ingot", T("reinforced", 10)),
      S("Dark Sight", "Night vision below Y=40", P + "spider_eye", T("darksight")),
      S("Deep Breath", "Hold your breath longer", P + "pufferfish", A("oxygen", 1)),
      S("Alloy Find I", "2% chance iron, copper or gold ore also drops steel, bronze or electrum", P + "iron_block", T("alloy", 2))],
  t2=[S("Reinforced Tools II", "+10% chance (20% total) a block costs no durability", P + "iron_block", T("reinforced", 10)),
      S("Endurance", "-15% hunger", P + "cooked_porkchop", HUNGER(0.15)),
      S("Cave Diver", "Ignore 3 blocks of fall damage", P + "hay_block", A("safe_fall", 3)),
      S("Alloy Find II", "5% chance to find an alloy ingot", P + "iron_block", T("alloy", 5))],
  t3=[S("Reinforced Tools III", "+10% chance (30% total)", P + "anvil", T("reinforced", 10)),
      (S("Bedrock Born", "Resistance I below Y=0", P + "deepslate", T("bedrockborn")),
       S("Lantern Eyes", "+1 block reach", P + "lantern", A("block_reach", 1))),
      S("Alloy Find III", "10% chance to find an alloy ingot", P + "netherite_ingot", T("alloy", 10))],
  cap=S("Lord of the Deep", "+10% durability saving (40% total) and longer breath", P + "deepslate_diamond_ore",
        T("reinforced", 10), A("oxygen", 1))),
], {2: [S("Excavation & Ultimine Link", "+8 Ultimine blocks", P + "raw_iron", A("ult_blocks", 8)),
        S("Ultimine & Prospector Link", "+0.5 Fortune", P + "emerald", A("fortune", 0.5)),
        S("Prospector & Delver Link", "+10% experience gained", P + "experience_bottle", A("xp", 0.10)),
        S("Delver & Excavation Link", "+5% pickaxe speed", P + "iron_pickaxe", A("pickaxe", 0.05))],
    3: [S("Excavation & Ultimine Link", "+0.5 block reach", P + "end_rod", A("block_reach", 0.5)),
        S("Ultimine & Prospector Link", "+10% experience gained", P + "book", A("xp", 0.10)),
        S("Prospector & Delver Link", "+0.5 Fortune", P + "emerald", A("fortune", 0.5)),
        S("Delver & Excavation Link", "Haste I below Y=0", P + "golden_pickaxe", T("spelunker"))]})
ores = [("ore", "#c:ores"), ("deep", "#c:ores_in_ground/deepslate"), ("nether", "#c:ores_in_ground/netherrack"),
        ("end", "#c:ores_in_ground/end_stone"), ("debris", P + "ancient_debris"),
        ("atm", "#c:ores/allthemodium"), ("vib", "#c:ores/vibranium"), ("unob", "#c:ores/unobtainium")]
mining.write([{"type": "puffish_skills:mine_block", "data": {
    "variables": {k: var(op("get_mined_block_state"), test(block=b)) for k, b in ores}, "experience": [
    {"condition": "ore & !deep & !nether & !end & !debris & !atm & !vib & !unob", "expression": "4"},
    {"condition": "deep & !atm & !vib & !unob", "expression": "6"},
    {"condition": "nether & !atm & !vib & !unob", "expression": "6"},
    {"condition": "end & !atm & !vib & !unob", "expression": "10"},
    {"condition": "debris", "expression": "25"}, {"condition": "atm", "expression": "20"},
    {"condition": "vib", "expression": "30"}, {"condition": "unob", "expression": "40"}]}}])
TREES.append(mining)

# =========================== MOVEMENT ===========================
move = Tree("movement", "Movement", "Sprint, swim, climb, jump, ride and fly to earn Movement points.",
            P + "leather_boots", "adventure")
move.build([
 dict(name="sprinter", title="Sprinter",
  t1=[S("Fleet Foot", "+5% sprint speed", P + "sugar", A("sprint", 0.05)),
      S("Brisk Pace", "+3% walk speed", P + "leather_boots", A("walk", 0.03)),
      S("Light Step", "-10% hunger", P + "bread", HUNGER(0.10)),
      S("Adrenaline I", "5% chance when hit to gain Speed II for 5s", P + "sugar", T("adrenaline", 5))],
  t2=[S("Fleet Foot II", "+8% sprint speed", P + "sugar", A("sprint", 0.08)),
      S("Sure Footed", "Less slowdown on soul sand, honey and cobwebs", P + "soul_sand", A("slow_blocks", 0.33)),
      S("Runner's High", "Regeneration I for 3s every 30s while sprinting", P + "glistering_melon_slice", T("runnershigh")),
      S("Adrenaline II", "10% chance when hit to gain Speed II for 5s", P + "sugar", T("adrenaline", 10))],
  t3=[S("Fleet Foot III", "+10% sprint speed", P + "golden_boots", A("sprint", 0.10)),
      (S("Marathoner", "-20% hunger", P + "cooked_beef", HUNGER(0.20)),
       S("Blur", "+5% sprint speed", P + "phantom_membrane", A("sprint", 0.05))),
      S("Adrenaline III", "20% chance when hit to gain Speed II for 5s", P + "potion", T("adrenaline", 20))],
  cap=S("Wind Runner", "+8% sprint and +3% walk speed", P + "feather", A("sprint", 0.08), A("walk", 0.03))),
 dict(name="acrobat", title="Acrobat",
  t1=[S("Spring Step", "Jump higher", P + "rabbit_foot", A("jump", 0.04)),
      S("Soft Landing", "+3 blocks safe fall distance", P + "white_wool", A("safe_fall", 3)),
      S("Cushioned", "-15% fall damage", P + "slime_ball", A("fall_dmg", -0.15)),
      S("Featherfall I", "10% chance to take no fall damage", P + "feather", T("featherfall", 10))],
  t2=[S("Spring Step II", "Jump higher", P + "rabbit_foot", A("jump", 0.04)),
      S("Step Up", "Walk up full blocks without jumping", P + "oak_stairs", A("step", 0.5)),
      S("Feather Fall", "+2 blocks safe fall distance", P + "hay_block", A("safe_fall", 2)),
      S("Featherfall II", "25% chance to take no fall damage", P + "feather", T("featherfall", 25))],
  t3=[S("Cushioned II", "-20% fall damage", P + "slime_block", A("fall_dmg", -0.20)),
      (S("Leaper", "Jump higher", P + "rabbit_hide", A("jump", 0.05)),
       S("Stuntman", "+4 blocks safe fall distance", P + "hay_block", A("safe_fall", 4))),
      S("Featherfall III", "50% chance to take no fall damage", P + "phantom_membrane", T("featherfall", 50))],
  cap=S("Sky Dancer", "Elytra flight without wearing an elytra", P + "elytra", A("elytra", 1))),
 dict(name="swimmer", title="Swimmer",
  t1=[S("Strong Strokes", "+10% swim speed", P + "cod", A("swim", 0.10)),
      S("Lungs of Steel", "Hold your breath longer", P + "pufferfish", A("oxygen", 1)),
      S("Current Rider", "Move faster through water", P + "prismarine_shard", A("water_move", 0.33)),
      S("Gills I", "5% chance each second underwater to regain a bubble of air", P + "kelp", T("gills", 5))],
  t2=[S("Strong Strokes II", "+15% swim speed", P + "salmon", A("swim", 0.15)),
      S("Aquatic Eyes", "Night vision while underwater", P + "sea_lantern", T("aquaeyes")),
      S("Deep Diver", "Hold your breath longer", P + "nautilus_shell", A("oxygen", 1)),
      S("Gills II", "10% chance each second to regain a bubble of air", P + "kelp", T("gills", 10))],
  t3=[S("Dolphin Kick", "Dolphin's Grace while in water", P + "heart_of_the_sea", T("dolphin")),
      (S("Tide Rider", "+15% swim speed", P + "tropical_fish", A("swim", 0.15)),
       S("Pearl Diver", "Hold your breath much longer", P + "nautilus_shell", A("oxygen", 2))),
      S("Gills III", "20% chance each second to regain a bubble of air", P + "conduit", T("gills", 20))],
  cap=S("Tidecaller", "+15% swim speed and water breathing", P + "trident", A("swim", 0.15), T("waterbreathing"))),
 dict(name="traveler", title="Traveler",
  t1=[S("Horsemanship", "+10% mount speed", P + "saddle", A("mount", 0.10)),
      S("Sneaky", "+15% sneak speed", P + "black_wool", A("sneak", 0.15)),
      S("Wanderer's Luck", "+0.5 luck", P + "map", A("luck", 0.5)),
      S("Loyal Steed I", "5% chance your mount ignores a hit", P + "lead", T("steed", 5))],
  t2=[S("Shadow Step", "Mobs notice you 2 blocks later", P + "ender_eye", A("stealth", 2)),
      S("Horsemanship II", "+10% mount speed", P + "saddle", A("mount", 0.10)),
      S("Saddle Bond", "Your mount regenerates while you ride it", P + "golden_carrot", T("saddlebond")),
      S("Loyal Steed II", "10% chance your mount ignores a hit", P + "lead", T("steed", 10))],
  t3=[S("Ghost Walk", "Mobs notice you 2 more blocks later", P + "phantom_membrane", A("stealth", 2)),
      (S("Cavalier", "+15% mount speed", P + "diamond_horse_armor", A("mount", 0.15)),
       S("Rogue", "+20% sneak speed", P + "black_dye", A("sneak", 0.20))),
      S("Loyal Steed III", "20% chance your mount ignores a hit", P + "golden_horse_armor", T("steed", 20))],
  cap=S("Pathfinder", "+10% mount speed and +0.5 luck", P + "compass", A("mount", 0.10), A("luck", 0.5))),
], {2: [S("Sprinter & Acrobat Link", "+3% sprint speed", P + "sugar", A("sprint", 0.03)),
        S("Acrobat & Swimmer Link", "-10% fall damage", P + "slime_ball", A("fall_dmg", -0.10)),
        S("Swimmer & Traveler Link", "+10% mount speed", P + "saddle", A("mount", 0.10)),
        S("Traveler & Sprinter Link", "+2% walk speed", P + "leather_boots", A("walk", 0.02))],
    3: [S("Sprinter & Acrobat Link", "+2 blocks safe fall distance", P + "hay_block", A("safe_fall", 2)),
        S("Acrobat & Swimmer Link", "+10% swim speed", P + "cod", A("swim", 0.10)),
        S("Swimmer & Traveler Link", "Hold your breath longer and +5% swim speed", P + "nautilus_shell", A("oxygen", 1), A("swim", 0.05)),
        S("Traveler & Sprinter Link", "-10% hunger", P + "bread", HUNGER(0.10))]})
move.write([stat_src([("sprint_one_cm", 0.1), ("swim_one_cm", 0.1), ("climb_one_cm", 0.3), ("jump", 0.3),
                      ("aviate_one_cm", 0.05), ("horse_one_cm", 0.05), ("boat_one_cm", 0.03)])])
TREES.append(move)

# =========================== ENERGY ===========================
ITEM_TAGS = {
 "energy_t1": ["mekanism:basic_energy_cube", "mekanismgenerators:heat_generator", "mekanismgenerators:solar_generator",
               "mekanism:energy_tablet", "powah:energy_cell_starter", "powah:solar_panel_starter",
               "powah:thermo_generator_starter", "powah:battery_starter", "powah:energy_cell_basic",
               "powah:solar_panel_basic", "powah:thermo_generator_basic", "immersiveengineering:capacitor_lv",
               "immersiveengineering:thermoelectric_generator", "fluxnetworks:flux_point", "fluxnetworks:flux_plug"],
 "energy_t2": ["mekanism:advanced_energy_cube", "mekanism:basic_induction_cell", "mekanismgenerators:wind_generator",
               "mekanismgenerators:gas_burning_generator", "mekanismgenerators:bio_generator",
               "mekanismgenerators:advanced_solar_generator", "powah:energy_cell_hardened", "powah:solar_panel_hardened",
               "powah:thermo_generator_hardened", "powah:battery_hardened", "powah:reactor_hardened",
               "immersiveengineering:capacitor_mv", "immersiveengineering:diesel_generator",
               "fluxnetworks:basic_flux_storage", "fluxnetworks:flux_controller"],
 "energy_t3": ["mekanism:elite_energy_cube", "mekanism:ultimate_energy_cube", "mekanism:advanced_induction_cell",
               "mekanism:elite_induction_cell", "mekanism:ultimate_induction_cell",
               "mekanismgenerators:turbine_rotor", "mekanismgenerators:fission_reactor_casing",
               "mekanismgenerators:fusion_reactor_controller",
               "powah:energy_cell_blazing", "powah:energy_cell_niotic", "powah:energy_cell_spirited", "powah:energy_cell_nitro",
               "powah:solar_panel_blazing", "powah:solar_panel_niotic", "powah:solar_panel_spirited", "powah:solar_panel_nitro",
               "powah:reactor_blazing", "powah:reactor_niotic", "powah:reactor_spirited", "powah:reactor_nitro",
               "immersiveengineering:capacitor_hv", "fluxnetworks:herculean_flux_storage", "fluxnetworks:gargantuan_flux_storage"],
 "double_craft": ["mekanism:basic_control_circuit", "mekanism:advanced_control_circuit", "mekanism:elite_control_circuit",
                  "mekanism:ultimate_control_circuit", "mekanism:basic_universal_cable", "mekanism:advanced_universal_cable",
                  "powah:capacitor_basic", "powah:capacitor_hardened", "powah:capacitor_blazing",
                  "immersiveengineering:wirecoil_copper", "immersiveengineering:wirecoil_electrum",
                  "fluxnetworks:flux_core"],
}
for t, items in ITEM_TAGS.items():
    put("data/%s/tags/item/%s.json" % (NS, t), {"replace": False, "values": [{"id": i, "required": False} for i in items]})
put("data/%s/tags/item/salvage.json" % NS, {"replace": False, "values": ["#%s:energy_t1" % NS, "#%s:energy_t2" % NS, "#%s:energy_t3" % NS]})

energy = Tree("energy", "Energy", "Craft generators, batteries and energy storage to earn Energy points.",
              "powah:battery_starter", "end")
energy.build([
 dict(name="conservation", title="Conservation",
  t1=[S("Power Saver", "+2% energy refunded on powered gear you carry", P + "redstone", T("refundx", 2)),
      S("Insulated", "-10% lightning damage", P + "lightning_rod", T("lightred", 10)),
      S("Quick Hands", "+10% breaking speed", P + "iron_pickaxe", A("breaking", 0.10)),
      S("Energy Refund I", "5% of the energy your carried gear uses is refunded", "mekanism:basic_energy_cube", T("refund", 5))],
  t2=[S("Power Saver II", "+3% energy refunded", P + "redstone_block", T("refundx", 3)),
      S("Efficient Motors", "+4% walk speed", P + "piston", A("walk", 0.04)),
      S("Low Drain", "+2% energy refunded", P + "comparator", T("refundx", 2)),
      S("Energy Refund II", "10% of the energy your carried gear uses is refunded", "mekanism:advanced_energy_cube", T("refund", 10))],
  t3=[S("Power Saver III", "+3% energy refunded", "mekanism:basic_control_circuit", T("refundx", 3)),
      (S("Miser", "+3% energy refunded", P + "gold_ingot", T("refundx", 3)),
       S("Overdrive", "+10% breaking speed", P + "redstone_torch", A("breaking", 0.10))),
      S("Energy Refund III", "20% of the energy your carried gear uses is refunded", "mekanism:elite_energy_cube", T("refund", 20))],
  cap=S("Zero Waste", "Energy refund can reach 40% (normally capped at 30%)", "mekanism:ultimate_energy_cube", T("refundcap", 40))),
 dict(name="capacitance", title="Capacitance",
  t1=[S("Static Charge", "Your held powered item charges slowly in rain", P + "lightning_rod", T("staticcharge")),
      S("Shock Plating", "+1 armor", P + "copper_ingot", A("armor", 1)),
      S("Grounded", "-15% fire damage", P + "copper_block", T("firered", 15)),
      S("Trickle Charge I", "Your held powered item recharges 1% every minute", "powah:battery_starter", T("trickle", 1))],
  t2=[S("Conductive", "+1 armor toughness", P + "copper_block", A("toughness", 1)),
      S("Surge Guard", "-20% lightning damage", P + "lightning_rod", T("lightred", 20)),
      S("Capacitor Bank", "+1% Trickle Charge", "powah:capacitor_basic", T("tricklex", 1)),
      S("Trickle Charge II", "Your held powered item recharges 2% every minute", "powah:battery_basic", T("trickle", 2))],
  t3=[S("Capacitor Core", "+1 armor toughness", "powah:capacitor_hardened", A("toughness", 1)),
      (S("Dynamo", "Trickle Charge also charges your armor", "powah:energy_cell_hardened", T("dynamo")),
       S("Battery Pack", "+50% Trickle Charge on your held item", "powah:battery_hardened", T("tricklemult", 50))),
      S("Trickle Charge III", "Your held powered item recharges 5% every minute", "powah:battery_blazing", T("trickle", 5))],
  cap=S("Perpetual Charge", "Trickle Charge works every 20 seconds instead of every minute", "powah:battery_nitro", T("perpetual"))),
 dict(name="engineer", title="Engineer",
  t1=[S("Long Wrench", "+0.5 block reach", "mekanism:configurator", A("block_reach", 0.5)),
      S("Dismantler", "+15% axe speed", P + "iron_axe", A("axe_speed", 0.15)),
      S("Catwalk", "Less slowdown on slow blocks", P + "scaffolding", A("slow_blocks", 0.33)),
      S("Salvage I", "5% chance crafting a generator or energy storage gives one ingredient back", P + "hopper", T("salvage", 5))],
  t2=[S("Long Wrench II", "+0.5 block reach", "mekanism:configurator", A("block_reach", 0.5)),
      S("Step Up", "Walk up full blocks without jumping", P + "oak_stairs", A("step", 0.5)),
      S("Sure Grip", "-20% fall damage", P + "ladder", A("fall_dmg", -0.20)),
      S("Salvage II", "10% chance to get an ingredient back", P + "hopper", T("salvage", 10))],
  t3=[S("Master Builder", "+0.5 block reach", P + "end_rod", A("block_reach", 0.5)),
      (S("Demolitions", "+20% breaking speed", P + "tnt", A("breaking", 0.20)),
       S("Architect", "+0.5 block reach and +10% breaking speed", P + "scaffolding", A("block_reach", 0.5), A("breaking", 0.10))),
      S("Salvage III", "20% chance to get an ingredient back", P + "hopper", T("salvage", 20))],
  cap=S("Master Engineer", "+1 block reach and +15% breaking speed", "mekanism:configurator", A("block_reach", 1), A("breaking", 0.15))),
 dict(name="industrialist", title="Industrialist",
  t1=[S("Know-How", "+10% experience gained", P + "book", A("xp", 0.10)),
      S("Maintenance", "-10% anvil repair cost", P + "anvil", A("anvil", -0.10)),
      S("Lucky Batch", "+0.5 luck", P + "rabbit_foot", A("luck", 0.5)),
      S("Double Craft I", "5% chance crafted circuits, cables and capacitors give +1", "mekanism:basic_control_circuit", T("doublecraft", 5))],
  t2=[S("Know-How II", "+15% experience gained", P + "enchanted_book", A("xp", 0.15)),
      S("Maintenance II", "-15% anvil repair cost", P + "anvil", A("anvil", -0.15)),
      S("Bulk Order", "+3% Double Craft chance", P + "chest", T("doublecraftx", 3)),
      S("Double Craft II", "10% chance crafted components give +1", "mekanism:advanced_control_circuit", T("doublecraft", 10))],
  t3=[S("Assembly Line", "+10% experience gained", P + "crafter", A("xp", 0.10)),
      (S("Efficient Lines", "-20% anvil repair cost", P + "anvil", A("anvil", -0.20)),
       S("Yield", "+3% Double Craft chance", P + "barrel", T("doublecraftx", 3))),
      S("Double Craft III", "20% chance crafted components give +1", "mekanism:elite_control_circuit", T("doublecraft", 20))],
  cap=S("Tycoon", "+20% experience gained and -20% anvil repair cost", P + "emerald_block", A("xp", 0.20), A("anvil", -0.20))),
], {2: [S("Conservation & Capacitance Link", "+2% energy refunded", P + "redstone", T("refundx", 2)),
        S("Capacitance & Engineer Link", "+0.5 block reach", P + "stick", A("block_reach", 0.5)),
        S("Engineer & Industrialist Link", "+10% breaking speed", P + "iron_pickaxe", A("breaking", 0.10)),
        S("Industrialist & Conservation Link", "+10% experience gained", P + "experience_bottle", A("xp", 0.10))],
    3: [S("Conservation & Capacitance Link", "Immune to lightning", P + "lightning_rod", T("lightimmune")),
        S("Capacitance & Engineer Link", "+1 armor", P + "iron_chestplate", A("armor", 1)),
        S("Engineer & Industrialist Link", "+5% Salvage chance", P + "hopper", T("salvagex", 5)),
        S("Industrialist & Conservation Link", "+3% energy refunded", P + "redstone_block", T("refundx", 3))]})
energy.write([item_src("craft_item", "get_crafted_item_stack",
                       [("#%s:energy_t1" % NS, 8), ("#%s:energy_t2" % NS, 25), ("#%s:energy_t3" % NS, 60)])])
TREES.append(energy)

# =========================== FARMING & FOOD ===========================
farm = Tree("farming", "Farming & Food", "Harvest crops, breed animals, fish and cook to earn Farming points.",
            "farmersdelight:cooking_pot", "husbandry")
farm.build([
 dict(name="gourmet", title="Gourmet",
  t1=[S("Quick Bites", "+15% eating speed", P + "bread", A("eat", 0.15)),
      S("Iron Stomach", "-10% hunger", P + "cooked_beef", HUNGER(0.10)),
      S("Hearty Meals", "+1 heart", P + "baked_potato", A("max_health", 2)),
      S("Second Helping I", "5% chance food isn't used up when eaten", P + "golden_carrot", T("secondhelping", 5))],
  t2=[S("Nourished", "Restore a little hunger every 45 seconds", P + "golden_carrot", T("nourished")),
      S("Wholesome Diet", "+20% natural regeneration", P + "glistering_melon_slice", A("regen", 0.20)),
      S("Quick Bites II", "+20% eating speed", P + "cookie", A("eat", 0.20)),
      S("Second Helping II", "10% chance food isn't used up", P + "golden_carrot", T("secondhelping", 10))],
  t3=[S("Hearty Meals II", "+1 heart", "farmersdelight:beef_stew", A("max_health", 2)),
      (S("Feaster", "+25% eating speed", P + "cake", A("eat", 0.25)),
       S("Ascetic", "-20% hunger", P + "dried_kelp", HUNGER(0.20))),
      S("Second Helping III", "20% chance food isn't used up", P + "golden_apple", T("secondhelping", 20))],
  cap=S("Feast Master", "+2 hearts and -15% hunger", "farmersdelight:cooking_pot", A("max_health", 4), HUNGER(0.15))),
 dict(name="harvest", title="Harvest",
  t1=[S("Seed Pouch I", "5% chance harvested crops drop extra seeds", P + "wheat_seeds", T("seeds", 5)),
      S("Green Thumb", "+0.5 luck", P + "bone_meal", A("luck", 0.5)),
      S("Light Tread", "You never trample farmland", P + "farmland", T("lighttread")),
      S("Bountiful Harvest I", "5% chance crops drop double", P + "wheat", T("bountiful", 5))],
  t2=[S("Seed Pouch II", "10% chance for extra seeds", P + "melon_seeds", T("seeds", 10)),
      S("Replanter", "25% chance harvested crops replant themselves", P + "carrot", T("replant", 25)),
      S("Sickle Swing", "15% chance harvesting with a hoe also harvests ripe crops around it", P + "iron_hoe", T("sickle", 15)),
      S("Bountiful Harvest II", "10% chance crops drop double", P + "hay_block", T("bountiful", 10))],
  t3=[S("Seed Pouch III", "20% chance for extra seeds", P + "pumpkin_seeds", T("seeds", 20)),
      (S("Reaper", "Sickle Swing 30%", P + "diamond_hoe", T("sickle", 30)),
       S("Gardener", "Replanter 50%", P + "flower_pot", T("replant", 50))),
      S("Bountiful Harvest III", "20% chance crops drop double", P + "hay_block", T("bountiful", 20))],
  cap=S("Harvest Moon", "Harvested crops always replant themselves", P + "golden_hoe", T("replant", 100))),
 dict(name="angler", title="Angler",
  t1=[S("Lucky Lure", "+0.5 luck", P + "fishing_rod", A("luck", 0.5)),
      S("Patient Angler", "+10% experience gained", P + "experience_bottle", A("xp", 0.10)),
      S("River Wader", "+10% swim speed", P + "cod", A("swim", 0.10)),
      S("Double Catch I", "5% chance fishing gives an extra catch", P + "cod_bucket", T("doublecatch", 5))],
  t2=[S("Lucky Lure II", "+0.5 luck", P + "fishing_rod", A("luck", 0.5)),
      S("Angler's Patience", "+10% XP from orbs", P + "experience_bottle", A("orb_xp", 0.10)),
      S("Sea Legs", "Hold your breath longer", P + "pufferfish", A("oxygen", 1)),
      S("Double Catch II", "10% chance for an extra catch", P + "salmon_bucket", T("doublecatch", 10))],
  t3=[S("Treasure Angler", "+0.5 luck", P + "nautilus_shell", A("luck", 0.5)),
      (S("Deep Sea", "+15% swim speed and longer breath", P + "trident", A("swim", 0.15), A("oxygen", 1)),
       S("Old Salt", "+10% experience gained and +0.5 luck", P + "oak_boat", A("xp", 0.10), A("luck", 0.5))),
      S("Double Catch III", "20% chance for an extra catch", P + "tropical_fish_bucket", T("doublecatch", 20))],
  cap=S("Sea's Bounty", "+0.5 luck and +5% Double Catch", P + "heart_of_the_sea", A("luck", 0.5), T("doublecatchx", 5))),
 dict(name="rancher", title="Rancher",
  t1=[S("Pack Leader", "+10% pet damage", P + "bone", A("pet_dmg", 0.10)),
      S("Butcher", "10% chance animals you kill drop an extra item", P + "porkchop", T("butcher", 10)),
      S("Herder", "+10% mount speed", P + "lead", A("mount", 0.10)),
      S("Twins I", "5% chance breeding gives a second baby", P + "egg", T("twins", 5))],
  t2=[S("Pack Leader II", "+15% pet damage", P + "bone", A("pet_dmg", 0.15)),
      S("Loyal Pets", "Your pets take -20% damage", P + "name_tag", T("loyalpets", 20)),
      S("Fast Growth", "Babies you breed grow up 25% faster", P + "wheat", T("fastgrowth", 25)),
      S("Twins II", "10% chance for a second baby", P + "egg", T("twins", 10))],
  t3=[S("Beast Bond", "Your pets nearby slowly regenerate", P + "golden_carrot", T("beastbond")),
      (S("Alpha", "+20% pet damage", P + "wolf_armor", A("pet_dmg", 0.20)),
       S("Shepherd", "Butcher chance 25%", P + "shears", T("butcher", 25))),
      S("Twins III", "20% chance for a second baby", P + "turtle_egg", T("twins", 20))],
  cap=S("Beastmaster", "+20% pet damage and +5% Twins chance", P + "lead", A("pet_dmg", 0.20), T("twinsx", 5))),
], {2: [S("Gourmet & Harvest Link", "+15% natural regeneration", P + "glistering_melon_slice", A("regen", 0.15)),
        S("Harvest & Angler Link", "+0.5 luck", P + "rabbit_foot", A("luck", 0.5)),
        S("Angler & Rancher Link", "+10% experience gained", P + "experience_bottle", A("xp", 0.10)),
        S("Rancher & Gourmet Link", "+1 heart", P + "apple", A("max_health", 2))],
    3: [S("Gourmet & Harvest Link", "10% chance eating gives Saturation", P + "golden_carrot", T("cookedsat", 10)),
        S("Harvest & Angler Link", "+10% experience gained", P + "book", A("xp", 0.10)),
        S("Angler & Rancher Link", "+10% pet damage", P + "bone", A("pet_dmg", 0.10)),
        S("Rancher & Gourmet Link", "-10% hunger", P + "bread", HUNGER(0.10))]})
crop_v = {"crop7": var(op("get_broken_block_state"), test(block="#minecraft:crops", state={"age": "7"})),
          "beet": var(op("get_broken_block_state"), test(block=P + "beetroots", state={"age": "3"})),
          "wart": var(op("get_broken_block_state"), test(block=P + "nether_wart", state={"age": "3"})),
          "cocoa": var(op("get_broken_block_state"), test(block=P + "cocoa", state={"age": "2"}))}
farm.write([
    {"type": "puffish_skills:break_block", "data": {"variables": crop_v, "experience": [
        {"condition": c, "expression": "2"} for c in ("crop7", "beet", "wart", "cocoa")]}},
    stat_src([("animals_bred", 6), ("fish_caught", 6)]),
    item_src("eat_food", "get_eaten_item_stack", [("#c:foods", 1)]),
    item_src("craft_item", "get_crafted_item_stack", [("#c:foods", 1)]),
    item_src("smelt_item", "get_smelted_item_stack", [("#c:foods", 1)])])
TREES.append(farm)

# =========================== config + simple tick perks ===========================
put("data/%s/puffish_skills/config.json" % NS,
    {"version": 3, "categories": ["combat", "mining", "movement", "energy", "farming"]})
put("pack.mcmeta", {"pack": {"pack_format": 48, "description": "Skill trees: Combat, Mining, Movement, Energy, Farming & Food"}})
put("data/minecraft/tags/function/load.json", {"values": ["%s:load" % NS]})
put("data/minecraft/tags/function/tick.json", {"values": ["%s:tick" % NS]})
put("data/%s/function/load.mcfunction" % NS, "scoreboard objectives add st.timer dummy\n")
put("data/%s/function/tick.mcfunction" % NS, "\n".join([
    "scoreboard players add #fast st.timer 1",
    "scoreboard players add #slow st.timer 1",
    "execute if score #fast st.timer matches 40.. run function %s:pulse" % NS,
    "execute if score #slow st.timer matches 900.. run function %s:nourish" % NS, ""]))

def has(key):  # entity selector for "player has any st_<key>_... tag" is not possible; tags are per node,
    return key  # so the KubeJS script mirrors them into simple marker tags (st_has_<key>).
put("data/%s/function/pulse.mcfunction" % NS, "\n".join([
    "scoreboard players set #fast st.timer 0",
    "effect give @a[tag=st_has_darksight,y=-64,dy=104] minecraft:night_vision 15 0 true",
    "effect give @a[tag=st_has_spelunker,y=-64,dy=63] minecraft:haste 4 0 true",
    "effect give @a[tag=st_has_bedrockborn,y=-64,dy=63] minecraft:resistance 4 0 true",
    "execute as @a[tag=st_has_pickhaste] if items entity @s weapon.mainhand #minecraft:pickaxes run effect give @s minecraft:haste 4 0 true",
    "execute as @a[tag=st_has_dolphin] at @s if block ~ ~ ~ minecraft:water run effect give @s minecraft:dolphins_grace 3 0 true",
    "execute as @a[tag=st_has_aquaeyes] at @s anchored eyes if block ^ ^ ^ minecraft:water run effect give @s minecraft:night_vision 15 0 true",
    "execute as @a[tag=st_has_waterbreathing] at @s if block ~ ~1 ~ minecraft:water run effect give @s minecraft:water_breathing 4 0 true",
    ""]))
put("data/%s/function/nourish.mcfunction" % NS, "\n".join([
    "scoreboard players set #slow st.timer 0",
    "effect give @a[tag=st_has_nourished] minecraft:saturation 1 0 true", ""]))

with zipfile.ZipFile(OUT, "w", zipfile.ZIP_DEFLATED) as z:
    for p, data in sorted(files.items()):
        z.writestr(p, data)

if __name__ == "__main__":
    for t in TREES:
        print("%-9s %3d skills, %3d points (capstones need %d)" % (t.cid, len(t.skills), t.total, int(t.total * CAP_SHARE)))
    print(OUT, os.path.getsize(OUT), "bytes")
