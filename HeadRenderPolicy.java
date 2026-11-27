package dev.headswap.render;

import dev.headswap.config.ConfigManager;
import dev.headswap.config.HeadSwapConfig;
import dev.headswap.profile.HeadProfileResolver;
import net.minecraft.block.AbstractSkullBlock;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemStack;

/**
 * Decide que cabeza se dibuja. SOLO actua sobre el jugador local (tu); los demas jugadores
 * siempre se renderizan tal cual los envia el servidor. Es 100% visual: el equipamiento real no cambia.
 */
public final class HeadRenderPolicy {

    private HeadRenderPolicy() {}

    public static boolean isSkull(ItemStack stack) {
        return !stack.isEmpty()
                && stack.getItem() instanceof BlockItem blockItem
                && blockItem.getBlock() instanceof AbstractSkullBlock;
    }

    /** @return el original, ItemStack.EMPTY (ocultar) o la cabeza personalizada. */
    public static ItemStack apply(PlayerEntity player, ItemStack original) {
        // Solo cabezas de equipamiento (skulls). Cascos, calabazas, etc. no se tocan.
        if (!isSkull(original)) return original;

        // Solo TU jugador.
        PlayerEntity me = MinecraftClient.getInstance().player;
        if (me == null || !me.getUuid().equals(player.getUuid())) return original;

        HeadSwapConfig config = ConfigManager.get();

        // Hide
        if (config.hide) return ItemStack.EMPTY;

        // Reset: sin source -> cabeza original
        if (config.source == null || config.source.isBlank()) return original;

        ItemStack custom = HeadProfileResolver.resolve(config.source);
        return custom != null ? custom : original; // mientras carga (o si falla) se ve la original
    }
}
