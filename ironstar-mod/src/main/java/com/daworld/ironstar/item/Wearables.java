package com.daworld.ironstar.item;

import com.daworld.ironstar.Reg;
import com.daworld.ironstar.IronStar;
import com.daworld.ironstar.block.GlowBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import java.util.List;
import java.util.Map;

/** The Hard Hat and the Rig Boots: a little better than iron, and useful underground. */
public final class Wearables {
    public static ArmorMaterial material() {
        return new ArmorMaterial(Map.of(ArmorItem.Type.HELMET, 3, ArmorItem.Type.BOOTS, 2, ArmorItem.Type.CHESTPLATE, 6, ArmorItem.Type.LEGGINGS, 5, ArmorItem.Type.BODY, 6), 10, SoundEvents.ARMOR_EQUIP_IRON,
                () -> Ingredient.of(Reg.part("ferrotite_ingot")), List.of(new ArmorMaterial.Layer(IronStar.rl("rig"))), .5f, 0);
    }
    /** the Warm Jacket: as good as iron, and no cold gets through */
    public static ArmorMaterial warm() { return new ArmorMaterial(Map.of(ArmorItem.Type.HELMET, 2, ArmorItem.Type.BOOTS, 2, ArmorItem.Type.CHESTPLATE, 6, ArmorItem.Type.LEGGINGS, 5, ArmorItem.Type.BODY, 6), 12, SoundEvents.ARMOR_EQUIP_LEATHER, () -> Ingredient.of(com.daworld.ironstar.Reg3.TARFOAM.get()), List.of(new ArmorMaterial.Layer(IronStar.rl("warm"))), 1, 0); }
    /** full speed on soul sand and honey, and wading through Seep or water almost like walking */
    public static ItemAttributeModifiers boots() {
        var g = EquipmentSlotGroup.FEET; var id = IronStar.rl("rig_boots"); var add = AttributeModifier.Operation.ADD_VALUE;
        return ItemAttributeModifiers.builder().add(Attributes.ARMOR, new AttributeModifier(id, 2, add), g).add(Attributes.ARMOR_TOUGHNESS, new AttributeModifier(id, .5, add), g)
                .add(Attributes.MOVEMENT_EFFICIENCY, new AttributeModifier(id, 1, add), g).add(Attributes.WATER_MOVEMENT_EFFICIENCY, new AttributeModifier(id, .85, add), g).build();
    }

    public static boolean shining(Player p) { return p.isAlive() && !p.isSpectator() && p.getItemBySlot(EquipmentSlot.HEAD).is(Reg.HAT.get()); }
    public static BlockPos spot(Player p) { return BlockPos.containing(p.getEyePosition()); }
    /** keeps a light at the wearer's head wherever it is dark. The light puts itself out, see {@link GlowBlock} */
    public static void tick(PlayerTickEvent.Post e) {
        Player p = e.getEntity(); var l = p.level();
        if (l.isClientSide || (p.tickCount & 3) != 0 || !shining(p)) return;
        BlockPos at = spot(p); BlockState s = l.getBlockState(at), glow = Reg.GLOW.get().defaultBlockState();
        if (s.is(glow.getBlock()) || !s.isAir() || l.getMaxLocalRawBrightness(at) >= 12) return;
        l.setBlock(at, glow, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE); l.scheduleTick(at, glow.getBlock(), GlowBlock.STAY);
    }
}
