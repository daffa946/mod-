package id.nada.client.module;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;

/** Base class. To add a module: extend this and register it in NadaClient. */
public abstract class Module {
    private final String name;
    private boolean enabled = true;

    protected Module(String name) { this.name = name; }

    public String name() { return name; }
    public boolean enabled() { return enabled; }

    public void toggle() {
        enabled = !enabled;
        if (!enabled) onDisable();
    }

    protected void onDisable() {}
    public void tick(Minecraft client) {}
    public void hud(GuiGraphicsExtractor graphics, Minecraft client) {}
}
