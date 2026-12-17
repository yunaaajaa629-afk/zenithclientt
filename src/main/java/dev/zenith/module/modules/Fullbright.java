package dev.zenith.module.modules;

import dev.zenith.module.Category;
import dev.zenith.module.Module;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;

public class Fullbright extends Module {
    public Fullbright() {
        super("Fullbright", "Terang penuh lewat efek night vision (client-side).", Category.VISUALS);
    }

    @Override
    public void onTick() {
        var p = mc().player;
        if (p == null) return;
        if (!p.hasEffect(MobEffects.NIGHT_VISION)) {
            p.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, -1, 0, false, false, false));
        }
    }

    @Override
    public void onDisable() {
        var p = mc().player;
        if (p != null) p.removeEffect(MobEffects.NIGHT_VISION);
    }
}
