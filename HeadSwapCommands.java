package dev.headswap.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import dev.headswap.config.ConfigManager;
import dev.headswap.config.HeadSwapConfig;
import dev.headswap.profile.HeadProfileResolver;
import dev.headswap.profile.HeadSource;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.minecraft.text.Text;

import static net.fabricmc.fabric.api.client.command.v2.ClientCommandManager.argument;
import static net.fabricmc.fabric.api.client.command.v2.ClientCommandManager.literal;

/**
 * /headswap set <skin>   cambia tu cabeza
 * /headswap hide [on|off] oculta tu cabeza
 * /headswap reset        vuelve a tu cabeza original
 * Todo es local y solo afecta a tu propio jugador.
 */
public final class HeadSwapCommands {

    private HeadSwapCommands() {}

    public static void register(CommandDispatcher<FabricClientCommandSource> dispatcher) {
        dispatcher.register(literal("headswap")
                .executes(HeadSwapCommands::status)
                .then(literal("status").executes(HeadSwapCommands::status))
                .then(literal("set")
                        .then(argument("source", StringArgumentType.greedyString())
                                .executes(HeadSwapCommands::set)))
                .then(literal("reset").executes(HeadSwapCommands::reset))
                .then(literal("hide")
                        .executes(ctx -> setHide(ctx, !ConfigManager.get().hide))
                        .then(literal("on").executes(ctx -> setHide(ctx, true)))
                        .then(literal("off").executes(ctx -> setHide(ctx, false))))
                .then(literal("reload").executes(ctx -> {
                    ConfigManager.load();
                    HeadProfileResolver.clearCache();
                    msg(ctx, "Configuracion recargada.");
                    return 1;
                }))
                .then(literal("folder").executes(ctx -> {
                    msg(ctx, "Pon tus PNG (64x64 o 64x32) en: " + HeadProfileResolver.skinsFolder()
                            + "  y usalos con  /headswap set file:nombre.png");
                    return 1;
                })));
    }

    private static int status(CommandContext<FabricClientCommandSource> ctx) {
        HeadSwapConfig c = ConfigManager.get();
        boolean custom = c.source != null && !c.source.isBlank();
        msg(ctx, "Mi cabeza: " + (custom ? c.source : "original")
                + " | Oculta: " + (c.hide ? "SI" : "no"));
        msg(ctx, "Comandos: /headswap set <skin> | reset | hide [on|off] | folder | reload");
        return 1;
    }

    private static int set(CommandContext<FabricClientCommandSource> ctx) {
        String source = StringArgumentType.getString(ctx, "source").trim();
        if (HeadSource.parse(source).kind() == HeadSource.Kind.INVALID) {
            msg(ctx, "Skin no valida. Usa un link de NameMC, la URL de un PNG, file:nombre.png, un nick o un UUID.");
            return 0;
        }
        ConfigManager.get().source = source;
        ConfigManager.save();
        HeadProfileResolver.resolve(source); // empieza a cargar ya
        msg(ctx, "Tu cabeza ahora usa: " + source + "  (se ve cuando llevas una cabeza puesta; si carga, tarda unos segundos)");
        return 1;
    }

    private static int reset(CommandContext<FabricClientCommandSource> ctx) {
        ConfigManager.get().source = "";
        ConfigManager.save();
        msg(ctx, "Reset: vuelves a ver tu cabeza original.");
        return 1;
    }

    private static int setHide(CommandContext<FabricClientCommandSource> ctx, boolean value) {
        ConfigManager.get().hide = value;
        ConfigManager.save();
        msg(ctx, "Ocultar mi cabeza " + (value ? "ACTIVADO." : "desactivado."));
        return 1;
    }

    private static void msg(CommandContext<FabricClientCommandSource> ctx, String text) {
        ctx.getSource().sendFeedback(Text.literal("[CustomHeads] " + text));
    }
}
