package com.daworld.stararmory.gear;

import com.daworld.stararmory.*;
import com.daworld.starwrought.creative.Unmaker;
import net.minecraft.core.*;
import net.minecraft.core.particles.*;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.*;
import net.minecraft.sounds.*;
import net.minecraft.tags.TagKey;
import net.minecraft.world.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.*;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.*;
import net.neoforged.neoforge.common.*;

import java.util.List;

/** The things to hold. What they do when they hit is in Powers. */
public final class Arms {
    public static final TagKey<Block> MINES = TagKey.create(Registries.BLOCK, StarArmory.rl("mineable/all"));
    /** the black hole set never wears out: without this mark, having no uses at all would mean breaking at the first one */
    static Item.Properties fit(Line l, Item.Properties p) { p.fireResistant().stacksTo(1).rarity(l == Line.OMNI ? Rarity.EPIC : Rarity.RARE); return l.uses > 0 ? p : p.component(net.minecraft.core.component.DataComponents.UNBREAKABLE, new net.minecraft.world.item.component.Unbreakable(false)); }
    private static Item.Properties worn(Line l, Item.Properties p) { return l.uses > 0 ? fit(l, p).durability(l.uses) : fit(l, p); }
    /** total damage and speed as the tooltip shows them */
    private static ItemAttributeModifiers hits(double damage, double speed) {
        return ItemAttributeModifiers.builder().add(Attributes.ATTACK_DAMAGE, new AttributeModifier(Item.BASE_ATTACK_DAMAGE_ID, damage - 1, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND)
                .add(Attributes.ATTACK_SPEED, new AttributeModifier(Item.BASE_ATTACK_SPEED_ID, speed - 4, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND).build();
    }
    private static int at(Line l, int a, int b, int c, int d) { return switch (l) { case TIDE -> a; case BELT -> b; case FAULT -> c; case OMNI -> d; }; }

    /** the trident, the split blade and the black hole's own blade: right-click does what the set is about */
    public static final class Blade extends SwordItem implements Kinded {
        private final Line line;
        public Blade(Line l, Properties p) { super(l, fit(l, p).attributes(hits(at(l, 16, 22, 28, 70), at(l, 16, 10, 16, 20) / 10.))); line = l; }
        @Override public Line line() { return line; }
        @Override public String mesh() { return "weapon"; }
        @Override public InteractionResultHolder<ItemStack> use(Level l, Player p, InteractionHand h) {
            ItemStack s = p.getItemInHand(h); if (l instanceof ServerLevel sl) { int wait = Powers.strike(line, sl, (ServerPlayer) p); if (wait > 0) p.getCooldowns().addCooldown(this, wait); if (wait > 20 && line != Line.OMNI) s.hurtAndBreak(2, p, LivingEntity.getSlotForHand(h)); }
            return InteractionResultHolder.sidedSuccess(s, l.isClientSide);
        }
        @Override public void appendHoverText(ItemStack s, TooltipContext c, List<Component> out, TooltipFlag f) { Kinded.tips(this, out); }
    }

    /** the all-in-one tools, and the wheel hammer, which digs wider and hits harder but only mines. Sneak and right-click the air to pick how wide. */
    public static final class Digger extends DiggerItem implements Kinded {
        private final Line line; private final boolean wheel; private static boolean busy;
        public Digger(Line l, boolean wheel, Properties p) { super(l, wheel ? net.minecraft.tags.BlockTags.MINEABLE_WITH_PICKAXE : MINES, fit(l, p).component(Reg.WIDE.get(), 1).attributes(wheel ? hits(24, .9) : hits(at(l, 10, 12, 14, 40), 1.2))); line = l; this.wheel = wheel; }
        @Override public Line line() { return line; }
        @Override public String mesh() { return wheel ? "weapon" : "tool"; }
        private int widest() { return wheel || line == Line.OMNI ? 7 : line == Line.TIDE ? 3 : 5; }
        public static int wide(ItemStack s) { return s.getOrDefault(Reg.WIDE.get(), 1); }
        @Override public boolean canPerformAction(ItemStack s, ItemAbility a) { return ItemAbilities.DEFAULT_PICKAXE_ACTIONS.contains(a) || !wheel && (ItemAbilities.DEFAULT_AXE_ACTIONS.contains(a) || ItemAbilities.DEFAULT_SHOVEL_ACTIONS.contains(a) || ItemAbilities.DEFAULT_HOE_ACTIONS.contains(a)); }
        @Override public float getDestroySpeed(ItemStack s, BlockState b) { return line == Line.OMNI ? 1e6f : super.getDestroySpeed(s, b); }
        @Override public boolean isCorrectToolForDrops(ItemStack s, BlockState b) { return line == Line.OMNI || super.isCorrectToolForDrops(s, b); }
        @Override public InteractionResult useOn(UseOnContext c) {
            if (wheel || c.getPlayer() != null && c.getPlayer().isShiftKeyDown()) return InteractionResult.PASS;
            InteractionResult r = Items.NETHERITE_AXE.useOn(c); return r.consumesAction() ? r : Items.NETHERITE_HOE.useOn(c);
        }
        @Override public InteractionResultHolder<ItemStack> use(Level l, Player p, InteractionHand h) {
            ItemStack s = p.getItemInHand(h); if (!p.isShiftKeyDown()) return InteractionResultHolder.pass(s);
            int w = wide(s) >= widest() ? 1 : wide(s) + 2; s.set(Reg.WIDE.get(), w);
            if (l.isClientSide) { p.displayClientMessage(StarArmory.tr("wide", w, w).withColor(line.color), true); p.playSound(SoundEvents.UI_BUTTON_CLICK.value(), .3f, 1 + w * .08f); }
            return InteractionResultHolder.sidedSuccess(s, l.isClientSide);
        }
        @Override public boolean mineBlock(ItemStack s, Level l, BlockState st, BlockPos at, LivingEntity e) {
            boolean r = super.mineBlock(s, l, st, at, e); int n = wide(s) / 2;
            if (busy || n == 0 || !(e instanceof ServerPlayer p) || p.isShiftKeyDown() || st.getDestroySpeed(l, at) <= 0) return r;
            HitResult hit = p.pick(p.blockInteractionRange() + 1, 0, false);
            Direction.Axis a = hit instanceof BlockHitResult b && hit.getType() == HitResult.Type.BLOCK ? b.getDirection().getAxis() : Direction.getNearest(p.getLookAngle()).getAxis();
            busy = true;                                                 // each block goes through the player's own breaking, so land claims and other mods still have their say
            try {
                for (int u = -n; u <= n; u++) for (int v = -n; v <= n; v++) {
                    BlockPos q = switch (a) { case X -> at.offset(0, u, v); case Y -> at.offset(u, 0, v); case Z -> at.offset(u, v, 0); }; BlockState o = l.getBlockState(q); float hard = o.getDestroySpeed(l, q);
                    if (!q.equals(at) && !s.isEmpty() && !o.isAir() && !o.hasBlockEntity() && hard >= 0 && hard <= st.getDestroySpeed(l, at) + 20 && o.is(wheel ? net.minecraft.tags.BlockTags.MINEABLE_WITH_PICKAXE : MINES)) p.gameMode.destroyBlock(q);
                }
            } finally { busy = false; }
            return r;
        }
        /** the black hole tool also takes what nothing else can break, the way The Unmaker does */
        static void unmake(ServerPlayer p, ItemStack s, BlockPos at) { if (s.getItem() instanceof Digger d && d.line == Line.OMNI) Unmaker.unmake(p, at); }
        @Override public void appendHoverText(ItemStack s, TooltipContext c, List<Component> out, TooltipFlag f) { Kinded.tips(this, out); out.add(StarArmory.tr("wide", wide(s), wide(s)).withColor(line.color)); }
    }

    public static final class Bow extends BowItem implements Kinded {
        private final Line line;
        public Bow(Line l, Properties p) { super(worn(l, p)); line = l; }
        @Override public Line line() { return line; }
        @Override public String mesh() { return "bow"; }
        @Override public AbstractArrow customArrow(AbstractArrow a, ItemStack ammo, ItemStack bow) {
            a = super.customArrow(a, ammo, bow); a.setBaseDamage(a.getBaseDamage() * line.bow); a.getPersistentData().putString(Powers.SHOT, line.id); if (line == Line.OMNI) a.pickup = AbstractArrow.Pickup.CREATIVE_ONLY; return a;
        }
        @Override public int getEnchantmentValue() { return line.getEnchantmentValue(); }
        @Override public boolean isValidRepairItem(ItemStack s, ItemStack with) { return line.getRepairIngredient().test(with); }
        @Override public void appendHoverText(ItemStack s, TooltipContext c, List<Component> out, TooltipFlag f) { Kinded.tips(this, out); }
    }

    public static final class Shield extends ShieldItem implements Kinded {
        private final Line line;
        public Shield(Line l, Properties p) { super(worn(l, p)); line = l; }
        @Override public Line line() { return line; }
        @Override public String mesh() { return "shield"; }
        @Override public String getDescriptionId(ItemStack s) { return getDescriptionId(); }
        @Override public int getEnchantmentValue() { return line.getEnchantmentValue(); }
        @Override public boolean isValidRepairItem(ItemStack s, ItemStack with) { return line.getRepairIngredient().test(with); }
        @Override public void appendHoverText(ItemStack s, TooltipContext c, List<Component> out, TooltipFlag f) { Kinded.tips(this, out); }
    }

    /** a mace: the farther you fall, the harder it hits */
    public static final class Mace extends MaceItem implements Kinded {
        private final Line line;
        public Mace(Line l, Properties p) { super(worn(l, p).component(net.minecraft.core.component.DataComponents.TOOL, MaceItem.createToolProperties()).attributes(hits(at(l, 12, 16, 20, 50), at(l, 8, 8, 8, 12) / 10.))); line = l; }
        @Override public Line line() { return line; }
        @Override public String mesh() { return "mace"; }
        @Override public float getAttackDamageBonus(Entity e, float damage, net.minecraft.world.damagesource.DamageSource src) { return super.getAttackDamageBonus(e, damage, src) * at(line, 12, 15, 20, 50) / 10; }
        @Override public int getEnchantmentValue() { return line.getEnchantmentValue(); }
        @Override public boolean isValidRepairItem(ItemStack s, ItemStack with) { return line.getRepairIngredient().test(with); }
        @Override public void appendHoverText(ItemStack s, TooltipContext c, List<Component> out, TooltipFlag f) { Kinded.tips(this, out); }
    }

    /** the spell book when no spell mod is there to read it */
    public static final class Book extends Item implements Kinded {
        private final Line line;
        public Book(Line l, Properties p) { super(fit(l, p)); line = l; }
        @Override public Line line() { return line; }
        @Override public String mesh() { return "book"; }
        @Override public void appendHoverText(ItemStack s, TooltipContext c, List<Component> out, TooltipFlag f) { out.add(StarArmory.tr("book.alone").withColor(0x9AA0BC)); }
    }
    private Arms() { }
}
