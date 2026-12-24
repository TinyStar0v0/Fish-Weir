package com.tinystar.fishweir.common.integration.jade;

import com.tinystar.fishweir.FishWeir;
import com.tinystar.fishweir.common.blocks.FishtrapBlockEntity;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.IServerDataProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;

/**
 * Jade tooltip for the fishtrap: catch progress in percent and whether the current
 * water/biome is a valid fishing location. Data is computed on the server.
 */
public class FishtrapJadeProvider implements IBlockComponentProvider, IServerDataProvider<BlockAccessor> {
    public static final FishtrapJadeProvider INSTANCE = new FishtrapJadeProvider();
    private static final String PROGRESS = "Progress";
    private static final String ELAPSED = "ElapsedSeconds";
    private static final String TOTAL = "TotalSeconds";
    private static final String ACTIVE = "Active";

    @Override
    public ResourceLocation getUid() {
        return FishWeir.modPrefix("fishtrap");
    }

    @Override
    public void appendServerData(CompoundTag data, BlockAccessor accessor) {
        if (accessor.getBlockEntity() instanceof FishtrapBlockEntity fishtrap) {
            data.putInt(PROGRESS, fishtrap.getProgressPercent());
            data.putInt(ELAPSED, fishtrap.getElapsedSeconds());
            data.putInt(TOTAL, fishtrap.getTotalSeconds());
            data.putBoolean(ACTIVE, FishtrapBlockEntity.isValidFishingLocation(accessor.getLevel(), accessor.getPosition()));
        }
    }

    @Override
    public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
        CompoundTag data = accessor.getServerData();
        if (!data.contains(PROGRESS)) {
            return;
        }
        int totalSeconds = data.getInt(TOTAL);
        MutableComponent progress = totalSeconds > 0
                ? Component.translatable("fishweir.jade.progress", data.getInt(PROGRESS), data.getInt(ELAPSED), totalSeconds)
                : Component.translatable("fishweir.jade.progress.plain", data.getInt(PROGRESS));
        tooltip.add(progress.withStyle(ChatFormatting.GRAY));
        Component active = Component.translatable(data.getBoolean(ACTIVE) ? "fishweir.jade.active.yes" : "fishweir.jade.active.no");
        tooltip.add(Component.translatable("fishweir.jade.active", active).withStyle(data.getBoolean(ACTIVE) ? ChatFormatting.GREEN : ChatFormatting.RED));
    }
}
