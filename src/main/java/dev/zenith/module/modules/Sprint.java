package dev.zenith.module.modules;

import dev.zenith.module.Category;
import dev.zenith.module.Module;
import net.minecraft.client.Minecraft;

public class Sprint extends Module {
    public Sprint() {
        super("Sprint", "Otomatis sprint saat berjalan maju.", Category.MOVEMENT);
    }

    @Override
    public void onTick() {
        Minecraft mc = mc();
        var p = mc.player;
        if (p == null) return;
        if (mc.options.keyUp.isDown()
                && !p.isShiftKeyDown()
                && !p.isUsingItem()
                && !p.horizontalCollision
                && p.getFoodData().getFoodLevel() > 6) {
            p.setSprinting(true);
        }
    }
}
