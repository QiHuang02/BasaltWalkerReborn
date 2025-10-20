package cn.qihuang02.basaltwalker.event;

import cn.qihuang02.basaltwalker.Basaltwalker;
import cn.qihuang02.basaltwalker.block.ModBlocks;
import cn.qihuang02.basaltwalker.enchantment.ModEnchantments;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraftforge.common.util.BlockSnapshot;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.jetbrains.annotations.NotNull;

import static net.minecraftforge.event.ForgeEventFactory.onBlockPlace;

@Mod.EventBusSubscriber(modid = Basaltwalker.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class PlayerEvent {
    @SubscribeEvent
    public static void onPlayerTick(final TickEvent.@NotNull PlayerTickEvent event) {
        if (event.isCanceled()) return;
        if (event.phase != TickEvent.Phase.END) return;

        final Player player = event.player;
        final int radius = EnchantmentHelper.getItemEnchantmentLevel(ModEnchantments.BASALT_WALKER.get(), player.getItemBySlot(EquipmentSlot.FEET)) + 2;
        if (radius <= 2) return;
        final Level level = player.level();
        final BlockPos playerPos = player.blockPosition();
        if (!level.getBlockState(playerPos.below()).getFluidState().is(FluidTags.LAVA)) return;
        final Block basalt = ModBlocks.SOFT_BASALT.get();
        final BlockState soft = basalt.defaultBlockState();
        for (final BlockPos blockpos : BlockPos.betweenClosed(playerPos.offset(-radius, -1, -radius), playerPos.offset(radius, -1, radius))) {
            if (!blockpos.closerToCenterThan(player.position(), radius)) continue;
            final BlockState state0 = level.getBlockState(blockpos.above());
            if (!state0.isAir()) continue;
            final BlockState state1 = level.getBlockState(blockpos);
            if (!state1.is(Blocks.LAVA)) continue;
            final boolean full = state1.getFluidState().is(FluidTags.LAVA) && state1.getFluidState().isSource();
            if (!full || !level.isUnobstructed(soft, blockpos, CollisionContext.empty()) || onBlockPlace(player, BlockSnapshot.create(level.dimension(), level, blockpos), Direction.UP))
                continue;
            level.setBlockAndUpdate(blockpos, soft);
            level.scheduleTick(blockpos, basalt, Mth.nextInt(level.getRandom(), 40, 80));
        }
    }
}
