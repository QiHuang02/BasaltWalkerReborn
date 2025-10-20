package cn.qihuang02.basaltwalker;

import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.config.ModConfigEvent;

@Mod.EventBusSubscriber(modid = Basaltwalker.MODID, bus = Mod.EventBusSubscriber.Bus.MOD)
public class Config {
    private static final ForgeConfigSpec.Builder BUILDER = new ForgeConfigSpec.Builder();

    private static final ForgeConfigSpec.BooleanValue IS_TREASURE = BUILDER.comment("Basalt Walker Configuration", "Should the basalt walker enchantment be a treasure enchantment?")
            .define("treasure", true);

    static final ForgeConfigSpec SPEC = BUILDER.build();

    public static boolean isTreasure;

    @SubscribeEvent
    static void onLoad(final ModConfigEvent event) {
        isTreasure = IS_TREASURE.get();
    }
}
