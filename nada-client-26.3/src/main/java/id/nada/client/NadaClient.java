package id.nada.client;

import com.mojang.blaze3d.platform.InputConstants;
import id.nada.client.module.Module;
import id.nada.client.module.MusicModule;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;

import java.util.List;

public class NadaClient implements ClientModInitializer {
    public static final MusicModule MUSIC = new MusicModule();
    public static final List<Module> MODULES = List.of(MUSIC);

    @Override
    public void onInitializeClient() {
        KeyMapping.Category category = KeyMapping.Category.register(id("main"));
        KeyMapping menu = key("menu", InputConstants.KEY_RSHIFT, category);
        KeyMapping toggle = key("toggle", InputConstants.KEY_K, category);
        KeyMapping next = key("next", InputConstants.KEY_N, category);

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (menu.consumeClick()) client.gui.setScreen(new MenuScreen());
            while (toggle.consumeClick()) if (MUSIC.enabled()) MUSIC.player.toggle();
            while (next.consumeClick()) if (MUSIC.enabled()) MUSIC.player.skip(1);
            for (Module m : MODULES) if (m.enabled()) m.tick(client);
        });

        HudElementRegistry.attachElementBefore(VanillaHudElements.CHAT, id("hud"), (graphics, tracker) -> {
            Minecraft client = Minecraft.getInstance();
            for (Module m : MODULES) if (m.enabled()) m.hud(graphics, client);
        });
    }

    private static KeyMapping key(String name, int code, KeyMapping.Category category) {
        return KeyMappingHelper.registerKeyMapping(
                new KeyMapping("key.nada." + name, InputConstants.Type.KEYBOARD, code, category));
    }

    private static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath("nada", path);
    }
}
