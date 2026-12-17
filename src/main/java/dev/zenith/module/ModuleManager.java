package dev.zenith.module;

import com.mojang.blaze3d.platform.InputConstants;
import dev.zenith.module.modules.*;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class ModuleManager {
    private final List<Module> modules = new ArrayList<>();
    private final Map<Module, Boolean> wasDown = new HashMap<>();

    public void init() {
        // Tambah modul baru di sini.
        modules.add(new Sprint());
        modules.add(new Fullbright());
        modules.add(new AutoRespawn());
        modules.add(new Watermark());
        modules.add(new Coordinates());
        modules.add(new ArrayListHud());
    }

    public List<Module> all() { return modules; }

    public List<Module> byCategory(Category category) {
        List<Module> out = new ArrayList<>();
        for (Module m : modules) if (m.category == category) out.add(m);
        return out;
    }

    public void tick() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;

        for (Module m : modules) {
            if (m.isEnabled()) m.onTick();

            int key = m.getKey();
            if (key < 0 || mc.screen != null) {
                wasDown.put(m, false);
                continue;
            }
            boolean down = InputConstants.isKeyDown(mc.getWindow(), key);
            if (down && !wasDown.getOrDefault(m, false)) m.toggle();
            wasDown.put(m, down);
        }
    }

    public void render(GuiGraphicsExtractor g, DeltaTracker delta) {
        for (Module m : modules) if (m.isEnabled()) m.onRender(g, delta);
    }
}
