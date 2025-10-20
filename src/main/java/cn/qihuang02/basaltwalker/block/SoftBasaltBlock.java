package cn.qihuang02.basaltwalker.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.HitResult;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import javax.annotation.ParametersAreNonnullByDefault;

public class SoftBasaltBlock extends Block {
    public static final IntegerProperty MELT = IntegerProperty.create("melt", 0, 3);

    public SoftBasaltBlock() {
        super(
                Properties.of()
                        .mapColor(MapColor.COLOR_BLACK)
                        .sound(SoundType.STONE)
                        .strength(.8F)
                        .noLootTable()
                        .randomTicks()
        );
    }

    @Override
    public @Nullable BlockState getStateForPlacement(@NotNull BlockPlaceContext pContext) {
        return this.stateDefinition.any().setValue(MELT, 0);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.@NotNull Builder<Block, BlockState> pBuilder) {
        pBuilder.add(MELT);
    }

    @Override
    public ItemStack getCloneItemStack(BlockState state, HitResult target, BlockGetter level, BlockPos pos, Player player) {
        return new ItemStack(Blocks.AIR);
    }

    @ParametersAreNonnullByDefault
    @Override
    public void randomTick(BlockState pState, ServerLevel pLevel, BlockPos pPos, RandomSource pRandom) {
        this.tick(pState, pLevel, pPos, pRandom);
    }

    @ParametersAreNonnullByDefault
    @Override
    public void tick(BlockState pState, ServerLevel pLevel, BlockPos pPos, RandomSource pRandom) {
        BlockPos.MutableBlockPos blockPos = new BlockPos.MutableBlockPos();
        final Direction[] directions = Direction.values();

        for (final Direction direction : directions) {
            blockPos.setWithOffset(pPos, direction);
            final BlockState blockState = pLevel.getBlockState(blockPos);
            if (blockState.is(this) && !this.tryRemove(blockState, pLevel, blockPos)) {
                pLevel.scheduleTick(blockPos, this, Mth.nextInt(pRandom, 40, 80));
            }
        }

        pLevel.scheduleTick(pPos, this, Mth.nextInt(pRandom, 40, 80));
    }

    @ParametersAreNonnullByDefault
    @Override
    public void neighborChanged(BlockState pState, Level pLevel, BlockPos pPos, Block pNeighborBlock, BlockPos pNeighborPos, boolean pMovedByPiston) {
        if (pNeighborBlock.defaultBlockState().is(this) && this.fewerNeighboursThan(pLevel, pPos)) {
            this.tryRemove(pState, pLevel, pPos);
        }
        super.neighborChanged(pState, pLevel, pPos, pNeighborBlock, pNeighborPos, pMovedByPiston);
    }

    private boolean fewerNeighboursThan(BlockGetter blockGetter, BlockPos blockPos) {
        int i = 0;
        final BlockPos.MutableBlockPos pos0 = new BlockPos.MutableBlockPos();
        final Direction[] directions = Direction.values();

        for (Direction direction : directions) {
            pos0.setWithOffset(blockPos, direction);
            if (blockGetter.getBlockState(pos0).is(this)) {
                ++i;
                if (i >= 2) return false;
            }
        }
        return true;
    }

    public boolean tryRemove(BlockState blockState, Level level, BlockPos blockPos) {
        final int melt = blockState.getValue(MELT);
        final boolean shouldRemove = melt >= 3;
        if (!shouldRemove) {
            level.setBlockAndUpdate(blockPos, this.defaultBlockState().setValue(MELT, melt + 1));
            return false;
        }

        if (level.dimensionType().ultraWarm()) {
            level.setBlockAndUpdate(blockPos, Blocks.LAVA.defaultBlockState());
            level.neighborChanged(blockPos, Blocks.LAVA, blockPos);
            return true;
        }

        level.removeBlock(blockPos, false);
        level.neighborChanged(blockPos, Blocks.LAVA, blockPos);
        return true;
    }
}
