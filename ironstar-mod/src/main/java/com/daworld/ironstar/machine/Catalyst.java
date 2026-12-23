package com.daworld.ironstar.machine;

import com.daworld.ironstar.IronStar;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.registries.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.*;
import net.neoforged.neoforge.registries.datamaps.DataMapType;

import java.util.*;

/**
 * Something rare that is fed to a giant so that it finds things it never would alone. Which items do this, and what they bring up, is in data/ironstar/data_maps/item/catalyst.json:
 * for each item a list under "any" and one under the name of each giant. "each" is how many of that thing one catalyst brings up on average.
 */
public record Catalyst(Map<String, List<Find>> finds) {
    /** working ticks one of them lasts: ten minutes, whatever it is */
    public static final int LASTS = 12_000;
    /** how often in that time it may find something */
    public static final int ROLLS = 20;
    public record Find(ResourceLocation id, float each) {
        static final Codec<Find> CODEC = RecordCodecBuilder.create(i -> i.group(ResourceLocation.CODEC.fieldOf("item").forGetter(Find::id), Codec.floatRange(0, 64).fieldOf("each").forGetter(Find::each)).apply(i, Find::new));
        /** nothing when the mod it belongs to isn't there */
        public Item item() { return BuiltInRegistries.ITEM.getOptional(id).orElse(Items.AIR); }
    }
    public static final Codec<Catalyst> CODEC = Codec.unboundedMap(Codec.STRING, Find.CODEC.listOf()).xmap(Catalyst::new, Catalyst::finds);
    public static final DataMapType<Item, Catalyst> TYPE = DataMapType.builder(IronStar.rl("catalyst"), Registries.ITEM, CODEC).synced(CODEC, false).build();
    public static Catalyst of(ItemStack s) { return s.isEmpty() ? null : s.getItemHolder().getData(TYPE); }
    /** what it can bring up in this giant */
    public List<Find> in(String giant) { List<Find> l = new ArrayList<>(finds.getOrDefault("any", List.of())); l.addAll(finds.getOrDefault(giant, List.of())); l.removeIf(f -> f.item() == Items.AIR); return l; }

    /** its place in a giant's window, always the last one */
    public static final class Place extends MachineSlot { public final GiantBE be; public Place(AbstractContainerMenu m, GiantBE be, int x, int y) { super(m, be.cata, 0, x, y); this.be = be; } }
}
