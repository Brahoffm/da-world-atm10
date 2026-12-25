package com.daworld.hollowvoid.merchant;

import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.DyedItemColor;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.network.PacketDistributor;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.Random;

/**
 * His window's server side: what it shows (state) and what happens when a player hands in his request, buys a ware or
 * places a skill point. The rules are dw_hollow_merchant.js's; player data keys are the same (see KubeData).
 */
public final class MerchantShop {
    static final Random RND = new Random();

    // ---------- messages ----------
    static void run(MinecraftServer s, String cmd) {
        s.getCommands().performPrefixedCommand(s.createCommandSourceStack().withSuppressedOutput(), cmd);
    }
    static void announce(MinecraftServer s, String text) {
        s.getPlayerList().broadcastSystemMessage(Component.literal("[The Hollow Merchant] ").withStyle(ChatFormatting.DARK_PURPLE)
                .append(Component.literal(text).withStyle(ChatFormatting.LIGHT_PURPLE)), false);
    }
    static void say(ServerPlayer p, String text) {
        p.sendSystemMessage(Component.literal("[The Hollow Merchant] ").withStyle(ChatFormatting.DARK_PURPLE)
                .append(Component.literal(text).withStyle(ChatFormatting.LIGHT_PURPLE, ChatFormatting.ITALIC)));
    }
    static void tell(ServerPlayer p, String text, ChatFormatting c) { p.sendSystemMessage(Component.literal(text).withStyle(c)); }
    static void sound(ServerPlayer p, SoundEvent e) { p.playNotifySound(e, SoundSource.PLAYERS, 1f, 1f); }
    static String json(String text, String color, boolean italic) {
        return "{\"text\":\"" + text.replace("\\", "\\\\").replace("\"", "\\\"") + "\",\"color\":\"" + color + "\",\"italic\":" + italic + "}";
    }
    static String snbt(String s) { return "\"" + s.replace("\\", "\\\\").replace("\"", "\\\"") + "\""; }

    // ---------- inventory ----------
    static Item item(String id) {
        ResourceLocation rl = ResourceLocation.tryParse(id);
        return rl == null ? Items.AIR : BuiltInRegistries.ITEM.get(rl);
    }
    public static int countHeld(ServerPlayer p, String id) {
        Item it = item(id); if (it == Items.AIR) return 0;
        int n = 0;
        for (ItemStack s : p.getInventory().items) if (s.is(it)) n += s.getCount();
        for (ItemStack s : p.getInventory().offhand) if (s.is(it)) n += s.getCount();
        return n;
    }
    static void takeHeld(ServerPlayer p, String id, int n) {
        Item it = item(id);
        var inv = p.getInventory();
        for (int i = 0; i < inv.getContainerSize() && n > 0; i++) {
            ItemStack s = inv.getItem(i);
            if (s.is(it)) { int k = Math.min(n, s.getCount()); s.shrink(k); n -= k; }
        }
        inv.setChanged();
    }

    // ---------- rules ----------
    public static int sigils(ServerPlayer p) { return KubeData.player(p).getInt("dw_sigils"); }
    static void addSigils(ServerPlayer p, int n) { KubeData.player(p).putInt("dw_sigils", sigils(p) + n); }

    public static boolean nearMerchant(ServerPlayer p) {
        HollowMerchant m = MerchantVisits.merchant(p.server);
        return m != null && p.level().dimension() == Level.OVERWORLD && p.distanceTo(m) <= MerchantData.SHOP_RANGE;
    }

    /** hands in today's request; null when it worked, else why not */
    public static String handIn(ServerPlayer p) {
        MinecraftServer s = p.server;
        int day = MerchantVisits.visitDay(s);
        var r = MerchantData.requestFor(day);
        var tier = MerchantData.TIERS.get(r.tier());
        CompoundTag pd = KubeData.player(p);
        if (!MerchantVisits.here(s) || !nearMerchant(p)) return "You must stand near me to trade.";
        if (pd.getInt("dw_hollow_done") == day + 1) return "You have already given me something this visit.";
        if (countHeld(p, r.req().id()) < r.req().count()) return "Bring me " + r.req().count() + " " + r.req().name() + ".";
        takeHeld(p, r.req().id(), r.req().count());
        pd.putInt("dw_hollow_done", day + 1);
        addSigils(p, tier.sigils());
        pd.putInt("dw_hollow_points", pd.getInt("dw_hollow_points") + 1);
        String date = LocalDate.now().format(DateTimeFormatter.ofPattern("EEE MMM dd yyyy", Locale.US));
        run(s, "give " + p.getGameProfile().getName() + " dwquests:hollow_mark[minecraft:lore=[" + snbt(json("Visit of " + date, "gray", false)) + ","
                + snbt(json("Gave: " + r.req().count() + " " + r.req().name(), "dark_purple", false)) + "]]");
        sound(p, SoundEvents.RESPAWN_ANCHOR_CHARGE);
        tell(p, "+" + tier.sigils() + " Hollow Sigil" + (tier.sigils() > 1 ? "s" : "") + " (" + sigils(p) + " total) and a Hollow Mark.", ChatFormatting.GOLD);
        return null;
    }

    /** places one of his skill points; null when it worked */
    public static String placePoint(ServerPlayer p, String tree) {
        CompoundTag pd = KubeData.player(p);
        int n = pd.getInt("dw_hollow_points");
        if (n <= 0) return "You have no gift of mine left to place.";
        if (!MerchantData.TREES.contains(tree)) return "There is no such path.";
        run(p.server, "puffish_skills points add " + p.getGameProfile().getName() + " skilltrees:" + tree + " 1");
        pd.putInt("dw_hollow_points", n - 1);
        sound(p, SoundEvents.PLAYER_LEVELUP);
        tell(p, "A skill point settles into " + cap(tree) + ".", ChatFormatting.AQUA);
        return null;
    }

    static MerchantData.Ware ware(ServerPlayer p, String id) {
        for (var w : MerchantData.SHOP) if (w.id().equals(id)) return MerchantData.offer(w, KubeData.player(p).getInt("dw_voidrend_bought"));
        return null;
    }

    /** buys a ware; null when it worked */
    public static String buy(ServerPlayer p, String id) {
        MinecraftServer s = p.server;
        var w = ware(p, id);
        if (w == null) return "I have no such thing.";
        if (!MerchantVisits.here(s) || !nearMerchant(p)) return "You must stand near me to trade.";
        if (sigils(p) < w.cost()) return "You need " + w.cost() + " sigils. You hold " + sigils(p) + ".";
        CompoundTag pd = KubeData.player(p);
        String n = p.getGameProfile().getName();
        switch (id) {
            case "room" -> {
                int have = pd.getInt("dw_room");
                if (have >= 3) return "You already have all the room the dark can give.";
                if (have > 0) run(s, "ftbranks remove " + n + " dw_room_" + have);
                run(s, "ftbranks add " + n + " dw_room_" + (have + 1));
                pd.putInt("dw_room", have + 1);
            }
            case "title" -> {
                if (pd.getBoolean("dw_title")) return "You are already Hollow-Touched.";
                run(s, "ftbranks add " + n + " hollow_touched");
                pd.putBoolean("dw_title", true);
            }
            case "veil" -> run(s, "give " + n + " minecraft:leather_helmet[minecraft:dyed_color={rgb:1446436,show_in_tooltip:false},minecraft:unbreakable={show_in_tooltip:false},"
                    + "minecraft:custom_name=" + snbt(json("Veil of the Hollow", "dark_purple", false)) + "," + loreOf("veil") + "]");
            case "pearl" -> run(s, "give " + n + " gateways:gate_pearl[gateways:gateway=\"dwquests:hollow_gate\"]");
            case "seal" -> run(s, "give " + n + " dwquests:hollow_seal");
            case "blade" -> run(s, "give " + n + " dwquests:emptiness[minecraft:unbreakable={}," + loreOf("blade") + "]");
            case "mantle" -> {
                if (pd.getBoolean("dw_mantle")) return "The dark already clings to you.";
                pd.putBoolean("dw_mantle", true);
                pd.putBoolean("dw_mantle_on", true);
                announce(s, n + " has taken up the Void Mantle.");
                tell(p, "The Void Mantle is yours. Show or hide it with /hollow mantle or in the Event Horizon Menu.", ChatFormatting.LIGHT_PURPLE);
            }
            case "voidrend" -> {
                run(s, "give " + n + " minecraft:enchanted_book[minecraft:stored_enchantments={levels:{\"dwquests:voidrend\":" + w.level() + "}}," + loreOf("voidrend") + "]");
                pd.putInt("dw_voidrend_bought", Math.max(pd.getInt("dw_voidrend_bought"), w.level()));
                tell(p, "Voidrend " + MerchantData.VR_NUM[w.level() - 1] + " is yours. Put it on a sword at an anvil.", ChatFormatting.LIGHT_PURPLE);
            }
            case "hourglass" -> run(s, "give " + n + " tiab:time_in_a_bottle[minecraft:custom_name=" + snbt(json("Hourglass of the Unmade", "gold", false)) + "," + loreOf("hourglass") + "]");
            default -> { return "I have no such thing."; }
        }
        addSigils(p, -w.cost());
        sound(p, SoundEvents.ENDERMAN_TELEPORT);
        return null;
    }
    static String loreOf(String id) { return "minecraft:lore=[" + snbt(json(MerchantData.QUOTE.get(id), "dark_purple", true)) + "]"; }
    static String cap(String s) { return Character.toUpperCase(s.charAt(0)) + s.substring(1); }

    // ---------- the window ----------
    /** right-click: bow and open his window */
    public static void talk(ServerPlayer p, HollowMerchant m) {
        MinecraftServer s = p.server;
        String id = KubeData.server(s).getString("dw_hollow_uuid");
        if (!MerchantVisits.here(s) || !m.getStringUUID().equals(id)) {            // a stray copy
            m.depart();
            say(p, "I am not here. Not today.");
            return;
        }
        m.bow();
        show(p, "open", MerchantData.GREETINGS.get(RND.nextInt(MerchantData.GREETINGS.size())));
    }

    public static void act(ServerPlayer p, String action, String arg) {
        if (!MerchantVisits.here(p.server)) { show(p, "error", "I am not here. Not today."); return; }
        switch (action) {
            case "offer" -> {
                String err = handIn(p);
                if (err != null) { sound(p, SoundEvents.VILLAGER_NO); show(p, "error", err); }
                else show(p, "offered", MerchantData.LINES.get(RND.nextInt(MerchantData.LINES.size())));
            }
            case "buy" -> {
                String err = buy(p, arg);
                if (err != null) { sound(p, SoundEvents.VILLAGER_NO); show(p, "error", err); }
                else show(p, "bought:" + arg, "A fair exchange.");
            }
            case "tree" -> {
                String err = placePoint(p, arg);
                if (err != null) show(p, "error", err);
                else show(p, "tree:" + arg, MerchantData.TREE_LINE.get(arg));
            }
            default -> show(p, "open", "");
        }
    }

    public static void show(ServerPlayer p, String event, String line) {
        PacketDistributor.sendToPlayer(p, new MerchantNet.Show(state(p, event, line)));
    }

    static CompoundTag icon(ServerPlayer p, ItemStack st) {
        return st.isEmpty() ? new CompoundTag() : (CompoundTag) st.save(p.registryAccess());
    }
    static ItemStack stack(String id, Item fallback, int count) {
        Item it = item(id);
        return new ItemStack(it == Items.AIR ? fallback : it, Math.max(1, Math.min(99, count)));
    }
    public static ItemStack wareIcon(String id) {
        return switch (id) {
            case "veil" -> { ItemStack s = new ItemStack(Items.LEATHER_HELMET); s.set(DataComponents.DYED_COLOR, new DyedItemColor(1446436, false)); yield s; }
            case "room" -> new ItemStack(Items.FILLED_MAP);
            case "pearl" -> stack("gateways:gate_pearl", Items.ENDER_PEARL, 1);
            case "title" -> new ItemStack(Items.NAME_TAG);
            case "seal" -> stack("dwquests:hollow_seal", Items.AMETHYST_SHARD, 1);
            case "blade" -> stack("dwquests:emptiness", Items.NETHERITE_SWORD, 1);
            case "hourglass" -> stack("tiab:time_in_a_bottle", Items.CLOCK, 1);
            case "mantle" -> { ItemStack s = new ItemStack(Items.ECHO_SHARD); s.set(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true); yield s; }
            case "voidrend" -> { ItemStack s = new ItemStack(Items.BOOK); s.set(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true); yield s; }
            default -> new ItemStack(Items.BARRIER);
        };
    }
    static ListTag strings(String... lines) { ListTag l = new ListTag(); for (String s : lines) l.add(StringTag.valueOf(s)); return l; }

    /** everything his window shows; event tells the client what just happened, line is what he says */
    public static CompoundTag state(ServerPlayer p, String event, String line) {
        MinecraftServer s = p.server;
        CompoundTag pd = KubeData.player(p), t = new CompoundTag();
        int day = MerchantVisits.visitDay(s);
        var r = MerchantData.requestFor(day);
        var tier = MerchantData.TIERS.get(r.tier());
        int sig = sigils(p);
        t.putString("event", event);
        t.putString("say", line == null ? "" : line);
        t.putInt("sigils", sig);
        t.putInt("points", pd.getInt("dw_hollow_points"));
        t.putBoolean("done", pd.getInt("dw_hollow_done") == day + 1);
        t.putInt("held", countHeld(p, r.req().id()));
        t.putInt("need", r.req().count());
        t.putString("reqName", r.req().name());
        t.putString("tier", tier.name());
        t.putInt("reward", tier.sigils());
        t.put("reqIcon", icon(p, stack(r.req().id(), Items.BARRIER, r.req().count())));
        t.putString("hub", MerchantData.HUBS[MerchantData.hubIndex(day)]);
        t.putString("next", MerchantData.isVisitDay(day + 1) ? "tomorrow" : "in 2 days");
        t.put("lore", strings("Before the first block was placed,", "there was only the Hollow.", "",
                "He trades for what others make,", "because he has never made anything.", "",
                "\"" + MerchantData.LINES.get(RND.nextInt(MerchantData.LINES.size())) + "\""));
        HollowMerchant m = MerchantVisits.merchant(s);
        t.putInt("entity", m == null ? -1 : m.getId());
        ListTag wares = new ListTag();
        int room = pd.getInt("dw_room");
        for (var w0 : MerchantData.SHOP) {
            var w = MerchantData.offer(w0, pd.getInt("dw_voidrend_bought"));
            CompoundTag c = new CompoundTag();
            String status; boolean ok = false, owned = false;
            if (w.id().equals("room") && room >= 3) { status = "You have all the room the dark can give."; owned = true; }
            else if (w.id().equals("title") && pd.getBoolean("dw_title")) { status = "You are already Hollow-Touched."; owned = true; }
            else if (w.id().equals("mantle") && pd.getBoolean("dw_mantle")) { status = "It is yours. /hollow mantle shows or hides it."; owned = true; }
            else if (sig >= w.cost()) { status = "Hold to trade."; ok = true; }
            else status = "You hold " + sig + " - you need " + (w.cost() - sig) + " more.";
            c.putString("id", w.id());
            c.putString("name", w.name());
            c.putInt("cost", w.cost());
            c.putBoolean("ok", ok);
            c.putBoolean("owned", owned);
            c.putString("status", status);
            ListTag desc = strings(w.desc() + (w.id().equals("room") ? " (owned " + room + "/3)" : ""));
            if (w.id().equals("voidrend")) {
                for (String d : MerchantData.VR_DESC) desc.add(StringTag.valueOf(d));
                desc.add(StringTag.valueOf(w.level() < 3 ? "Buy I, II, then III. Each book goes on any sword." : "III is the deepest. Buy more for other swords."));
            }
            c.put("desc", desc);
            c.putString("quote", MerchantData.QUOTE.get(w.id()));
            c.put("icon", icon(p, wareIcon(w.id())));
            wares.add(c);
        }
        t.put("wares", wares);
        return t;
    }
}
