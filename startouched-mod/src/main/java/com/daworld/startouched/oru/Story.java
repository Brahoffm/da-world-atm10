package com.daworld.startouched.oru;

import com.daworld.startouched.*;
import com.daworld.startouched.power.Touch;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.*;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.ItemHandlerHelper;

import java.util.*;

/** How far one player has come: what the ship's keeper asks of them next, and the way back from the ship. */
public final class Story {
    public static final int KILLS = 20, FIRST = 1, FIGHT = 2, THREE = 3, FIVE = 4, AWAKEN = 5, DONE = 6;
    public static final Codec<Story> CODEC = RecordCodecBuilder.create(i -> i.group(Codec.INT.optionalFieldOf("step", 0).forGetter(s -> s.step), Codec.INT.optionalFieldOf("kills", 0).forGetter(s -> s.kills), Codec.INT.optionalFieldOf("best", 0).forGetter(s -> s.best), Codec.BOOL.optionalFieldOf("awakened", false).forGetter(s -> s.awakened),
            GlobalPos.CODEC.optionalFieldOf("ship").forGetter(s -> Optional.ofNullable(s.ship)), GlobalPos.CODEC.optionalFieldOf("from").forGetter(s -> Optional.ofNullable(s.from))).apply(i, (a, b, c, d, e, f) -> { Story s = new Story(); s.step = a; s.kills = b; s.best = c; s.awakened = d; s.ship = e.orElse(null); s.from = f.orElse(null); return s; }));
    public int step, kills, best; public boolean awakened;
    /** the forge of the ship this player is on, and where they came from; null when they are not on one */
    public GlobalPos ship, from;
    public static Story of(Player p) { return p.getData(Reg.STORY); }

    /** a finished weapon reached them */
    public void touched(ServerPlayer p, Touch t) { if (t == null) return; best = Math.max(best, t.count()); awakened |= t.awakened(); if (best >= 1) StarTouched.award(p, "first_star"); if (best >= 3) StarTouched.award(p, "three_stars"); if (best >= StarTouched.STARS) StarTouched.award(p, "five_stars"); if (awakened) StarTouched.award(p, "awakened"); }
    public void kill(ServerPlayer p) { if (step == FIGHT && kills < KILLS && ++kills == KILLS) { p.displayClientMessage(StarTouched.tr("story.fought").withColor(0xB79AE0), true); p.playNotifySound(SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 1, .7f); } }
    boolean met() { return switch (step) { case FIRST -> best >= 1; case FIGHT -> kills >= KILLS; case THREE -> best >= 3; case FIVE -> best >= StarTouched.STARS; case AWAKEN -> awakened; default -> false; }; }
    /** goes on by one step if what was asked is done, and gives the reward. True if it did */
    boolean advance(ServerPlayer p) {
        if (step == 0) { step = FIRST; StarTouched.award(p, "met"); return false; } if (!met()) return false;
        for (ItemStack s : reward(step)) ItemHandlerHelper.giveItemToPlayer(p, s); step++; kills = 0; return true;
    }
    public static List<ItemStack> reward(int step) { return switch (step) { case FIRST -> List.of(item("starwrought:void_matter", 8)); case FIGHT -> List.of(item("starwrought:void_crystal", 4)); case THREE -> List.of(item("starwrought:rift_essence", 1)); case FIVE -> List.of(item("starwrought:rift_essence", 2)); case AWAKEN -> List.of(new ItemStack(Reg.FORGE.get())); default -> List.of(); }; }
    private static ItemStack item(String id, int n) { return new ItemStack(BuiltInRegistries.ITEM.get(ResourceLocation.parse(id)), n); }
}
