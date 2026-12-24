package com.daworld.startouched.power;

import com.daworld.startouched.*;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.*;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.item.*;
import net.minecraft.world.item.component.*;

import java.util.*;

/** The stars on a weapon in the order they went in, and which step each one's singularity had. */
public record Touch(List<Power> stars, boolean awakened, List<Integer> steps) {
    public static final Codec<Touch> CODEC = RecordCodecBuilder.create(i -> i.group(Power.CODEC.listOf().fieldOf("stars").forGetter(Touch::stars), Codec.BOOL.optionalFieldOf("awakened", false).forGetter(Touch::awakened), Codec.INT.listOf().optionalFieldOf("steps", List.of()).forGetter(Touch::steps)).apply(i, Touch::new));
    public static final StreamCodec<RegistryFriendlyByteBuf, Touch> STREAM = StreamCodec.composite(ByteBufCodecs.idMapper(k -> Power.values()[Math.floorMod(k, Power.values().length)], Power::ordinal).apply(ByteBufCodecs.list(64)).cast(), Touch::stars, ByteBufCodecs.BOOL.cast(), Touch::awakened, ByteBufCodecs.VAR_INT.apply(ByteBufCodecs.list(64)).cast(), Touch::steps, Touch::new);
    public Touch { stars = List.copyOf(stars); List<Integer> l = new ArrayList<>(); for (int k = 0; k < stars.size(); k++) l.add(k < steps.size() ? Math.clamp(steps.get(k), 0, Power.Sort.STEPS) : 0); steps = List.copyOf(l); }
    public Touch(List<Power> stars, boolean awakened) { this(stars, awakened, List.of()); }

    public static Touch of(ItemStack s) { return s.isEmpty() ? null : s.get(Reg.TOUCH); }
    public int count() { return stars.size(); }
    public double level(Power p) { int n = 0; for (int k = 0; k < stars.size(); k++) if (stars.get(k) == p) n += 5 + steps.get(k); return n == 0 ? 0 : (awakened ? n + 5 : n) / 5.; }
    /** each kind once, the one that shows first */
    public List<Power> kinds() { List<Power> l = new ArrayList<>(new LinkedHashSet<>(stars)); Power f = look(); l.remove(f); l.addFirst(f); return l; }
    /** the kind that was used most gives the weapon its look; of two the newer one */
    public Power look() { Power best = stars.isEmpty() ? Power.STARDUST : stars.getLast(); double n = level(best); for (int k = stars.size() - 1; k >= 0; k--) if (level(stars.get(k)) > n) { best = stars.get(k); n = level(best); } return best; }

    public static ItemStack add(ItemStack weapon, Power p) { return add(weapon, p, 0); }
    public static ItemStack add(ItemStack weapon, Power p, int step) { ItemStack s = weapon.copyWithCount(1); Touch t = of(s); List<Power> l = new ArrayList<>(t == null ? List.of() : t.stars); l.add(p); List<Integer> n = new ArrayList<>(t == null ? List.of() : t.steps); n.add(step); s.set(Reg.TOUCH, new Touch(l, t != null && t.awakened, n)); return s; }
    public static ItemStack awaken(ItemStack weapon) { ItemStack s = weapon.copyWithCount(1); s.set(Reg.TOUCH, new Touch(of(s).stars, true, of(s).steps)); s.set(DataComponents.UNBREAKABLE, new Unbreakable(false)); return s; }
    public static boolean ready(ItemStack s) { Touch t = of(s); return t != null && !t.awakened && t.count() >= StarTouched.STARS; }

    // ---- which items count as weapons
    public static boolean ranged(ItemStack s) { return s.getItem() instanceof ProjectileWeaponItem; }
    public static boolean fits(ItemStack s) {
        if (s.isEmpty() || s.getMaxStackSize() != 1 || s.is(Reg.NEVER)) return false; if (s.is(Reg.WEAPONS) || ranged(s) || of(s) != null) return true; if (s.is(ItemTags.PICKAXES) || s.is(ItemTags.SHOVELS) || s.is(ItemTags.HOES)) return false;
        return own(s.getAttributeModifiers().modifiers(), Attributes.ATTACK_DAMAGE) >= 3;
    }
    /** what a weapon itself adds to one of its wielder's values */
    static double own(List<ItemAttributeModifiers.Entry> all, net.minecraft.core.Holder<Attribute> a) { double d = 0; for (var e : all) if (e.attribute().equals(a) && e.modifier().operation() == AttributeModifier.Operation.ADD_VALUE && e.slot().test(EquipmentSlot.MAINHAND) && !e.modifier().id().getNamespace().equals(StarTouched.MODID)) d += e.modifier().amount(); return d; }
}
