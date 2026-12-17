package dev.zenith.module.modules;

import dev.zenith.module.Category;
import dev.zenith.module.Module;
import dev.zenith.setting.NumberSetting;
import net.minecraft.client.gui.screens.DeathScreen;

public class AutoRespawn extends Module {
    private final NumberSetting delay = add(new NumberSetting("Delay (tick)", 5, 0, 40, 1));
    private int ticks;

    public AutoRespawn() {
        super("AutoRespawn", "Respawn otomatis saat mati.", Category.MISC);
    }

    @Override
    public void onTick() {
        var mc = mc();
        if (mc.player != null && mc.screen instanceof DeathScreen) {
            if (++ticks >= delay.getInt()) {
                mc.player.respawn();
                ticks = 0;
            }
        } else {
            ticks = 0;
        }
    }
}
