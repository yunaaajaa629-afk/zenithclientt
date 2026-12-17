package dev.zenith;

import com.mojang.blaze3d.platform.InputConstants;
import dev.zenith.config.Config;
import dev.zenith.gui.ClickGui;
import dev.zenith.module.ModuleManager;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;

public class ZenithClient implements ClientModInitializer {
    public static final String MOD_ID = "zenith";
    public static ModuleManager modules;
    private static KeyMapping openGui;

    @Override
    public void onInitializeClient() {
        modules = new ModuleManager();
        modules.init();
        Config.load(modules);

        KeyMapping.Category category =
                KeyMapping.Category.register(Identifier.fromNamespaceAndPath(MOD_ID, "main"));
        openGui = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.zenith.open_gui", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, category));

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (openGui.consumeClick()) {
                if (mc.screen == null) mc.setScreen(new ClickGui());
            }
            modules.tick();
        });

        HudElementRegistry.attachElementAfter(
                VanillaHudElements.CHAT,
                Identifier.fromNamespaceAndPath(MOD_ID, "hud"),
                (graphics, delta) -> modules.render(graphics, delta));

        ClientLifecycleEvents.CLIENT_STOPPING.register(mc -> Config.save(modules));
    }
}
