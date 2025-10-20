package cn.qihuang02.basaltwalker.block;

import cn.qihuang02.basaltwalker.Basaltwalker;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;

import java.util.function.Supplier;

public class ModBlocks {
    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(Registries.BLOCK, Basaltwalker.MODID);

    public static final Supplier<Block> SOFT_BASALT = BLOCKS.register("soft_basalt", SoftBasaltBlock::new);

    public static void register(IEventBus eventBus) {
        BLOCKS.register(eventBus);
    }
}
