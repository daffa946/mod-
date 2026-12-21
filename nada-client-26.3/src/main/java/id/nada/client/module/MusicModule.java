package id.nada.client.module;

import id.nada.client.music.MusicPlayer;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;

public class MusicModule extends Module {
    public final MusicPlayer player =
            new MusicPlayer(FabricLoader.getInstance().getConfigDir().resolve("nada/music"));

    public MusicModule() { super("Music"); }

    @Override
    protected void onDisable() { player.stop(); }

    @Override
    public void hud(GuiGraphicsExtractor graphics, Minecraft client) {
        MusicPlayer.Track track = player.current();
        if (track == null || (!player.playing() && player.error() == null)) return;

        String title = track.title();
        if (title.length() > 36) title = title.substring(0, 33) + "...";
        long s = player.playedMs() / 1000;
        String status = player.error() != null ? "Failed to play (see menu)"
                : (player.paused() ? "Paused " : "Now playing ") + String.format("%d:%02d", s / 60, s % 60);

        int width = Math.max(client.font.width(title), client.font.width(status)) + 12;
        graphics.fill(6, 6, 6 + width, 34, 0x90000000);
        graphics.fill(6, 6, 8, 34, 0xFF1DB954);
        graphics.text(client.font, title, 12, 11, 0xFFFFFFFF);
        graphics.text(client.font, status, 12, 22, 0xFFAAAAAA);
    }
}
