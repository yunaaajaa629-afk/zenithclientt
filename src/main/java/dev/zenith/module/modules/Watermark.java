package dev.zenith.module.modules;

import dev.zenith.gui.Theme;
import dev.zenith.module.Category;
import dev.zenith.module.Module;
import dev.zenith.setting.BoolSetting;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphicsExtractor;

public class Watermark extends Module {
    private final BoolSetting showUser = add(new BoolSetting("Show Username", true));

    public Watermark() {
        super("Watermark", "Tampilkan nama client di pojok kiri atas.", Category.HUD);
        restoreEnabled(true);
    }

    @Override
    public void onRender(GuiGraphicsExtractor g, DeltaTracker delta) {
        var mc = mc();
        String text = "Zenith";
        if (showUser.get()) text += " | " + mc.getUser().getName();
        int w = mc.font.width(text);
        g.fill(3, 3, 3 + w + 8, 16, 0xAA101114);
        g.fill(3, 3, 5, 16, Theme.accent());
        g.text(mc.font, text, 9, 6, 0xFFFFFFFF, true);
    }
}
