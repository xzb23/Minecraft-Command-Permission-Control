package com.ataku.stopcheat;

import java.util.List;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.common.ModConfigSpec;

// An example config class. This is not required, but it's a good idea to have one to keep your config organized.
// Demonstrates how to use Neo's config APIs
public class Config {
    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    public static final ModConfigSpec.IntValue VERSION = BUILDER
            .comment("Config Version")
            .defineInRange("version", 1, 0, Integer.MAX_VALUE);


    public static final ModConfigSpec.ConfigValue<List<? extends String>> BLOCKLIST = BUILDER
            .comment("禁用的指令列表")
            .comment("格式为{cmd}:{checkIndex}:{arg1[,arg2,...]}")
            .comment("格式为{指令}:{禁用第几个参数}:{禁用的参数1[,禁用的参数2,...]}")
            .comment("其中{checkIndex}填0代表禁用整个指令")
            .defineList("blocked_commands", List.of("give:0:", "fill:0:", "gamemode:1:creative"), obj -> obj instanceof String);


    public static final ModConfigSpec.ConfigValue<List<? extends String>> PASSUUID = BUILDER
            .comment("不受约束的玩家UUID列表")
            .defineList("pass_users", List.of("aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa"), obj -> obj instanceof String);


    static final ModConfigSpec SPEC = BUILDER.build();

    public static void configGUI(ModContainer container) {
        container.registerExtensionPoint(
                IConfigScreenFactory.class,
                ConfigurationScreen::new
        );
    }
}
