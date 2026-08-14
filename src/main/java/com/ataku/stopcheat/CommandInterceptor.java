package com.ataku.stopcheat;

import com.mojang.brigadier.ParseResults;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.CommandEvent;

import java.util.List;
import java.util.Locale;
public class CommandInterceptor {

    // 要禁用的命令列表（不含斜杠）
    private static final List<String> BLOCKED_COMMANDS = List.of(
            "give",        // 禁用 /give
            "gamemode",    // 禁用 /gamemode
            "fill"         // 禁用 /fill
    );

    @SubscribeEvent
    public static void onCommandExecution(CommandEvent event) {
        ParseResults<CommandSourceStack> parseResults = event.getParseResults();

        // 获取命令的根节点名称
        String commandName = parseResults.getContext().getNodes().isEmpty()
                ? ""
                : parseResults.getContext().getNodes().get(0).getNode().getName();

        // 检查是否在禁用列表中
        if (BLOCKED_COMMANDS.contains(commandName.toLowerCase(Locale.ROOT))) {
            // 取消命令执行
            event.setCanceled(true);
            CommandSourceStack source = parseResults.getContext().getSource();

            // 可选：向执行者发送提示
            if (parseResults.getContext().getSource().getEntity() instanceof net.minecraft.server.level.ServerPlayer player) {
                player.sendSystemMessage(net.minecraft.network.chat.Component.literal("§c不准作弊哦(>v0"));
                source.getServer().getPlayerList().broadcastSystemMessage(
                    Component.literal("§c不准作弊哦(>v0"),
                    false
                );
            }
        }
    }
}
