package com.ataku.stopcheat;

import com.mojang.brigadier.ParseResults;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.CommandEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class CommandInterceptor {

    // 从Mod配置获取需要禁用的指令列表
    private static final List<String> BLOCKED_COMMANDS = new ArrayList<>(Config.BLOCKED_COMMANDS.get());


    @SubscribeEvent
    public static void onCommandExecution(CommandEvent event) {
        ParseResults<CommandSourceStack> parseResults = event.getParseResults();
        if (parseResults.getContext().getNodes().isEmpty()) return;

        CommandSourceStack source = parseResults.getContext().getSource();
        // 获取玩家输入的指令名
        String commandName = parseResults.getContext().getNodes()
                .getFirst().getNode().getName()
                .toLowerCase(Locale.ROOT);

        String raw = parseResults.getReader().getString();

        // 对 /gamemode 进行单独处理
        if ("gamemode".equals(commandName)) {
            String[] parts = raw.substring(1).trim().split("\\s+");

            if (parts.length >= 2) {
                String modeArg = parts[1].toLowerCase(Locale.ROOT);

                // 仅拦截creative
                if (List.of("creative", "1").contains(modeArg)) {
                    event.setCanceled(true);
                    broadcast(source);
                    return;
                }
            }
            // 其他模式（survival/adventure/spectator）或无参数，直接放行
            return;
        }

        // 拦截列表中的指令
        if (BLOCKED_COMMANDS.contains(commandName)) {
            event.setCanceled(true);
            broadcast(source);
        }
    }

    // 全服广播作弊
    private static void broadcast(CommandSourceStack source) {
        // 从Mod配置获取广播消息
        String msg = Config.BROADCASTMSG.get();
        Component component = Component.literal(msg);
        for (ServerPlayer player : source.getServer().getPlayerList().getPlayers()) {
            player.sendSystemMessage(component);
        }
    }
}