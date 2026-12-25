package com.daworld.hollowvoid.client.menu;

import net.minecraft.Util;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.ConfirmLinkScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.ArrayList;
import java.util.List;

import static com.daworld.hollowvoid.client.menu.DwGui.*;

/**
 * What's new: the player pack's GitHub release notes, newest first, with this player's version marked and a
 * Download button. Opens from the title screen notice, the Event Horizon Menu and the Esc menu.
 */
public class UpdatesScreen extends Screen {
    static final int W = 320, H = 220;
    final Screen parent;
    final Buttons buttons = new Buttons();
    final long opened = Util.getMillis();
    float scroll;
    int x0, y0, contentH;

    /** a laid-out line: text, colour, indent */
    record Row(FormattedCharSequence text, int col, int x, boolean rule) {}

    public UpdatesScreen(Screen parent) { super(Component.literal("What's new")); this.parent = parent; }

    @Override protected void init() { x0 = (width - W) / 2; y0 = (height - H) / 2; }
    @Override public void onClose() { minecraft.setScreen(parent); }
    @Override public boolean isPauseScreen() { return parent == null || parent.isPauseScreen(); }

    List<Row> rows() {
        List<Row> out = new ArrayList<>();
        int w = W - 30;
        for (PackUpdates.Release r : PackUpdates.releases()) {
            boolean newer = PackUpdates.compare(r.tag(), PackUpdates.installed()) > 0, mine = PackUpdates.compare(r.tag(), PackUpdates.installed()) == 0;
            int titleCol = newer ? GOLD_L : mine ? GREEN : ICEL;
            for (FormattedCharSequence part : font().split(Component.literal(r.name()), w)) out.add(new Row(part, titleCol, 0, false));
            String sub = r.date() + (mine ? "  -  you have this" : newer ? "  -  NEW" : "");
            out.add(new Row(Component.literal(sub).getVisualOrderText(), mine ? GREEN : newer ? GOLD : DIM, 4, false));
            for (String l : r.lines()) {
                boolean head = l.startsWith("#");
                String s = head ? l.substring(1) : l;
                int indent = s.startsWith("- ") ? 8 : 4;
                for (FormattedCharSequence part : font().split(Component.literal(s), w - indent))
                    out.add(new Row(part, head ? PINK : newer ? WHITE : GRAY, indent, false));
                if (s.isEmpty()) out.add(new Row(FormattedCharSequence.EMPTY, 0, 0, false));
            }
            out.add(new Row(FormattedCharSequence.EMPTY, 0, 0, true));
        }
        return out;
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float pt) {
        renderBackground(g, mx, my, pt);
        float t = (Util.getMillis() - opened) / 50f;
        int x = x0, y = y0;
        window(g, x, y, x + W, y + H, t);
        text(g, "What's new", x + 8, y + 8, ICEL);
        String ver = "Your pack: v" + PackUpdates.installed();
        text(g, ver, x + W - 8 - tw(ver), y + 8, PackUpdates.outdated() ? RED : GREEN);
        g.fill(x + 4, y + 20, x + W - 4, y + 21, GOLD_D);
        // the status strip
        String status; int sc;
        if (PackUpdates.outdated()) { int n = PackUpdates.behind(); status = "Update available: v" + PackUpdates.latest() + "  (" + n + " release" + (n == 1 ? "" : "s") + " behind)"; sc = GOLD_L; }
        else if (PackUpdates.latest() == null) { status = PackUpdates.checked ? "Couldn't reach GitHub. Check again later." : "Checking GitHub..."; sc = DIM; }
        else { status = "You're up to date." + (PackUpdates.offline ? " (saved list; GitHub is offline)" : ""); sc = GREEN; }
        panel(g, x + 8, y + 25, x + W - 8, y + 39, PackUpdates.outdated() ? 0xE6302008 : 0xE60E162E, PackUpdates.outdated() ? GOLD : NAVY3);
        text(g, status, x + 12, y + 28, sc);
        // the log
        int lx0 = x + 8, ly0 = y + 43, lx1 = x + W - 8, ly1 = y + H - 30;
        panel(g, lx0, ly0, lx1, ly1, 0xE60A1024, NAVY3);
        List<Row> rows = rows();
        contentH = rows.size() * 10 + 6;
        float max = Math.max(0, contentH - (ly1 - ly0));
        scroll = Mth.clamp(scroll, 0, max);
        g.enableScissor(lx0 + 1, ly0 + 1, lx1 - 1, ly1 - 1);
        int ry = ly0 + 4 - Math.round(scroll);
        for (Row r : rows) {
            if (ry > ly0 - 10 && ry < ly1) {
                if (r.rule()) g.fill(lx0 + 6, ry + 4, lx1 - 6, ry + 5, NAVY3);
                else g.drawString(font(), r.text(), lx0 + 4 + r.x(), ry, r.col(), true);
            }
            ry += 10;
        }
        if (rows.isEmpty()) text(g, PackUpdates.checked ? "No releases to show." : "Loading...", lx0 + 6, ly0 + 6, DIM);
        g.disableScissor();
        if (max > 0) {                                                    // the scrollbar
            int track = ly1 - ly0 - 4, bar = Math.max(12, Math.round(track * (ly1 - ly0) / (float) contentH)), by = ly0 + 2 + Math.round((track - bar) * scroll / max);
            g.fill(lx1 - 4, ly0 + 2, lx1 - 2, ly1 - 2, 0xFF141C34);
            g.fill(lx1 - 4, by, lx1 - 2, by + bar, GOLD);
        }
        buttons.clear();
        buttons.add(x + 8, y + H - 25, 110, 18, PackUpdates.outdated() ? "Get the update" : "Player Pack", new ItemStack(Items.FILLED_MAP),
                PackUpdates.outdated() ? Kind.GOLD : Kind.NAVY, () -> ConfirmLinkScreen.confirmLinkNow(this, PackUpdates.downloadUrl()));
        buttons.add(x + W - 66, y + H - 25, 58, 18, "Back", null, Kind.RED, this::onClose);
        buttons.render(g, mx, my);
        if (PackUpdates.outdated()) flat(g, "Then rerun the installer", x + 124, y + H - 20, DIM);
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double dx, double dy) { scroll -= (float) dy * 20; return true; }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (button == 0 && buttons.click(mx, my)) return true;
        return super.mouseClicked(mx, my, button);
    }
}
