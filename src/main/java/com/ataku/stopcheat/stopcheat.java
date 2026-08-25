package com.ataku.stopcheat;

import net.neoforged.fml.event.config.ModConfigEvent;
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

    // The constructor for the mod class is the first code that is run when your mod is loaded.
    // FML will recognize some parameter types like IEventBus or ModContainer and pass them in automatically.
    public stopcheat(IEventBus modEventBus, ModContainer modContainer) {
        // 只在专用服务端执行
        NeoForge.EVENT_BUS.register(CommandInterceptor.class);
        // Register the commonSetup method for modloading
        modEventBus.addListener(this::commonSetup);

        // 加载配置
        modEventBus.addListener(this::confUpdate);
        // Register our mod's ModConfigSpec so that FML can create and load the config file for us
        modContainer.registerConfig(ModConfig.Type.COMMON, Config.SPEC);
    }

    private void commonSetup(FMLCommonSetupEvent event) {
        // hello
        LOGGER.info("HELLO FROM STOPCHEAT");
    }

    private int confUpdate(ModConfigEvent event){
        if (event.getConfig().getSpec() != Config.SPEC){
            return 1; // 其它Mod Config
        }
        if (event instanceof ModConfigEvent.Loading || event instanceof ModConfigEvent.Reloading){
            LOGGER.info("Loading Config File");
            CommandInterceptor.applyConfig();
        }
        return 0;
    }

}
