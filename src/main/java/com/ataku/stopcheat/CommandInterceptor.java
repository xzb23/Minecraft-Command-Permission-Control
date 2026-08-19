package com.ataku.stopcheat;

import com.mojang.brigadier.ParseResults;
import com.mojang.logging.LogUtils;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.CommandEvent;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.logging.Logger;
import java.util.stream.Collectors;

public class CommandInterceptor {
    public static final org.slf4j.Logger LOGGER = LogUtils.getLogger();

    private static final int arg_blackLISTCOMMANDNAME = 0;
    private static final String CMDSEPARATOR = ":";
    private static final int arg_CHECKINDEX = 1;
    private static final int arg_PARAMETERS = 2;

    // 从Mod配置获取黑名单列表
    private static List<List<String>> blackList = initblackList(new ArrayList<>(Config.BLACKLIST.get()));
    private static List<String> opUUID = Config.BLACKUUID.get().stream()
            .map(s -> s.toLowerCase(Locale.ROOT))
            .toList();

    public static List<List<String>> initblackList(List<String> commands){
        List<List<String>> blackList = new ArrayList<List<String>>();
        for (String command: commands) {
            List<String> black = new ArrayList<>(Arrays.asList(command.split(CMDSEPARATOR)));
            if (black.isEmpty()){
                LOGGER.warn("{} 配置不可用, 长度错误", command);
            } else if (black.size() < 3){
                for (int i = 0; black.size() + i < 3; i++){
                    black.add("0");
                }
                blackList.add(black);
            } else if (black.size() == 3){
                blackList.add(black);
            } else {
                LOGGER.warn("{} 配置不可用, 长度错误", command);
            }
        }
        return  blackList;
    }

    public static boolean checkPlayer(CommandSourceStack source){
        // 不受约束返回true，否则返回false
        if (source.getEntity() instanceof ServerPlayer){
            if (opUUID.contains(source.getEntity().getStringUUID())){return true;}
            return false;
        }else {
            return true;
        }
    }

    @SubscribeEvent
    public static void checkCommand(CommandEvent event) {
        ParseResults<CommandSourceStack> parseResults = event.getParseResults();
        if (parseResults.getContext().getNodes().isEmpty()) return;

        // 获取执行指令的玩家
        CommandSourceStack source = parseResults.getContext().getSource();

        // 检查不管理实例名单
        if(checkPlayer(source)){return;}

        // 获取玩家输入的指令
        String raw = parseResults.getReader().getString();
        String[] parts = raw.trim().split("\\s+");

        for (List<String> blackCommands: blackList){
            if (parts[0].equals(blackCommands.get(arg_blackLISTCOMMANDNAME))){   // 输入的指令在黑名单中
                int stopIndex;
                try {
                    stopIndex = Integer.parseInt(blackCommands.get(arg_CHECKINDEX)); // 将blackCommands[args_STOPINDEX] 转换为为Integer
                }catch (NumberFormatException e){
                    LOGGER.warn("{} 配置不可用, args_STOPINDEX错误，重置为0", String.join(CMDSEPARATOR, blackCommands));
                    stopIndex = arg_blackLISTCOMMANDNAME;
                }
                if (stopIndex == 0){    // 禁止整个指令而不是特定参数的指令
                    event.setCanceled(true);
                    LOGGER.info("{} 使用 {} 命令被拦截", source.getTextName(), raw);
                    broadcast(source);
                }
                else {
                    List<String> blackArgs = Arrays.asList(blackCommands.get(arg_PARAMETERS).split(","));
                    if (blackArgs.contains(parts[stopIndex])){    // 禁止特定参数的指令，在配置中定义
                        event.setCanceled(true);
                        LOGGER.info("{} 使用 {} 命令被拦截", source.getTextName(), raw);
                        broadcast(source);
                    }
                }
            }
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