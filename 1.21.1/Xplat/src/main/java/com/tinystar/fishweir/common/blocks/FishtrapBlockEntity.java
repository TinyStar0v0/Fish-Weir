package com.tinystar.fishweir.common.blocks;

import com.mojang.datafixers.util.Pair;
import com.tinystar.fishweir.FishWeir;
import com.tinystar.fishweir.common.blocks.container.FishtrapMenu;
import com.tinystar.fishweir.common.items.SpeedUpgradeItem;
import com.tinystar.fishweir.common.items.LuckUpgradeItem;
import com.tinystar.fishweir.common.registry.FTRegistries;
import com.tinystar.fishweir.common.tags.FTBiomeTags;
import com.tinystar.fishweir.common.tags.FTItemTags;
import com.tinystar.fishweir.xplat.FTAbstractions;
import com.tinystar.fishweir.xplat.FTConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Objects;

public class FishtrapBlockEntity extends RandomizableContainerBlockEntity {
    public static final Component FISHTRAP_NAME = Component.translatable("fishweir.container.fishtrap");
    /** Total slots: bait (0), catch/output (1-9), upgrade (10). */
    public static final int CONTAINER_SIZE = 11;
    public static final int BAIT_SLOT = 0;
    public static final int FIRST_OUTPUT_SLOT = 1;
    /**
     * Upgrade slot index. Never a catch/output slot: the filling behavior skips it,
     * and {@link #canPlaceItem}/{@link #canTakeItem} keep hoppers/automation out.
     */
    public static final int UPGRADE_SLOT = 10;

    private NonNullList<ItemStack> items = NonNullList.withSize(CONTAINER_SIZE, ItemStack.EMPTY);
    private int tickCounter = 0;
    /** Base wait (ticks) rolled once per catch cycle from [min, max], before speed-upgrade reduction. */
    private int waitTicks = 0;

    public FishtrapBlockEntity(BlockPos pPos, BlockState pBlockState) {
        super(FTRegistries.FISHTRAP_BE.get(), pPos, pBlockState);
    }

    /** Subclass constructor with a custom container size and block entity type. */
    protected FishtrapBlockEntity(BlockEntityType<?> type, BlockPos pPos, BlockState pBlockState, int containerSize) {
        super(type, pPos, pBlockState);
        this.items = NonNullList.withSize(containerSize, ItemStack.EMPTY);
    }

    /** Index of the upgrade slot; subclasses may relocate it. Never an output slot. */
    public int getUpgradeSlot() {
        return UPGRADE_SLOT;
    }

    /** Index of the bait slot; subclasses may relocate it. */
    public int getBaitSlot() {
        return BAIT_SLOT;
    }

    /**
     * Extra relative time reduction applied before the speed upgrade, stacked
     * multiplicatively: max(1, ceil(base * (1 - extraReduction))) then the speed
     * upgrade again. Overridden by {@link SturdyFishtrapBlockEntity} (25%).
     */
    protected double getExtraTimeReduction() {
        return 0.0D;
    }

    /** Hook for per-catch yield doubling; sturdy fishtrap rolls its 25% chance here. */
    protected boolean shouldDoubleCatch(RandomSource random) {
        return false;
    }

    /** Hook to skip bait consumption during insertion; only the sturdy fishtrap returns true. */
    protected boolean shouldConsumeBait() {
        return true;
    }

    /**
     * Whether catches may stack up to a full stack per output slot. Defaults to the
     * config flag; the sturdy fishtrap always allows it because it only has one row.
     * Read by the filling behaviour and the output slot so automation and the GUI
     * agree with the block entity.
     */
    public boolean allowsFullStackCatch() {
        return FishWeir.CONFIG.fullStackCatch();
    }

    @Override
    protected void saveAdditional(CompoundTag pTag, HolderLookup.Provider pRegistries) {
        super.saveAdditional(pTag, pRegistries);
        if (!this.trySaveLootTable(pTag)) {
            ContainerHelper.saveAllItems(pTag, this.items, pRegistries);
        }
        pTag.putInt("tickCounter", tickCounter);
        pTag.putInt("waitTicks", waitTicks);
    }

    @Override
    public void loadAdditional(CompoundTag pTag, HolderLookup.Provider pRegistries) {
        super.loadAdditional(pTag, pRegistries);
        this.items = NonNullList.withSize(this.getContainerSize(), ItemStack.EMPTY);
        if (!this.tryLoadLootTable(pTag)) {
            ContainerHelper.loadAllItems(pTag, this.items, pRegistries);
        }
        this.tickCounter = pTag.getInt("tickCounter");
        this.waitTicks = pTag.getInt("waitTicks");
    }

    @Override
    public int getContainerSize() {
        return this.items.size();
    }

    @Override
    public ItemStack removeItem(int slot, int amount) {
        this.unpackLootTable(null);
        return ContainerHelper.removeItem(this.getItems(), slot, amount);
    }

    @Override
    public void setItem(int slot, ItemStack stack) {
        this.unpackLootTable(null);
        this.getItems().set(slot, stack);
        stack.limitSize(this.getMaxStackSize(stack));
    }

    @Override
    protected Component getDefaultName() {
        return FISHTRAP_NAME;
    }

    private CompoundTag saveItems(CompoundTag compound, HolderLookup.Provider pRegistries) {
        super.saveAdditional(compound, pRegistries);
        if (!this.trySaveLootTable(compound)) {
            ContainerHelper.saveAllItems(compound, this.items, pRegistries);
        }
        return compound;
    }

    @Nullable
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider pRegistries) {
        return this.saveItems(new CompoundTag(), pRegistries);
    }

    public static Pair<Integer, Integer> getMinMaxCounterInts() {
        if (FishWeir.ABSTRACTIONS.isDevEnvironment()) {
            return Pair.of(48, 80);
        }
        return Pair.of(FishWeir.CONFIG.minTicksToFish(), FishWeir.CONFIG.maxTicksToFish());
    }

    public static void serverTick(Level pLevel, BlockPos pPos, BlockState pState, FishtrapBlockEntity pBlockEntity) {
        RandomSource random = pLevel.getRandom();
        Pair<Integer, Integer> minMaxCounter = getMinMaxCounterInts();
        if (minMaxCounter.getSecond() > minMaxCounter.getFirst()) {
            ensureWaitTicks(pBlockEntity, random, minMaxCounter);
            int waitThreshold = pBlockEntity.getEffectiveWaitTicks();
            if (pBlockEntity.tickCounter >= waitThreshold) {
                pBlockEntity.tickCounter = 0;
                pBlockEntity.waitTicks = rollWaitTicks(random, minMaxCounter);
                if (isValidFishingLocation(pLevel, pPos)) {
                    ItemStack itemInBaitSlot = pBlockEntity.getItem(pBlockEntity.getBaitSlot());
                    LootTable loottable = pBlockEntity.rollCatchLootTable(pLevel, random);
                    LootParams lootparams = (new LootParams.Builder((ServerLevel)pLevel)).create(LootContextParamSets.EMPTY);
                    List<ItemStack> list = loottable.getRandomItems(lootparams);
                    //Prevent Fd slices from being collected by trap
                    list.forEach(item -> {
                        String name = BuiltInRegistries.ITEM.getKey(item.getItem()).getPath();
                        if (name.contains("_slice")) {
                            list.remove(item);
                        }
                    });
                    FishtrapFillingBehavior.handleItemInsertion(pBlockEntity, list, itemInBaitSlot, random, pBlockEntity.shouldDoubleCatch(random), pBlockEntity.shouldConsumeBait(), pBlockEntity.allowsFullStackCatch());
                }
            } else {
                pBlockEntity.tickCounter++;
            }
        } else {
            FishWeir.LOGGER.error("Fish Weir ticks: [Min value must be below Max value]");
        }
    }

    /** Rolls a fresh base wait from the inclusive [min, max] range; called once per catch cycle. */
    public static int rollWaitTicks(RandomSource random, Pair<Integer, Integer> minMaxCounter) {
        return random.nextIntBetweenInclusive(minMaxCounter.getFirst(), minMaxCounter.getSecond());
    }

    /**
     * Roll the loot table for one catch. Defaults to the vanilla fishtrap behavior:
     * bait loot table, treasure on luck-upgrade roll, otherwise junk.
     */
    protected LootTable rollCatchLootTable(Level pLevel, RandomSource random) {
        ItemStack itemInBaitSlot = this.getItem(this.getBaitSlot());

        if (itemInBaitSlot.is(FTItemTags.FISH_BAIT) && !itemInBaitSlot.is(Items.AIR)) {
            ResourceLocation registryName = BuiltInRegistries.ITEM.getKey(itemInBaitSlot.getItem());
            ResourceLocation lootTableLocation = FishWeir.modPrefix("gameplay/fishtrap_fishing/" + Objects.requireNonNull(registryName).getNamespace() + "/" + registryName.getPath());
            return pLevel.getServer().reloadableRegistries().getLootTable(ResourceKey.create(Registries.LOOT_TABLE, lootTableLocation));
        } else if (LuckUpgradeItem.rollTreasure(this.getUpgradeStack(), random.nextFloat())) {
            return pLevel.getServer().reloadableRegistries().getLootTable(BuiltInLootTables.FISHING_TREASURE);
        } else {
            return pLevel.getServer().reloadableRegistries().getLootTable(BuiltInLootTables.FISHING_JUNK);
        }
    }

    /** Rolls the base wait on first tick after load, or clamps it if the configured range changed. */
    private static int ensureWaitTicks(FishtrapBlockEntity blockEntity, RandomSource random, Pair<Integer, Integer> minMaxCounter) {
        int wait = blockEntity.waitTicks;
        if (wait <= 0) {
            wait = rollWaitTicks(random, minMaxCounter);
        } else if (wait < minMaxCounter.getFirst() || wait > minMaxCounter.getSecond()) {
            wait = Mth.clamp(wait, minMaxCounter.getFirst(), minMaxCounter.getSecond());
        }
        blockEntity.waitTicks = wait;
        return wait;
    }

    public static boolean isValidFishingLocation(Level pLevel, BlockPos pPos) {
        for (Direction direction : Direction.values()) {
            if (pLevel.getBlockState(pPos).getFluidState().is(FluidTags.WATER)) {
                if (pLevel.getFluidState(pPos.relative(direction)).is(FluidTags.WATER)) {
                    if (pLevel.getBiome(pPos).is(FTBiomeTags.CAN_FISHTRAP_FISH)) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        if (slot == this.getUpgradeSlot()) {
            return stack.is(FTItemTags.WEIR_UPGRADES);
        }
        return (slot == this.getBaitSlot() && stack.is(FTItemTags.FISH_BAIT)) || stack.is(Items.WATER_BUCKET);
    }

    @Override
    public boolean canTakeItem(Container target, int slot, ItemStack stack) {
        return slot != this.getBaitSlot() && slot != this.getUpgradeSlot() && !stack.is(Items.WATER_BUCKET);
    }

    /** Stack in the upgrade slot; extension point for future upgrade effects. */
    public ItemStack getUpgradeStack() {
        return this.getItem(this.getUpgradeSlot());
    }

    /** True when any item sits in the upgrade slot. */
    public boolean hasUpgrade() {
        return !this.getUpgradeStack().isEmpty();
    }

    /** Current ticks elapsed in this catch cycle. */
    public int getTickCounter() {
        return this.tickCounter;
    }

    /** Base wait rolled for this catch cycle (0 before the first roll). */
    public int getWaitTicks() {
        return this.waitTicks;
    }

    /** Effective wait after the subclass bonus and the speed upgrade; 0 when no base wait has been rolled yet. */
    public int getEffectiveWaitTicks() {
        if (this.waitTicks <= 0) {
            return 0;
        }
        int ticks = Math.max(1, (int) Math.ceil(this.waitTicks * (1.0D - this.getExtraTimeReduction())));
        return Math.max(1, SpeedUpgradeItem.adjustWaitTicks(this.getUpgradeStack(), ticks));
    }

    /** Catch progress in percent, 0-100. */
    public int getProgressPercent() {
        int total = this.getEffectiveWaitTicks();
        if (total <= 0) {
            return 0;
        }
        return Mth.clamp((int) (this.tickCounter * 100L / total), 0, 100);
    }

    /** Seconds elapsed in this catch cycle (floored). */
    public int getElapsedSeconds() {
        return this.tickCounter / 20;
    }

    /** Total seconds this catch cycle needs after upgrades; 0 when no wait has been rolled yet. */
    public int getTotalSeconds() {
        int total = this.getEffectiveWaitTicks();
        return total <= 0 ? 0 : Math.max(1, Math.round(total / 20.0F));
    }

    /** True when this block's current position and biome allow fishing. */
    public boolean isFishingActive() {
        return this.level != null && isValidFishingLocation(this.level, this.worldPosition);
    }

    @Override
    protected NonNullList<ItemStack> getItems() {
        return this.items;
    }

    @Override
    protected void setItems(NonNullList<ItemStack> items) {
        this.items = items;
    }

    @Override
    protected AbstractContainerMenu createMenu(int containerId, Inventory inventory) {
        return new FishtrapMenu(containerId, inventory, ContainerLevelAccess.NULL, this);
    }
}