package com.daworld.starwrought.creative;

import com.daworld.starwrought.Starwrought;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.neoforge.common.ItemAbilities;
import net.neoforged.neoforge.common.ItemAbility;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

import java.util.List;

/** The Unmaker: whatever it touches is gone in one hit, also what nothing else can break. Every block goes through the player's own breaking, so claimed land stays safe. */
public final class Unmaker extends Item {
    static final TagKey<Block> NEVER = TagKey.create(Registries.BLOCK, Starwrought.rl("never_unmade"));
    public Unmaker(Properties p) { super(p); }
    @Override public float getDestroySpeed(ItemStack s, BlockState b) { return 1e9f; }
    @Override public boolean isCorrectToolForDrops(ItemStack s, BlockState b) { return true; }
    @Override public boolean canPerformAction(ItemStack s, ItemAbility a) { return ItemAbilities.DEFAULT_PICKAXE_ACTIONS.contains(a) || ItemAbilities.DEFAULT_AXE_ACTIONS.contains(a) || ItemAbilities.DEFAULT_SHOVEL_ACTIONS.contains(a) || ItemAbilities.DEFAULT_HOE_ACTIONS.contains(a); }
    /** blocks that can't be mined at all: the usual way never gets to them */
    public static boolean unmake(ServerPlayer p, BlockPos at) {
        BlockState b = p.level().getBlockState(at);
        if (b.isAir() || b.is(NEVER) || b.getDestroySpeed(p.level(), at) >= 0 || !p.mayBuild() || !p.level().mayInteract(p, at) || !p.canInteractWithBlock(at, 1)) return false;
        return p.gameMode.destroyBlock(at);
    }
    public static void init() {
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, (PlayerInteractEvent.LeftClickBlock e) -> { if (!e.isCanceled() && e.getAction() == PlayerInteractEvent.LeftClickBlock.Action.START && e.getItemStack().getItem() instanceof Unmaker && e.getEntity() instanceof ServerPlayer p) unmake(p, e.getPos()); });
    }
    @Override public void appendHoverText(ItemStack s, TooltipContext c, List<Component> out, TooltipFlag f) { for (int k = 1; k < 3; k++) out.add(Component.translatable(getDescriptionId() + ".tip" + k).withColor(0x9AA0BC)); }
}
