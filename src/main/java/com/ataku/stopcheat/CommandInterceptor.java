package com.ataku.stopcheat;

import com.mojang.brigadier.ParseResults;
import com.mojang.logging.LogUtils;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.CommandEvent;
import net.neoforged.neoforge.server.ServerLifecycleHooks;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

public class CommandInterceptor {
    public static final org.slf4j.Logger LOGGER = LogUtils.getLogger();

    private static final int arg_blackLISTCOMMANDNAME = 0;
    private static final String CMDSEPARATOR = ":";
    private static final int arg_CHECKINDEX = 1;
    private static final int arg_PARAMETERS = 2;

    // 从配置获取黑名单命令和白名单玩家列表
    private static List<List<String>> blackList;
    private static List<String> opUUID;
    private static String cheatMsg;

    public static void applyConfig() {
        blackList = initblackList(new ArrayList<>(Config.BLACKLIST.get()));
        opUUID = Config.PASSUUID.get().stream()
                .map(s -> s.toLowerCase(Locale.ROOT))
                .toList();
        cheatMsg = Config.CHEATBROADCASTMSG.get();

        broadcast(String.format("§c%s§r %s", stopcheat.MODID, Config.RELOADBROADCASTMSG.get()));
    }

    public static List<List<String>> initblackList(List<String> commands){
        List<List<String>> blackList = new ArrayList<List<String>>();
        for (String command: commands) {
            List<String> black = new ArrayList<>(Arrays.asList(command.split(CMDSEPARATOR)));
            if (black.isEmpty()){
                LOGGER.warn("{} configuration unavailable, length error", command);
            } else if (black.size() < 3){
                for (int i = 0; black.size() + i < 3; i++){
                    black.add("0");
                }
                blackList.add(black);
            } else if (black.size() == 3){
                blackList.add(black);
            } else {
                LOGGER.warn("{} configuration unavailable, length error", command);
            }
        }
        return  blackList;
    }

    public static boolean checkPlayer(CommandSourceStack source){
        // 不受约束返回true，否则返回false
        if (source.getEntity() instanceof ServerPlayer){
            return opUUID.contains(source.getEntity().getStringUUID());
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
                    LOGGER.warn("{} configuration unavailable, args_STOPINDEX error, reset to 0", String.join(CMDSEPARATOR, blackCommands));
                    stopIndex = arg_blackLISTCOMMANDNAME;
                }
                if (stopIndex == 0){    // 禁止整个指令而不是特定参数的指令
                    event.setCanceled(true);
                    LOGGER.info("{} used {} command and was intercepted", source.getTextName(), raw);
                    broadcast(cheatMsg);
                }
                else {
                    List<String> blackArgs = Arrays.asList(blackCommands.get(arg_PARAMETERS).split(","));
                    if (blackArgs.contains(parts[stopIndex])){    // 禁止特定参数的指令，在配置中定义
                        event.setCanceled(true);
                        LOGGER.info("{} used {} command and was intercepted", source.getTextName(), raw);
                        broadcast(cheatMsg);
                    }
                }
            }
        }
    }

    // 全服广播
    private static void broadcast(String msg) {
        var server = ServerLifecycleHooks.getCurrentServer();
        Component component = Component.literal(msg);
        if (server != null) {
            for (ServerPlayer player : server.getPlayerList().getPlayers()) {
                player.sendSystemMessage(component);
            }
        }
    }
}