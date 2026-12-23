package com.daworld.ironstar.item;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** opens the scanner's map; the scanning itself is done by the server, see world/Scans */
public class ScannerItem extends Item {
    /** chunks each way */
    public final int reach;
    public ScannerItem(Properties p, int reach) { super(p); this.reach = reach; }
    /** the Survey Scanner */
    public boolean wide() { return reach > 2; }
    @Override public InteractionResultHolder<ItemStack> use(Level l, Player p, InteractionHand h) {
        if (l.isClientSide) com.daworld.ironstar.client.ScannerScreen.open(this);
        return InteractionResultHolder.sidedSuccess(p.getItemInHand(h), l.isClientSide);
    }
}
