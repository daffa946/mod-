package id.nada.client;

import id.nada.client.module.Module;
import id.nada.client.module.MusicModule;
import id.nada.client.music.MusicPlayer;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class MenuScreen extends Screen {
    public MenuScreen() { super(Component.literal("Nada Client")); }

    @Override
    protected void init() {
        int x = width / 2 - 100;
        int y = 40;
        for (Module module : NadaClient.MODULES) {
            addRenderableWidget(Button.builder(label(module), b -> {
                module.toggle();
                b.setMessage(label(module));
            }).bounds(x, y, 200, 20).build());
            y += 24;
        }
        MusicPlayer p = NadaClient.MUSIC.player;
        button("<< Prev", x, y, 64, () -> p.skip(-1));
        button("Play/Pause", x + 68, y, 64, () -> { if (NadaClient.MUSIC.enabled()) p.toggle(); });
        button("Next >>", x + 136, y, 64, () -> p.skip(1));
        y += 24;
        button("Volume -", x, y, 98, () -> p.addVolume(-0.1f));
        button("Volume +", x + 102, y, 98, () -> p.addVolume(0.1f));
        y += 24;
        button("Stop", x, y, 98, p::stop);
        button("Reload songs", x + 102, y, 98, p::reload);
    }

    private void button(String text, int x, int y, int w, Runnable action) {
        addRenderableWidget(Button.builder(Component.literal(text), b -> action.run()).bounds(x, y, w, 20).build());
    }

    private static Component label(Module m) {
        return Component.literal(m.name() + ": " + (m.enabled() ? "ON" : "OFF"));
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        super.extractRenderState(graphics, mouseX, mouseY, delta);
        MusicModule music = NadaClient.MUSIC;
        MusicPlayer.Track track = music.player.current();
        String info = track == null ? "No songs. Put .mp3 files in config/nada/music"
                : track.title() + "  |  Volume " + Math.round(music.player.volume() * 100) + "%";
        graphics.centeredText(font, title, width / 2, 20, 0xFFFFFFFF);
        graphics.centeredText(font, Component.literal(info), width / 2, 140, 0xFFAAAAAA);
        if (music.player.error() != null) {
            graphics.centeredText(font, Component.literal(music.player.error()), width / 2, 152, 0xFFFF5555);
        }
    }

    @Override
    public boolean isPauseScreen() { return false; }
}
