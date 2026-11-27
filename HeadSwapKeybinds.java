package dev.headswap.input;

import dev.headswap.config.ConfigManager;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

/** Atajo opcional (sin tecla por defecto; se asigna en Controles > CustomHeads). */
public final class HeadSwapKeybinds {
    private static KeyBinding toggleHide;

    private HeadSwapKeybinds() {}

    public static void register() {
        toggleHide = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.headswap.toggle_hide", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_UNKNOWN, "category.headswap"));
        ClientTickEvents.END_CLIENT_TICK.register(HeadSwapKeybinds::onTick);
    }

    private static void onTick(MinecraftClient client) {
        while (toggleHide.wasPressed()) {
            var cfg = ConfigManager.get();
            cfg.hide = !cfg.hide;
            ConfigManager.save();
            if (client.player != null) {
                client.player.sendMessage(Text.literal("[CustomHeads] Ocultar mi cabeza: "
                        + (cfg.hide ? "ACTIVADO" : "desactivado")), true);
            }
        }
    }
}
