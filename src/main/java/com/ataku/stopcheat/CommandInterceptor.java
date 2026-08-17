package com.ataku.stopcheat;

import com.mojang.brigadier.ParseResults;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.CommandEvent;

import java.util.List;
import java.util.Locale;

public class CommandInterceptor {

    // 这里只放完全禁用的指令，gamemode 单独处理
    private static final List<String> BLOCKED_COMMANDS = List.of(
            "give",
            "fill"
    );

    public static void register() {
        NeoForge.EVENT_BUS.register(CommandInterceptor.class);
    }

    @SubscribeEvent
    public static void onCommandExecution(CommandEvent event) {
        ParseResults<CommandSourceStack> parseResults = event.getParseResults();
        if (parseResults.getContext().getNodes().isEmpty()) return;

        CommandSourceStack source = parseResults.getContext().getSource();
        String commandName = parseResults.getContext().getNodes()
                .get(0).getNode().getName()
                .toLowerCase(Locale.ROOT);

        String raw = parseResults.getReader().getString();

        // ========== /gamemode 只拦截 creative ==========
        if ("gamemode".equals(commandName)) {
            String[] parts = raw.substring(1).trim().split("\\s+");

            if (parts.length >= 2) {
                String modeArg = parts[1].toLowerCase(Locale.ROOT);

                // creative / c / 1 全部拦截
                if (List.of("creative", "c", "1").contains(modeArg)) {
                    event.setCanceled(true);
                    broadcast(source, "§c不准作弊哦(∠·ω< )⌒★");
                    return;
                }
            }
            // 其他模式（survival/adventure/spectator）或无参数，直接放行
            return;
        }

        // ========== 拦截其他禁用指令 ==========
        if (BLOCKED_COMMANDS.contains(commandName)) {
            event.setCanceled(true);
            broadcast(source, "§c不准作弊哦(∠·ω< )⌒★");
        }
    }

    private static void broadcast(CommandSourceStack source, String msg) {
        Component component = Component.literal(msg);
        for (ServerPlayer player : source.getServer().getPlayerList().getPlayers()) {
            player.sendSystemMessage(component);
        }
    }
}