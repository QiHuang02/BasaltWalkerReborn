package cn.qihuang02.basaltwalker.enchantment;

import cn.qihuang02.basaltwalker.Basaltwalker;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;

import java.util.function.Supplier;

public class ModEnchantments {
    public static final DeferredRegister<Enchantment> ENCHANTMENTS = DeferredRegister.create(Registries.ENCHANTMENT, Basaltwalker.MODID);

    public static final Supplier<Enchantment> BASALT_WALKER = ENCHANTMENTS.register("basalt_walker", BasaltWalkerEnchantment::new);

    public static void register(IEventBus eventBus) {
        ENCHANTMENTS.register(eventBus);
    }
}
