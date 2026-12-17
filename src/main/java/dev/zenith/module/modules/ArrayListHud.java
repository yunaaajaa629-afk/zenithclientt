package dev.zenith.module.modules;

import dev.zenith.ZenithClient;
import dev.zenith.gui.Theme;
import dev.zenith.module.Category;
import dev.zenith.module.Module;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphicsExtractor;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class ArrayListHud extends Module {
    public ArrayListHud() {
        super("ArrayList", "Daftar modul aktif di kanan atas.", Category.HUD);
        restoreEnabled(true);
    }

    @Override
    public void onRender(GuiGraphicsExtractor g, DeltaTracker delta) {
        var mc = mc();
        List<Module> active = new ArrayList<>();
        for (Module m : ZenithClient.modules.all()) {
            if (m.isEnabled() && m.category != Category.HUD) active.add(m);
        }
        active.sort(Comparator.comparingInt((Module m) -> mc.font.width(m.name)).reversed());

        int screenW = mc.getWindow().getGuiScaledWidth();
        int y = 3;
        for (Module m : active) {
            int w = mc.font.width(m.name);
            int x = screenW - w - 8;
            g.fill(x - 2, y, screenW, y + 11, 0x99101114);
            g.fill(screenW - 2, y, screenW, y + 11, Theme.accent());
            g.text(mc.font, m.name, x + 1, y + 2, Theme.accent(), true);
            y += 11;
        }
    }
}
