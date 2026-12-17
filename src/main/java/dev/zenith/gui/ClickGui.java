package dev.zenith.gui;

import com.mojang.blaze3d.platform.InputConstants;
import dev.zenith.ZenithClient;
import dev.zenith.config.Config;
import dev.zenith.module.Category;
import dev.zenith.module.Module;
import dev.zenith.setting.BoolSetting;
import dev.zenith.setting.ModeSetting;
import dev.zenith.setting.NumberSetting;
import dev.zenith.setting.Setting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;
import java.util.function.DoubleConsumer;

public class ClickGui extends Screen {
    private static final int W = 560, H = 320, SIDE = 130;

    private static final int C_BG = 0xF0101114;
    private static final int C_SIDE = 0xFF16171A;
    private static final int C_CARD = 0xFF1E1F23;
    private static final int C_CARD_HOVER = 0xFF282A2F;
    private static final int C_TEXT = 0xFFE6E6E6;
    private static final int C_DIM = 0xFF8A8D94;
    private static final int C_OFF = 0xFF3A3B40;

    private static Category lastCategory = Category.MOVEMENT;

    private static final class Hit {
        int x, y, w, h;
        Runnable left, right;
        DoubleConsumer drag;
        boolean clipped;

        boolean contains(double mx, double my) {
            return mx >= x && mx < x + w && my >= y && my < y + h;
        }
    }

    private final List<Hit> hits = new ArrayList<>();
    private Category category = lastCategory;
    private Module selected;
    private Module binding;
    private String filter = "";
    private double scroll, maxScroll;
    private Hit dragging;
    private EditBox search;

    private int x0, y0, cx, cy, cw, ch;

    public ClickGui() {
        super(Component.literal("Zenith"));
    }

    @Override
    protected void init() {
        x0 = (this.width - W) / 2;
        y0 = (this.height - H) / 2;
        cx = x0 + SIDE + 10;
        cy = y0 + 36;
        cw = W - SIDE - 20;
        ch = H - 46;

        search = new EditBox(this.font, x0 + W - 176, y0 + 10, 166, 16, Component.literal("Search"));
        search.setHint(Component.literal("Search..."));
        search.setResponder(s -> {
            filter = s.toLowerCase().trim();
            scroll = 0;
        });
        addRenderableWidget(search);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void removed() {
        Config.save(ZenithClient.modules);
    }

    // Kita gambar sendiri latar belakangnya di extractRenderState.
    @Override
    public void extractBackground(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
    }

    private Hit addHit(int x, int y, int w, int h, boolean clipped, Runnable left, Runnable right) {
        Hit hit = new Hit();
        hit.x = x; hit.y = y; hit.w = w; hit.h = h;
        hit.clipped = clipped;
        hit.left = left;
        hit.right = right;
        hits.add(hit);
        return hit;
    }

    private static boolean in(int mx, int my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    private void drawSwitch(GuiGraphicsExtractor g, int x, int y, boolean on) {
        g.fill(x, y, x + 22, y + 10, on ? Theme.accent() : C_OFF);
        int kx = on ? x + 12 : x + 2;
        g.fill(kx, y + 2, kx + 8, y + 8, on ? 0xFF101114 : 0xFFFFFFFF);
    }

    private String keyName(int key) {
        if (key < 0) return "None";
        return InputConstants.Type.KEYSYM.getOrCreate(key).getDisplayName().getString();
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        hits.clear();
        g.fill(0, 0, this.width, this.height, 0x88000000);
        g.fill(x0, y0, x0 + W, y0 + H, C_BG);
        g.fill(x0, y0, x0 + SIDE, y0 + H, C_SIDE);
        g.fill(x0, y0, x0 + W, y0 + 1, Theme.accent());

        drawSidebar(g, mouseX, mouseY);
        drawContent(g, mouseX, mouseY);

        // Widget (kotak pencarian) digambar terakhir, di atas panel.
        super.extractRenderState(g, mouseX, mouseY, delta);
    }

    private void drawSidebar(GuiGraphicsExtractor g, int mx, int my) {
        g.text(this.font, "ZENITH", x0 + 14, y0 + 12, Theme.accent(), true);
        g.text(this.font, "v1.0.0", x0 + 14, y0 + 24, C_DIM, false);

        g.text(this.font, "MODULES", x0 + 14, y0 + 46, C_DIM, false);
        int y = y0 + 58;
        for (Category c : Category.values()) {
            boolean active = c == category && filter.isEmpty();
            boolean hover = in(mx, my, x0 + 6, y, SIDE - 12, 20);
            if (active || hover) g.fill(x0 + 6, y, x0 + SIDE - 6, y + 20, active ? C_CARD : C_CARD_HOVER);
            if (active) g.fill(x0 + 6, y, x0 + 8, y + 20, Theme.accent());
            g.text(this.font, c.label, x0 + 16, y + 6, active ? Theme.accent() : C_TEXT, false);

            final Category target = c;
            addHit(x0 + 6, y, SIDE - 12, 20, false, () -> {
                category = target;
                lastCategory = target;
                selected = null;
                scroll = 0;
                search.setValue("");
            }, null);
            y += 22;
        }

        int by = y0 + H - 64;
        g.text(this.font, "GENERAL", x0 + 14, by, C_DIM, false);
        by += 12;

        boolean h1 = in(mx, my, x0 + 6, by, SIDE - 12, 20);
        if (h1) g.fill(x0 + 6, by, x0 + SIDE - 6, by + 20, C_CARD_HOVER);
        g.text(this.font, "Theme: " + Theme.name(), x0 + 16, by + 6, C_TEXT, false);
        g.fill(x0 + SIDE - 20, by + 6, x0 + SIDE - 12, by + 14, Theme.accent());
        addHit(x0 + 6, by, SIDE - 12, 20, false, Theme::next, null);
        by += 22;

        boolean h2 = in(mx, my, x0 + 6, by, SIDE - 12, 20);
        if (h2) g.fill(x0 + 6, by, x0 + SIDE - 6, by + 20, C_CARD_HOVER);
        g.text(this.font, "Save Config", x0 + 16, by + 6, C_TEXT, false);
        addHit(x0 + 6, by, SIDE - 12, 20, false, () -> Config.save(ZenithClient.modules), null);
    }

    private List<Module> visibleModules() {
        List<Module> out = new ArrayList<>();
        if (filter.isEmpty()) {
            out.addAll(ZenithClient.modules.byCategory(category));
        } else {
            for (Module m : ZenithClient.modules.all()) {
                if (m.name.toLowerCase().contains(filter)) out.add(m);
            }
        }
        return out;
    }

    private void drawContent(GuiGraphicsExtractor g, int mx, int my) {
        String title = filter.isEmpty() ? category.label : "Search";
        g.text(this.font, title, cx, y0 + 14, C_TEXT, true);

        List<Module> list = visibleModules();
        boolean panel = selected != null;
        int listW = panel ? 220 : cw;
        int cols = panel ? 1 : 2;
        int gap = 8;
        int cardW = (listW - gap * (cols - 1)) / cols;
        int cardH = 28;
        int rows = (list.size() + cols - 1) / cols;

        maxScroll = Math.max(0, rows * (cardH + 6) - ch);
        scroll = Math.max(0, Math.min(maxScroll, scroll));

        g.enableScissor(cx, cy, cx + listW, cy + ch);
        for (int i = 0; i < list.size(); i++) {
            Module m = list.get(i);
            int col = i % cols, row = i / cols;
            int x = cx + col * (cardW + gap);
            int y = cy + row * (cardH + 6) - (int) scroll;
            if (y + cardH < cy || y > cy + ch) {
                // tetap daftarkan hit supaya indeks konsisten, tapi di luar area
                continue;
            }
            boolean hover = in(mx, my, x, y, cardW, cardH) && my >= cy && my < cy + ch;
            boolean sel = m == selected;
            g.fill(x, y, x + cardW, y + cardH, hover || sel ? C_CARD_HOVER : C_CARD);
            if (sel) g.fill(x, y, x + 2, y + cardH, Theme.accent());
            g.text(this.font, m.name, x + 10, y + 6, m.isEnabled() ? Theme.accent() : C_TEXT, false);
            g.text(this.font, "Bind: " + keyName(m.getKey()), x + 10, y + 17, C_DIM, false);
            drawSwitch(g, x + cardW - 32, y + 9, m.isEnabled());

            addHit(x, y, cardW, cardH, true, m::toggle, () -> selected = (selected == m ? null : m));
        }
        g.disableScissor();

        if (list.isEmpty()) {
            g.text(this.font, "Tidak ada modul.", cx, cy + 4, C_DIM, false);
        }

        if (panel) drawSettings(g, mx, my, cx + listW + 10, cy, cw - listW - 10, ch);

        if (maxScroll > 0) {
            int trackX = cx + listW + (panel ? 2 : 4);
            int barH = Math.max(16, (int) (ch * (ch / (ch + maxScroll))));
            int barY = cy + (int) ((ch - barH) * (scroll / maxScroll));
            if (!panel) g.fill(trackX, barY, trackX + 2, barY + barH, Theme.accent());
        }
    }

    private void drawSettings(GuiGraphicsExtractor g, int mx, int my, int px, int py, int pw, int ph) {
        Module m = selected;
        g.fill(px, py, px + pw, py + ph, C_CARD);
        g.text(this.font, m.name, px + 10, py + 8, Theme.accent(), true);
        g.text(this.font, this.font.plainSubstrByWidth(m.description, pw - 20), px + 10, py + 20, C_DIM, false);

        int y = py + 38;

        // Keybind
        g.text(this.font, "Keybind", px + 10, y + 5, C_TEXT, false);
        String bindLabel = binding == m ? "..." : keyName(m.getKey());
        int bw = Math.max(40, this.font.width(bindLabel) + 12);
        int bx = px + pw - bw - 10;
        boolean bh = in(mx, my, bx, y, bw, 18);
        g.fill(bx, y, bx + bw, y + 18, bh || binding == m ? C_CARD_HOVER : 0xFF17181B);
        g.text(this.font, bindLabel, bx + (bw - this.font.width(bindLabel)) / 2, y + 5,
                binding == m ? Theme.accent() : C_TEXT, false);
        addHit(bx, y, bw, 18, false, () -> binding = m, () -> m.setKey(-1));
        y += 26;

        for (Setting s : m.settings) {
            if (s instanceof BoolSetting b) {
                g.text(this.font, b.name, px + 10, y + 3, C_TEXT, false);
                drawSwitch(g, px + pw - 32, y, b.get());
                addHit(px + 6, y - 3, pw - 12, 18, false, b::toggle, null);
                y += 22;
            } else if (s instanceof ModeSetting ms) {
                g.text(this.font, ms.name, px + 10, y + 3, C_TEXT, false);
                String label = "< " + ms.get() + " >";
                g.text(this.font, label, px + pw - this.font.width(label) - 10, y + 3, Theme.accent(), false);
                addHit(px + 6, y - 3, pw - 12, 18, false, ms::cycle, null);
                y += 22;
            } else if (s instanceof NumberSetting n) {
                g.text(this.font, n.name, px + 10, y, C_TEXT, false);
                String val = n.display();
                g.text(this.font, val, px + pw - this.font.width(val) - 10, y, Theme.accent(), false);
                int sx = px + 10, sw = pw - 20, sy = y + 14;
                g.fill(sx, sy, sx + sw, sy + 4, C_OFF);
                g.fill(sx, sy, sx + (int) (sw * n.ratio()), sy + 4, Theme.accent());
                int kx = sx + (int) (sw * n.ratio()) - 2;
                g.fill(kx, sy - 2, kx + 4, sy + 6, 0xFFFFFFFF);
                final int fsx = sx, fsw = sw;
                Hit hit = addHit(px + 6, y - 3, pw - 12, 28, false, null, null);
                hit.drag = mouseX -> n.set(n.min + Math.max(0, Math.min(1, (mouseX - fsx) / fsw)) * (n.max - n.min));
                y += 32;
            }
        }
    }

    // ---------------- input ----------------

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        double mx = event.x(), my = event.y();
        int button = event.button();

        if (binding != null) {
            binding = null;
            return true;
        }

        for (int i = hits.size() - 1; i >= 0; i--) {
            Hit h = hits.get(i);
            if (!h.contains(mx, my)) continue;
            if (h.clipped && (my < cy || my >= cy + ch)) continue;

            if (button == 0 && h.drag != null) {
                dragging = h;
                h.drag.accept(mx);
                return true;
            }
            if (button == 0 && h.left != null) {
                h.left.run();
                return true;
            }
            if (button == 1 && h.right != null) {
                h.right.run();
                return true;
            }
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dx, double dy) {
        if (dragging != null && dragging.drag != null) {
            dragging.drag.accept(event.x());
            return true;
        }
        return super.mouseDragged(event, dx, dy);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        dragging = null;
        return super.mouseReleased(event);
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double scrollX, double scrollY) {
        scroll = Math.max(0, Math.min(maxScroll, scroll - scrollY * 20));
        return true;
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (binding != null) {
            int key = event.key();
            if (key == GLFW.GLFW_KEY_ESCAPE) {
                // batal
            } else if (key == GLFW.GLFW_KEY_DELETE || key == GLFW.GLFW_KEY_BACKSPACE) {
                binding.setKey(-1);
            } else {
                binding.setKey(key);
            }
            binding = null;
            return true;
        }
        return super.keyPressed(event);
    }
}
