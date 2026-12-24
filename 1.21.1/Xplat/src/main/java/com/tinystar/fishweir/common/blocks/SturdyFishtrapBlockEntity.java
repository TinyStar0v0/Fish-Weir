package com.tinystar.fishweir.common.blocks;

import com.tinystar.fishweir.common.registry.FTRegistries;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.GlowSquid;
import net.minecraft.world.entity.animal.AbstractFish;
import net.minecraft.world.entity.animal.Squid;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.AABB;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * The sturdy fish weir: same slot layout as the base fishtrap (bait 0, one catch
 * row 1-9, upgrade 10) but with output slots that always stack up to a full stack,
 * plus three extra effects:
 * <ul>
 *   <li>25% shorter wait time, stacked multiplicatively with speed upgrades
 *       via {@link #EXTRA_TIME_REDUCTION} in {@link #getExtraTimeReduction()};</li>
 *   <li>{@link #DOUBLE_CATCH_CHANCE} chance to double every drop of a catch;</li>
 *   <li>auto-capture of {@link AbstractFish}/{@link Squid}/{@link GlowSquid} that
 *       swim right next to the block (one block of reach), once per second: their
 *       own loot table is rolled and the entity is {@link Entity#discard() discard()ed}
 *       (no xp, no death animation, no extra drops, no bait consumed). Entities are
 *       only removed when the catch actually fits into the output slots.</li>
 * </ul>
 */
public class SturdyFishtrapBlockEntity extends FishtrapBlockEntity {
    public static final Component STURDY_FISHTRAP_NAME = Component.translatable("fishweir.container.sturdy_fishtrap");
    /** Total slots: bait (0), catch row (1-9), upgrade (10). */
    public static final int CONTAINER_SIZE = 11;
    public static final int BAIT_SLOT = 0;
    public static final int FIRST_OUTPUT_SLOT = 1;
    public static final int UPGRADE_SLOT = 10;

    /** Extra relative wait reduction of the sturdy fish weir, on top of speed upgrades. */
    public static final double EXTRA_TIME_REDUCTION = 0.25D;
    /** Chance for one catch's drops to be doubled. */
    public static final float DOUBLE_CATCH_CHANCE = 0.25F;
    /** Scan interval (ticks) of the auto-capture; 20 ticks = 1 second. */
    public static final int AUTO_FISH_INTERVAL = 20;
    /**
     * Auto-capture reach: the AABB around the block is inflated by this on every
     * side. 1.0 = one block, i.e. only fish in the block or in the six neighbouring
     * blocks are pulled in. Raise it to widen the reach.
     */
    public static final double AUTO_FISH_INFLATE = 1.0D;
    /**
     * Entity types eligible for auto-capture. AbstractFish covers cod, salmon,
     * pufferfish and tropical fish; the squids are added explicitly. Add or
     * remove types here to tune the catchable set (interface change would be
     * needed for datapack-driven configuration).
     */
    private static final Set<EntityType<?>> AUTO_FISH_TARGETS = Set.of(
            EntityType.COD, EntityType.SALMON, EntityType.PUFFERFISH, EntityType.TROPICAL_FISH,
            EntityType.SQUID, EntityType.GLOW_SQUID);

    private int autoFishTimer = 0;

    public SturdyFishtrapBlockEntity(BlockPos pPos, BlockState pBlockState) {
        super(FTRegistries.STURDY_FISHTRAP_BE.get(), pPos, pBlockState, CONTAINER_SIZE);
    }

    @Override
    protected Component getDefaultName() {
        return STURDY_FISHTRAP_NAME;
    }

    @Override
    protected double getExtraTimeReduction() {
        return EXTRA_TIME_REDUCTION;
    }

    @Override
    protected boolean shouldDoubleCatch(RandomSource random) {
        return random.nextFloat() < DOUBLE_CATCH_CHANCE;
    }

    @Override
    protected boolean shouldConsumeBait() {
        // The sturdy fishtrap catches fish on its own without using bait;
        // bait-driven loot from rollCatchLootTable still consumes bait through
        // the normal insertion path, so consumption stays enabled there.
        return true;
    }

    /**
     * The sturdy fish weir only has one output row, so it always stacks up to a
     * full stack per slot instead of following the config flag.
     */
    @Override
    public boolean allowsFullStackCatch() {
        return true;
    }

    @Override
    protected void saveAdditional(CompoundTag pTag, HolderLookup.Provider pRegistries) {
        super.saveAdditional(pTag, pRegistries);
        pTag.putInt("autoFishTimer", this.autoFishTimer);
    }

    @Override
    public void loadAdditional(CompoundTag pTag, HolderLookup.Provider pRegistries) {
        super.loadAdditional(pTag, pRegistries);
        this.autoFishTimer = pTag.getInt("autoFishTimer");
    }

    /**
     * Server tick: same wait/threshold cycle as the base fishtrap (with the 25%
     * shorter effective wait applied through {@link #getEffectiveWaitTicks()}),
     * plus the per-second auto-capture scan.
     */
    public static void serverTick(Level pLevel, BlockPos pPos, BlockState pState, SturdyFishtrapBlockEntity pBlockEntity) {
        FishtrapBlockEntity.serverTick(pLevel, pPos, pState, pBlockEntity);

        if (pLevel.isClientSide) {
            return;
        }
        pBlockEntity.autoFishTimer++;
        if (pBlockEntity.autoFishTimer >= AUTO_FISH_INTERVAL) {
            pBlockEntity.autoFishTimer = 0;
            if (isValidFishingLocation(pLevel, pPos)) {
                pBlockEntity.tryAutoFish((ServerLevel) pLevel);
            }
        }
    }

    /**
     * Scan for catchable aquatic entities in the blocks around the block and capture
     * them one by one. An entity is only removed when all of its loot fits into the
     * container; if the container is full the entity is left untouched.
     */
    private void tryAutoFish(ServerLevel level) {
        AABB box = new AABB(this.worldPosition).inflate(AUTO_FISH_INFLATE);
        List<Entity> targets = level.getEntities((Entity) null, box, this::isAutoFishTarget);
        for (Entity entity : targets) {
            if (!entity.isAlive()) {
                continue;
            }
            List<ItemStack> loot = rollEntityLoot(level, entity);
            if (loot.isEmpty() || !hasSpaceForAll(loot)) {
                continue; // nothing to take or container full: skip, do not swallow the entity
            }
            RandomSource random = level.getRandom();
            FishtrapFillingBehavior.handleItemInsertion(this, loot, ItemStack.EMPTY, random, this.shouldDoubleCatch(random), false, true);
            this.captureEntity(level, entity);
        }
    }

    private boolean isAutoFishTarget(Entity entity) {
        return AUTO_FISH_TARGETS.contains(entity.getType());
    }

    /**
     * Roll the entity's own loot table. The key is the standard per-entity path
     * ({@code <namespace>:entities/<id>}), which is exactly the loot table vanilla
     * assigns to every catchable species (fish, squid, glow squid); this avoids
     * reading the protected LivingEntity field, whose runtime name differs per
     * loader (intermediary/SRG).
     * <p>
     * {@link LootContextParamSets#ENTITY} requires a {@code damage_source} even for
     * unconditional tables, so a non-player generic source is supplied: the trap is
     * not a kill, no looting level or player-kill condition applies.
     */
    private List<ItemStack> rollEntityLoot(ServerLevel level, Entity entity) {
        ResourceLocation id = BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType());
        ResourceKey<LootTable> lootTableKey = ResourceKey.create(Registries.LOOT_TABLE, id.withPrefix("entities/"));
        LootTable lootTable = level.getServer().reloadableRegistries().getLootTable(lootTableKey);
        LootParams params = new LootParams.Builder(level)
                .withParameter(LootContextParams.THIS_ENTITY, entity)
                .withParameter(LootContextParams.ORIGIN, entity.position())
                .withParameter(LootContextParams.DAMAGE_SOURCE, level.damageSources().generic())
                .create(LootContextParamSets.ENTITY);
        return lootTable.getRandomItems(params);
    }

    /** True when every stack fits into the output slots (stacking onto existing items allowed). */
    private boolean hasSpaceForAll(List<ItemStack> loot) {
        // Simulate insertion on a snapshot so the real container is only touched when everything fits.
        NonNullList<ItemStack> snapshot = NonNullList.withSize(this.getContainerSize(), ItemStack.EMPTY);
        for (int i = 0; i < snapshot.size(); i++) {
            snapshot.set(i, this.getItem(i).copy());
        }
        List<ItemStack> remainder = new ArrayList<>(loot);
        int upgradeSlot = this.getUpgradeSlot();
        int baitSlot = this.getBaitSlot();
        for (ItemStack stack : remainder) {
            if (stack.isEmpty()) {
                continue;
            }
            // 1) top up existing matching stacks in the output slots
            for (int i = FIRST_OUTPUT_SLOT; i < snapshot.size(); i++) {
                if (i == upgradeSlot || i == baitSlot) continue;
                ItemStack inSlot = snapshot.get(i);
                if (!inSlot.isEmpty() && ItemStack.isSameItemSameComponents(inSlot, stack)) {
                    int space = inSlot.getMaxStackSize() - inSlot.getCount();
                    int moved = Math.min(space, stack.getCount());
                    inSlot.grow(moved);
                    stack = stack.copyWithCount(stack.getCount() - moved);
                    if (stack.isEmpty()) break;
                }
            }
            // 2) then empty output slots
            if (!stack.isEmpty()) {
                for (int i = FIRST_OUTPUT_SLOT; i < snapshot.size(); i++) {
                    if (i == upgradeSlot || i == baitSlot) continue;
                    if (snapshot.get(i).isEmpty()) {
                        snapshot.set(i, stack.copy());
                        stack = ItemStack.EMPTY;
                        break;
                    }
                }
            }
            if (!stack.isEmpty()) {
                return false;
            }
        }
        return true;
    }

    /**
     * Remove the captured entity without a death event: no xp, no death animation,
     * no standard drops (the trap already rolled its own loot from the entity's
     * loot table). bucketPickUp of fish is intentionally not used.
     */
    private void captureEntity(ServerLevel level, Entity entity) {
        entity.discard();
        level.sendParticles(ParticleTypes.BUBBLE, entity.getX(), entity.getY() + 0.5D, entity.getZ(),
                8, 0.25D, 0.25D, 0.25D, 0.01D);
        level.playSound(null, entity.blockPosition(), SoundEvents.BUCKET_FILL_FISH, SoundSource.BLOCKS, 0.6F, 1.0F);
    }
}
