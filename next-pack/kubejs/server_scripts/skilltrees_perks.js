// Skill tree perks (Pufferfish's Skills datapack "skilltrees").
// Skills grant player tags "st_<perk>_<value>_<tree>_<skill>". Chance perks that rank up (5/10/20) use the
// highest rank owned; stacking perks (damage reductions, "x" bonuses) add up.

// Wrapped in a function so these names never clash with other KubeJS scripts (they share one scope).
;(function () {
const $Tags = Java.loadClass('net.neoforged.neoforge.common.Tags$EntityTypes')
const $DmgTagsC = Java.loadClass('net.neoforged.neoforge.common.Tags$DamageTypes')
const $DmgTags = Java.loadClass('net.minecraft.tags.DamageTypeTags')
const $DmgTypes = Java.loadClass('net.minecraft.world.damagesource.DamageTypes')
const $TagKey = Java.loadClass('net.minecraft.tags.TagKey')
const $Registries = Java.loadClass('net.minecraft.core.registries.Registries')
const $RL = Java.loadClass('net.minecraft.resources.ResourceLocation')
const $EnergyCap = Java.loadClass('net.neoforged.neoforge.capabilities.Capabilities$EnergyStorage')
const $ItemEntity = Java.loadClass('net.minecraft.world.entity.item.ItemEntity')
const $CropBlock = Java.loadClass('net.minecraft.world.level.block.CropBlock')
const $Animal = Java.loadClass('net.minecraft.world.entity.animal.Animal')
const $Tamable = Java.loadClass('net.minecraft.world.entity.TamableAnimal')
const $Player = Java.loadClass('net.minecraft.world.entity.player.Player')
const $LivingEntity = Java.loadClass('net.minecraft.world.entity.LivingEntity')
const $RecipeType = Java.loadClass('net.minecraft.world.item.crafting.RecipeType')
const $SingleInput = Java.loadClass('net.minecraft.world.item.crafting.SingleRecipeInput')
const $DataComponents = Java.loadClass('net.minecraft.core.component.DataComponents')
const $MobEffects = Java.loadClass('net.minecraft.world.effect.MobEffects')
const $Effect = Java.loadClass('net.minecraft.world.effect.MobEffectInstance')
const $Category = Java.loadClass('net.minecraft.world.effect.MobEffectCategory')
const $ItemStack = Java.loadClass('net.minecraft.world.item.ItemStack')
const $BlockPos = Java.loadClass('net.minecraft.core.BlockPos')
const $Component = Java.loadClass('net.minecraft.network.chat.Component')
const $Fmt = Java.loadClass('net.minecraft.ChatFormatting')
const $LeftClick = Java.loadClass('net.neoforged.neoforge.event.entity.player.PlayerInteractEvent$LeftClickBlock')
const $LeftAction = Java.loadClass('net.neoforged.neoforge.event.entity.player.PlayerInteractEvent$LeftClickBlock$Action')
const $Result = Java.loadClass('net.neoforged.neoforge.event.entity.living.MobEffectEvent$Applicable$Result')

const EV = 'net.neoforged.neoforge.event.'
const blockTag = id => $TagKey.create($Registries.BLOCK, $RL.parse(id))
const itemTag = id => $TagKey.create($Registries.ITEM, $RL.parse(id))
const T_ORES = blockTag('c:ores'), T_IRON = blockTag('c:ores/iron'), T_COPPER = blockTag('c:ores/copper'), T_GOLD = blockTag('c:ores/gold')
const T_RAW = itemTag('c:raw_materials'), T_SALVAGE = itemTag('skilltrees:salvage'), T_DOUBLE = itemTag('skilltrees:double_craft')
const GEMS = ['minecraft:lapis_lazuli', 'minecraft:lapis_lazuli', 'minecraft:quartz', 'minecraft:quartz', 'minecraft:amethyst_shard',
  'minecraft:amethyst_shard', 'ae2:certus_quartz_crystal', 'minecraft:emerald', 'minecraft:diamond']
const ALLOYS = [[T_IRON, 'stellarores:steel_ingot'], [T_COPPER, 'stellarores:bronze_ingot'], [T_GOLD, 'stellarores:electrum_ingot']]

// ---------- perk lookup ----------
const MAXED = { crush: 1, execute: 1, laststand: 1, secondwind: 1, instabreak: 1, smelt: 1, gem: 1, alloy: 1, adrenaline: 1,
  featherfall: 1, gills: 1, steed: 1, refund: 1, refundcap: 1, trickle: 1, salvage: 1, doublecraft: 1, secondhelping: 1,
  bountiful: 1, seeds: 1, doublecatch: 1, twins: 1, sickle: 1, replant: 1, butcher: 1, cleanse: 1, deflect: 1, riposte: 1,
  shieldbearer: 1, spiked: 1, tricklemult: 1, fastgrowth: 1, loyalpets: 1, cookedsat: 1 }
const MARKERS = ['darksight', 'spelunker', 'bedrockborn', 'pickhaste', 'dolphin', 'aquaeyes', 'waterbreathing', 'nourished']
const PERK_TAG = /^st_([a-z]+)_(\d+)_/
const cache = {}
const state = {}   // per-player cooldowns and flags

function perks(p) {
  const id = String(p.uuid)
  const tags = p.getTags()
  const sig = tags.size() + ':' + tags.hashCode()
  const c = cache[id]
  if (c && c.sig == sig) return c.perks
  const out = {}
  tags.forEach(t => {
    const m = PERK_TAG.exec(String(t)); if (!m) return
    const k = m[1], v = parseInt(m[2])
    out[k] = MAXED[k] ? Math.max(out[k] || 0, v) : (out[k] || 0) + v
  })
  cache[id] = { sig: sig, perks: out }
  return out
}
function st(p) { const id = String(p.uuid); return state[id] || (state[id] = {}) }
const roll = pct => pct > 0 && Math.random() * 100 < pct
// KubeJS calls Level.getGameTime() getTime() in scripts
const now = lvl => (typeof lvl.getTime === 'function' ? lvl.getTime() : lvl.getGameTime())
// stack.is(tag) / state.is(tag) are ambiguous overloads in Rhino; KubeJS's hasTag(id) on the item/block is not
const itemHas = (stack, tag) => stack.getItem().hasTag(tag.location())
const blockHas = (state, tag) => state.getBlock().hasTag(tag.location())
function give(p, stack) { if (!p.addItem(stack)) p.drop(stack, false) }
function dropAt(event, stack) {
  const pos = event.getPos()
  event.getDrops().add(new $ItemEntity(event.getLevel(), pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, stack))
}
const isPlayer = e => e instanceof $Player
// KubeJS turns entity.getType() into the id string ("minecraft:zombie"), so the boss tag is read from the registry
// once and checked by id
const $BuiltIn = Java.loadClass('net.minecraft.core.registries.BuiltInRegistries')
let bossIds = null
function isBoss(e) {
  if (!bossIds) {
    var opt = $BuiltIn.ENTITY_TYPE.getTag($Tags.BOSSES)
    if (!opt.isPresent()) return false
    var ids = {}
    var it = opt.get().iterator()
    while (it.hasNext()) ids[String(it.next().unwrapKey().get().location())] = 1
    bossIds = ids
    console.info('[skilltrees] ' + Object.keys(ids).length + ' boss types (c:bosses)')
  }
  return !!bossIds[String(e.getType())]
}

// Errors inside game events would crash the server, so every handler is guarded and logs at most once a minute.
const lastErr = {}
function guard(name, fn) {
  return event => {
    try { fn(event) } catch (err) {
      const t = Date.now()
      if (!lastErr[name] || t - lastErr[name] > 60000) { lastErr[name] = t; console.error('[skilltrees] ' + name + ' failed: ' + err) }
    }
  }
}
// KubeJS renames DamageSource.getEntity() to getActual() and getDirectEntity() to getImmediate() for scripts
function attackerOf(src) { return src ? (typeof src.getActual === 'function' ? src.getActual() : src.getEntity()) : null }
function directOf(src) { return src ? (typeof src.getImmediate === 'function' ? src.getImmediate() : src.getDirectEntity()) : null }
function on(cls, fn) { NativeEvents.onEvent(cls, guard(String(cls), fn)) }

// ---------- damage taken / dealt ----------
on(EV + 'entity.living.LivingIncomingDamageEvent', event => {
  const victim = event.getEntity()
  const src = event.getSource()
  let amount = event.getAmount()

  if (isPlayer(victim)) {
    const k = perks(victim)
    if (k.featherfall && src.is($DmgTags.IS_FALL) && roll(k.featherfall)) { event.setCanceled(true); return }
    if (k.magma && src.is($DmgTypes.HOT_FLOOR)) { event.setCanceled(true); return }
    if (k.lightimmune && src.is($DmgTags.IS_LIGHTNING)) { event.setCanceled(true); return }
    if (src.is($DmgTags.IS_PROJECTILE)) {
      if (k.deflect && roll(k.deflect)) { event.setCanceled(true); return }
      amount *= 1 - Math.min(k.projred || 0, 60) / 100
    }
    if (src.is($DmgTags.IS_FIRE)) amount *= 1 - Math.min(k.firered || 0, 60) / 100
    if (src.is($DmgTagsC.IS_MAGIC)) amount *= 1 - Math.min(k.magicred || 0, 60) / 100
    if (src.is($DmgTags.IS_LIGHTNING)) amount *= 1 - Math.min(k.lightred || 0, 60) / 100
    if (k.adrenaline && roll(k.adrenaline)) victim.addEffect(new $Effect($MobEffects.MOVEMENT_SPEED, 100, 1))
  } else {
    // mounts and pets protected by their rider / owner
    const rider = victim.getControllingPassenger()
    if (rider && isPlayer(rider) && perks(rider).steed && roll(perks(rider).steed)) { event.setCanceled(true); return }
    if (victim instanceof $Tamable && victim.isTame()) {
      const owner = victim.getOwner()
      if (owner && isPlayer(owner) && perks(owner).loyalpets) amount *= 1 - perks(owner).loyalpets / 100
    }
  }

  const attacker = attackerOf(src)
  if (attacker && isPlayer(attacker) && attacker != victim && !isPlayer(victim)) {
    const k = perks(attacker), s = st(attacker), t = now(victim.level)
    if (k.riposte && s.riposteUntil && t < s.riposteUntil) { amount *= 1 + k.riposte / 100; s.riposteUntil = 0 }
    if (k.execute && !isBoss(victim) && victim.getHealth() <= victim.getMaxHealth() * 0.2 && roll(k.execute)) {
      // dw_execute_fx.js plays the void beam + tendril and lands the kill itself; if it can't, kill on the hit as always
      if (!(typeof dwExecuteFx === 'function' && dwExecuteFx(attacker, victim)))
        amount = Math.max(amount, victim.getHealth() + victim.getAbsorptionAmount() + 1)
    } else if (k.crush && roll(k.crush)) {
      const vid = String(victim.uuid)
      s.crushCd = s.crushCd || {}
      if (!isBoss(victim) || !s.crushCd[vid] || t >= s.crushCd[vid]) {
        amount += victim.getMaxHealth() * 0.1
        if (isBoss(victim)) s.crushCd[vid] = t + 100
      }
    }
  }
  event.setAmount(amount)
})

// ---------- shields ----------
on(EV + 'entity.living.LivingShieldBlockEvent', event => {
  const p = event.getEntity()
  if (!isPlayer(p) || !event.getBlocked()) return
  const k = perks(p), s = st(p), t = now(p.level)
  const attacker = attackerOf(event.getDamageSource())
  if (k.riposte) s.riposteUntil = t + 100
  if (k.shieldregen && (!s.regenAt || t >= s.regenAt)) { p.heal(1); s.regenAt = t + 100 }
  if (attacker && attacker instanceof $LivingEntity && directOf(event.getDamageSource()) == attacker) {
    if (k.shieldbash) attacker.knockback(0.8, p.getX() - attacker.getX(), p.getZ() - attacker.getZ())
    if (k.spiked) attacker.hurt(p.damageSources().thorns(p), event.getBlockedDamage() * k.spiked / 100)
  }
})
on(EV + 'entity.living.LivingKnockBackEvent', event => {
  const p = event.getEntity()
  if (isPlayer(p) && p.isBlocking() && perks(p).shieldbearer) event.setStrength(event.getStrength() * (1 - perks(p).shieldbearer / 100))
})

// ---------- deaths: Last Stand, Phoenix, Second Wind ----------
on(EV + 'entity.living.LivingDeathEvent', event => {
  const victim = event.getEntity()
  const src = event.getSource(), t = now(victim.level)
  if (isPlayer(victim)) {
    const k = perks(victim), s = st(victim)
    if (k.phoenix && src.is($DmgTags.IS_FIRE) && (!s.phoenixAt || t >= s.phoenixAt)) {
      event.setCanceled(true); victim.setHealth(2); victim.clearFire()
      victim.addEffect(new $Effect($MobEffects.FIRE_RESISTANCE, 300, 0)); s.phoenixAt = t + 6000
      victim.displayClientMessage($Component.literal('Phoenix: you rise from the flames!').withStyle($Fmt.GOLD), true); return
    }
    if (k.laststand && (!s.lastStandAt || t >= s.lastStandAt) && roll(k.laststand)) {
      event.setCanceled(true); victim.setHealth(2); s.lastStandAt = t + 1200
      victim.displayClientMessage($Component.literal('Last Stand!').withStyle($Fmt.GOLD), true)
    }
    return
  }
  const killer = attackerOf(src)
  if (killer && isPlayer(killer) && perks(killer).secondwind && roll(perks(killer).secondwind)) killer.heal(4)
})

// ---------- Hex Breaker ----------
on(EV + 'entity.living.MobEffectEvent$Applicable', event => {
  const e = event.getEntity()
  if (!isPlayer(e)) return
  const k = perks(e)
  if (k.cleanse && event.getEffectInstance().getEffect().value().getCategory() == $Category.HARMFUL && roll(k.cleanse))
    event.setResult($Result.DO_NOT_APPLY)
})

// ---------- Instabreak ----------
on($LeftClick, event => {
  const p = event.getEntity()
  if (!isPlayer(p) || event.getAction() != $LeftAction.START) return
  const k = perks(p)
  st(p).insta = k.instabreak && roll(k.instabreak) ? event.getPos().asLong() : null
})
on(EV + 'entity.player.PlayerEvent$BreakSpeed', event => {
  const p = event.getEntity()
  if (!isPlayer(p)) return
  const s = st(p), pos = event.getPosition()
  if (s.insta == null || !pos.isPresent() || pos.get().asLong() != s.insta) return
  if (event.getState().getDestroySpeed(p.level, pos.get()) < 0) return   // never bedrock etc.
  s.insta = null
  event.setNewSpeed(1e9)
})

// ---------- block drops: ores and crops ----------
let sickleBusy = false
on(EV + 'level.BlockDropsEvent', event => {
  const p = event.getBreaker()
  if (!p || !isPlayer(p)) return
  const k = perks(p), bs = event.getState(), lvl = event.getLevel()
  const tool = p.getMainHandItem()   // the event's tool is a copy, so repair the real one
  if (k.reinforced && tool.isDamageableItem() && tool.getDamageValue() > 0 && roll(Math.min(k.reinforced, 60)))
    tool.setDamageValue(tool.getDamageValue() - 1)

  if (blockHas(bs, T_ORES)) {
    if (k.smelt && roll(k.smelt)) {
      event.getDrops().forEach(ie => {
        const stack = ie.getItem()
        if (!itemHas(stack, T_RAW) && stack.getItem() != bs.getBlock().asItem()) return
        const r = lvl.getRecipeManager().getRecipeFor($RecipeType.SMELTING, new $SingleInput(stack), lvl)
        if (r.isPresent()) ie.setItem(r.get().value().getResultItem(lvl.registryAccess()).copyWithCount(stack.getCount()))
      })
    }
    if (k.gem && roll(k.gem)) dropAt(event, Item.of(GEMS[Math.floor(Math.random() * GEMS.length)]))
    if (k.alloy && roll(k.alloy)) ALLOYS.forEach(a => { if (blockHas(bs, a[0])) dropAt(event, Item.of(a[1])) })
    return
  }

  const block = bs.getBlock()
  if (!(block instanceof $CropBlock) || !block.isMaxAge(bs)) return
  const seed = block.asItem()
  if (k.bountiful && roll(k.bountiful)) {
    const extra = []
    event.getDrops().forEach(ie => extra.push(ie.getItem().copy()))
    extra.forEach(s => dropAt(event, s))
  }
  if (k.seeds && roll(k.seeds)) dropAt(event, new $ItemStack(seed, 1 + Math.floor(Math.random() * 2)))
  if (k.replant && roll(k.replant)) {
    let took = false
    event.getDrops().forEach(ie => { if (!took && ie.getItem().getItem() == seed) { ie.getItem().shrink(1); took = true } })
    if (took) {
      const pos = event.getPos().immutable()
      lvl.getServer().scheduleInTicks(1, () => { if (lvl.getBlockState(pos).isAir()) lvl.setBlockAndUpdate(pos, block.defaultBlockState()) })
    }
  }
  if (!sickleBusy && k.sickle && itemHas(p.getMainHandItem(), itemTag('minecraft:hoes')) && roll(k.sickle)) {
    sickleBusy = true
    try {
      const c = event.getPos()
      for (let dx = -1; dx <= 1; dx++) for (let dz = -1; dz <= 1; dz++) {
        if (dx == 0 && dz == 0) continue
        const q = c.offset(dx, 0, dz), qs = lvl.getBlockState(q)
        if (qs.getBlock() instanceof $CropBlock && qs.getBlock().isMaxAge(qs)) lvl.destroyBlock(q, true, p)
      }
    } finally { sickleBusy = false }
  }
})
on(EV + 'level.BlockEvent$FarmlandTrampleEvent', event => {
  const e = event.getEntity()
  if (e && isPlayer(e) && perks(e).lighttread) event.setCanceled(true)
})

// ---------- food ----------
on(EV + 'entity.living.LivingEntityUseItemEvent$Finish', event => {
  const p = event.getEntity()
  if (!isPlayer(p)) return
  const used = event.getItem()
  if (used.get($DataComponents.FOOD) == null) return
  const k = perks(p)
  if (k.secondhelping && roll(k.secondhelping)) {
    const res = event.getResultStack()
    if (res.isEmpty()) event.setResultStack(used.copyWithCount(1))
    else if ($ItemStack.isSameItemSameComponents(res, used)) res.grow(1)
    else give(p, used.copyWithCount(1))
  }
  if (k.cookedsat && roll(k.cookedsat)) p.addEffect(new $Effect($MobEffects.SATURATION, 2, 0))
})

// ---------- fishing, breeding, butchering ----------
on(EV + 'entity.player.ItemFishedEvent', event => {
  const p = event.getEntity()
  if (!isPlayer(p)) return
  const k = perks(p), chance = (k.doublecatch || 0) + (k.doublecatchx || 0)
  if (roll(chance)) event.getDrops().forEach(s => give(p, s.copy()))
})
on(EV + 'entity.living.BabyEntitySpawnEvent', event => {
  const p = event.getCausedByPlayer(), child = event.getChild()
  if (!p || !isPlayer(p) || !child) return
  const k = perks(p)
  if (k.fastgrowth) child.setAge(Math.floor(-24000 * (1 - k.fastgrowth / 100)))
  const a = event.getParentA(), b = event.getParentB()
  if (roll((k.twins || 0) + (k.twinsx || 0)) && a instanceof $Animal && b instanceof $Animal) {
    const lvl = a.level
    const twin = a.getBreedOffspring(lvl, b)
    if (twin) {
      twin.setBaby(true)
      if (k.fastgrowth) twin.setAge(Math.floor(-24000 * (1 - k.fastgrowth / 100)))
      twin.moveTo(a.getX(), a.getY(), a.getZ(), 0, 0)
      lvl.addFreshEntityWithPassengers(twin)
    }
  }
})
on(EV + 'entity.living.LivingDropsEvent', event => {
  const victim = event.getEntity(), killer = attackerOf(event.getSource())
  if (!(victim instanceof $Animal) || !killer || !isPlayer(killer)) return
  const drops = event.getDrops()
  if (drops.isEmpty() || !roll(perks(killer).butcher)) return
  const arr = drops.toArray()
  const pick = arr[Math.floor(Math.random() * arr.length)]
  drops.add(new $ItemEntity(victim.level, victim.getX(), victim.getY(), victim.getZ(), pick.getItem().copyWithCount(1)))
})

// ---------- crafting: Salvage, Double Craft ----------
on(EV + 'entity.player.PlayerEvent$ItemCraftedEvent', event => {
  const p = event.getEntity()
  if (!isPlayer(p)) return
  const k = perks(p), out = event.getCrafting(), inv = event.getInventory()
  if (itemHas(out, T_SALVAGE) && roll((k.salvage || 0) + (k.salvagex || 0))) {
    const pool = []
    for (let i = 0; i < inv.getContainerSize(); i++) { const s = inv.getItem(i); if (!s.isEmpty() && !s.hasCraftingRemainingItem()) pool.push(s) }
    if (pool.length) give(p, pool[Math.floor(Math.random() * pool.length)].copyWithCount(1))
  }
  if (itemHas(out, T_DOUBLE) && roll((k.doublecraft || 0) + (k.doublecraftx || 0))) give(p, out.copy())
})

// ---------- once a second: energy refund/charging, air, regen, markers ----------
const ENERGY_SKIP = /battery|energy_cell|energy_cube|induction|tablet|flux_storage|capacitor|ender_cell/
const lastEnergy = {}
function energyOf(stack) { return stack.isEmpty() ? null : stack.getCapability($EnergyCap.ITEM) }
function charge(stack, pct) {
  const e = energyOf(stack); if (!e) return
  const amt = Math.floor(e.getMaxEnergyStored() * pct / 100)
  if (amt > 0) e.receiveEnergy(amt, false)
}

PlayerEvents.tick(guard('tick', event => {
  const p = event.player
  if (p.tickCount % 20 != 0) return
  const k = perks(p), s = st(p), id = String(p.uuid), lvl = p.level
  const tags = p.getTags()
  MARKERS.forEach(m => { const want = !!k[m], has = tags.contains('st_has_' + m); if (want && !has) p.addTag('st_has_' + m); if (!want && has) p.removeTag('st_has_' + m) })

  // Energy refund on powered gear you carry
  const refund = Math.min((k.refund || 0) + (k.refundx || 0), k.refundcap || 30) / 100
  if (refund > 0) {
    const last = lastEnergy[id] || (lastEnergy[id] = {}), inv = p.getInventory()
    for (let slot = 0; slot < inv.getContainerSize(); slot++) {
      const stack = inv.getItem(slot), e = energyOf(stack), sid = String(stack.id)
      if (!e || ENERGY_SKIP.test(sid)) { delete last[slot]; continue }
      let cur = e.getEnergyStored(); const prev = last[slot]
      if (prev && prev[0] == sid && cur < prev[1]) {
        const back = Math.floor((prev[1] - cur) * refund)
        if (back > 0) { e.receiveEnergy(back, false); cur = e.getEnergyStored() }
      }
      last[slot] = [sid, cur]
    }
  } else delete lastEnergy[id]

  // Trickle Charge, Static Charge
  const secs = s.secs = (s.secs || 0) + 1
  if (k.trickle && secs % (k.perpetual ? 20 : 60) == 0) {
    const pct = (k.trickle + (k.tricklex || 0)) * (1 + (k.tricklemult || 0) / 100)
    charge(p.getMainHandItem(), pct)
    if (k.dynamo) p.getArmorSlots().forEach(a => charge(a, pct))
  }
  if (k.staticcharge && secs % 20 == 0 && lvl.isRainingAt($BlockPos.containing(p.getX(), p.getY() + 2, p.getZ()))) charge(p.getMainHandItem(), 0.5)

  // Gills, Runner's High, mounts, pets, shields
  if (k.gills && p.isUnderWater() && p.getAirSupply() < p.getMaxAirSupply() && roll(k.gills))
    p.setAirSupply(Math.min(p.getMaxAirSupply(), p.getAirSupply() + 30))
  if (k.runnershigh && p.isSprinting() && (!s.runAt || secs >= s.runAt)) { p.addEffect(new $Effect($MobEffects.REGENERATION, 60, 0)); s.runAt = secs + 30 }
  const mount = p.getVehicle()
  if (k.saddlebond && mount instanceof $LivingEntity) mount.heal(0.5)
  if (k.beastbond && secs % 3 == 0)
    lvl.getEntitiesOfClass($Tamable, p.getBoundingBox().inflate(16)).forEach(pet => { if (pet.isOwnedBy(p)) pet.heal(1) })
  if (k.quickguard) [p.getMainHandItem(), p.getOffhandItem()].forEach(h => {
    const cd = p.getCooldowns()
    if (!h.isEmpty() && cd.isOnCooldown(h.getItem()) && cd.getCooldownPercent(h.getItem(), 0) <= 0.5) cd.removeCooldown(h.getItem())
  })
}))

PlayerEvents.loggedOut(event => {
  const id = String(event.player.uuid)
  delete cache[id]; delete state[id]; delete lastEnergy[id]
})
})()
