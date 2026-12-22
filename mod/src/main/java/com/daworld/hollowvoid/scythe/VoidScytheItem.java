package com.daworld.hollowvoid.scythe;

import com.daworld.hollowvoid.ModRegistry;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.server.level.ServerLevel;
import software.bernie.geckolib.animatable.GeoItem;
import software.bernie.geckolib.animatable.client.GeoRenderProvider;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.PlayState;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;

import java.util.List;
import java.util.function.Consumer;

/** The Void Scythe: right-click for Void Harvest, sneak + right-click for Rift Step. */
public class VoidScytheItem extends SwordItem implements GeoItem {
    private static final RawAnimation IDLE = RawAnimation.begin().thenLoop("animation.void_scythe.idle");
    private static final RawAnimation SKILL = RawAnimation.begin().thenPlay("animation.void_scythe.skill");
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

    public VoidScytheItem(Tier tier, Properties props) {
        super(tier, props);
        GeoItem.registerSyncedAnimatable(this);
    }

    // ---- GeckoLib: the black hole's disk spins and the ring pulses; a skill makes the hole flare ----
    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "idle", 0, state -> state.setAndContinue(IDLE)));
        controllers.add(new AnimationController<>(this, "skill", 0, state -> PlayState.STOP).triggerableAnim("skill", SKILL));
    }
    @Override public AnimatableInstanceCache getAnimatableInstanceCache() { return cache; }
    @Override
    public void createGeoRenderer(Consumer<GeoRenderProvider> consumer) {
        consumer.accept(new GeoRenderProvider() {
            private BlockEntityWithoutLevelRenderer renderer;
            @Override public BlockEntityWithoutLevelRenderer getGeoItemRenderer() {
                if (renderer == null) renderer = new com.daworld.hollowvoid.client.VoidScytheRenderer();
                return renderer;
            }
        });
    }

    public static ScytheCooldowns cooldowns(ItemStack s) { return s.getOrDefault(ModRegistry.SCYTHE_COOLDOWNS.get(), ScytheCooldowns.NONE); }

    static void say(Player p, String txt, boolean ready) {
        p.displayClientMessage(ready ? Component.literal("\u2726 " + txt).withStyle(ChatFormatting.LIGHT_PURPLE)
                : Component.literal(txt).withStyle(ChatFormatting.DARK_PURPLE), true);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player p, InteractionHand hand) {
        ItemStack stack = p.getItemInHand(hand);
        if (hand != InteractionHand.MAIN_HAND || p.isSpectator()) return InteractionResultHolder.pass(stack);
        if (level.isClientSide) return InteractionResultHolder.success(stack);
        long now = level.getGameTime();
        ScytheCooldowns cd = cooldowns(stack);
        boolean rift = p.isShiftKeyDown() || p.isCrouching();
        long ready = rift ? cd.riftReady() : cd.harvestReady();
        String name = rift ? "Rift Step" : "Void Harvest";
        if (now < ready) {
            say(p, name + " ready in " + (long) Math.ceil((ready - now) / 20.0) + "s", false);
            return InteractionResultHolder.fail(stack);
        }
        stack.set(ModRegistry.SCYTHE_COOLDOWNS.get(), rift ? cd.withRift(now, ScytheSkills.RIFT_CD) : cd.withHarvest(now, ScytheSkills.HARVEST_CD));
        if (rift) ScytheSkills.rift(p); else ScytheSkills.harvest(p);
        try { triggerAnim(p, GeoItem.getOrAssignId(stack, (ServerLevel) level), "skill", "skill"); }
        catch (RuntimeException e) { /* a connection without GeckoLib's channel: the skill still happens, just no flare */ }
        return InteractionResultHolder.success(stack);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext ctx, List<Component> lines, TooltipFlag flag) {
        lines.add(Component.literal("Reap: hits cleave the arc in front for 60%").withStyle(ChatFormatting.DARK_PURPLE));
        lines.add(Component.literal("Right-click: Void Harvest (300%, 20s)").withStyle(ChatFormatting.LIGHT_PURPLE));
        lines.add(Component.literal("Sneak + right-click: Rift Step (200%, 10s)").withStyle(ChatFormatting.LIGHT_PURPLE));
    }
}
