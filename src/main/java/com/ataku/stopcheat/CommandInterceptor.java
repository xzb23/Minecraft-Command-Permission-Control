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

    private static final int ARG_BLOCKLIST_COMMAND_NAME = 0;
    private static final String CMDSEPARATOR = ":";
    private static final int ARG_CHECKINDEX = 1;
    private static final int ARG_PARAMETERS = 2;

    // 从配置获取黑名单命令和白名单玩家列表
    private static List<List<String>> blockList;
    private static List<String> opUUID;
    private static String cheatMsg;

    public static void applyConfig() {
        blockList = initBlockList(new ArrayList<>(Config.BLOCKLIST.get()));
        opUUID = Config.PASSUUID.get().stream()
                .map(s -> s.toLowerCase(Locale.ROOT))
                .toList();
        cheatMsg = I18n_.i18nDic.get("aza.stopcheat.broadcast.cheat");
    }

    public static List<List<String>> initBlockList(List<String> commands){
        List<List<String>> blockList = new ArrayList<List<String>>();
        for (String command: commands) {
            List<String> blockedCommand = new ArrayList<>(Arrays.asList(command.split(CMDSEPARATOR)));
            if (blockedCommand.isEmpty()){
                LOGGER.warn(I18n_.i18nDic.get("aza.stopcheat.warn.config.lan"), command);
            } else if (blockedCommand.size() < 3){
                for (int i = 0; blockedCommand.size() + i < 3; i++){
                    blockedCommand.add("0");
                }
                blockList.add(blockedCommand);
            } else if (blockedCommand.size() == 3){
                blockList.add(blockedCommand);
            } else {
                LOGGER.warn(I18n_.i18nDic.get("aza.stopcheat.warn.config.lan"), command);
            }
        }
        return  blockList;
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

        for (List<String> blockedCommand: blockList){
            if (parts[0].equals(blockedCommand.get(ARG_BLOCKLIST_COMMAND_NAME))){   // 输入的指令在黑名单中
                int stopIndex;
                try {
                    stopIndex = Integer.parseInt(blockedCommand.get(ARG_CHECKINDEX)); // blockedCommand[ARG_STOPINDEX] 转换为为Integer
                }catch (NumberFormatException e){
                    LOGGER.warn(I18n_.i18nDic.get("aza.stopcheat.warn.config.stopindex"), String.join(CMDSEPARATOR, blockedCommand));
                    stopIndex = ARG_BLOCKLIST_COMMAND_NAME;
                }
                if (stopIndex == 0){    // 禁止整个指令而不是特定参数的指令
                    event.setCanceled(true);
                    LOGGER.info(I18n_.i18nDic.get("aza.stopcheat.log.intercept"), source.getTextName(), raw);
                    broadcast(cheatMsg);
                }
                else {
                    List<String> blockedArgs  = Arrays.asList(blockedCommand.get(ARG_PARAMETERS).split(","));
                    if (blockedArgs .contains(parts[stopIndex])){    // 禁止特定参数的指令，在配置中定义
                        event.setCanceled(true);
                        LOGGER.info(I18n_.i18nDic.get("aza.stopcheat.log.intercept"), source.getTextName(), raw);
                        broadcast(cheatMsg);
                    }
                }
            }
        }
    }

    // 全服广播
    public static void broadcast(String msg) {
        var server = ServerLifecycleHooks.getCurrentServer();
        Component component = Component.literal(msg);
        if (server != null) {
            for (ServerPlayer player : server.getPlayerList().getPlayers()) {
                player.sendSystemMessage(component);
            }
        }
    }
}