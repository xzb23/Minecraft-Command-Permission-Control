package com.ataku.stopcheat;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.event.config.ModConfigEvent;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import org.slf4j.Logger;

import com.mojang.logging.LogUtils;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.common.NeoForge;

// The value here should match an entry in the META-INF/neoforge.mods.toml file
@Mod(stopcheat.MODID)
public class stopcheat {
    // Define mod id in a common place for everything to reference
    public static final String MODID = "stopcheat";
    // Directly reference a slf4j logger
    public static final Logger LOGGER = LogUtils.getLogger();
    private static boolean firstFlag = true;

    // The constructor for the mod class is the first code that is run when your mod is loaded.
    // FML will recognize some parameter types like IEventBus or ModContainer and pass them in automatically.
    public stopcheat(IEventBus modEventBus, ModContainer modContainer) {
        NeoForge.EVENT_BUS.register(CommandInterceptor.class);
        // hello
        modEventBus.addListener(this::commonSetup);

        // 加载配置
        modEventBus.addListener(this::confUpdate);
        // L10n
        NeoForge.EVENT_BUS.addListener(this::loadl10nandconfig);
        // 注册配置文件
        modContainer.registerConfig(ModConfig.Type.COMMON, Config.SPEC);

        // 游戏内配置界面
        if (FMLEnvironment.dist == Dist.DEDICATED_SERVER){return;} //专用服务端不注册
        else {Config.configGUI(modContainer);}
    }

    private void commonSetup(FMLCommonSetupEvent event) {
        // hello
        LOGGER.info("HELLO FROM STOPCHEAT");
    }

    private void loadl10nandconfig(PlayerEvent.PlayerLoggedInEvent event) {
        if (!firstFlag){return;} //确保只加载一次
        I18n_.init_();
        CommandInterceptor.applyConfig();
        firstFlag = false;
    }

    private int confUpdate(ModConfigEvent event){
        if (event.getConfig().getSpec() != Config.SPEC){
            return 1; // 其它Mod Config
        }
        if (event instanceof ModConfigEvent.Reloading){
            LOGGER.info("Loading Config File");
            CommandInterceptor.applyConfig();
            CommandInterceptor.broadcast(String.format("§c%s§r %s", stopcheat.MODID, I18n_.i18nDic.get("aza.stopcheat.broadcast.reload")));
        }
        return 0;
    }

}
