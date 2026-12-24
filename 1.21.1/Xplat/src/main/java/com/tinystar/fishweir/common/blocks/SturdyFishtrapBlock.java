package com.tinystar.fishweir.common.blocks;

import com.mojang.serialization.MapCodec;
import com.tinystar.fishweir.common.registry.FTRegistries;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

/**
 * The sturdy fish weir: same geometry, states and slot layout as the base fishtrap,
 * but its output slots always stack up to a full stack, it waits 25% less, has a
 * 25% double-catch chance and automatically captures fish that swim right next to it.
 */
public class SturdyFishtrapBlock extends FishtrapBlock {
    public static final MapCodec<SturdyFishtrapBlock> CODEC = simpleCodec(SturdyFishtrapBlock::new);

    public SturdyFishtrapBlock(Properties pProperties) {
        super(pProperties);
    }

    @Override
    public MapCodec<? extends FishtrapBlock> codec() {
        return CODEC;
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pPos, BlockState pState) {
        return new SturdyFishtrapBlockEntity(pPos, pState);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> blockEntity) {
        return level.isClientSide ? null : createTickerHelper(blockEntity, FTRegistries.STURDY_FISHTRAP_BE.get(), SturdyFishtrapBlockEntity::serverTick);
    }
}
