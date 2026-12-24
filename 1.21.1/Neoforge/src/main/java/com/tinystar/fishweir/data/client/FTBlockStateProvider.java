package com.tinystar.fishweir.data.client;

import com.tinystar.fishweir.FishWeir;
import com.tinystar.fishweir.common.blocks.FishtrapBlock;
import com.tinystar.fishweir.common.registry.FTRegistries;
import net.minecraft.core.Direction;
import net.minecraft.data.PackOutput;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.neoforged.neoforge.client.model.generators.BlockStateProvider;
import net.neoforged.neoforge.client.model.generators.ConfiguredModel;
import net.neoforged.neoforge.client.model.generators.ModelFile;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

import java.util.function.Supplier;

import static com.tinystar.fishweir.data.FTDatagenUtil.name;

@SuppressWarnings("SameParameterValue")
public class FTBlockStateProvider extends BlockStateProvider {
    public FTBlockStateProvider(PackOutput output, ExistingFileHelper exFileHelper) {
        super(output, FishWeir.MOD_ID, exFileHelper);
    }

    @Override
    protected void registerStatesAndModels() {
        fishtrap(FTRegistries.FISHTRAP_BLOCK, "fishtrap");
        fishtrap(FTRegistries.STURDY_FISHTRAP_BLOCK, "sturdy_fishtrap");
    }

    private void fishtrap(Supplier<? extends Block> block, String texturePrefix) {
        String name = name(block.get());

        ModelFile fishtrap = fishtrapModel(name, texturePrefix, false);
        ModelFile hangingFishtrap = fishtrapModel(name, texturePrefix, true);

        getVariantBuilder(block.get()).forAllStates(blockState -> {

            if (blockState.getValue(FishtrapBlock.HANGING)) {
                return ConfiguredModel.builder().modelFile(hangingFishtrap).rotationY(((int) blockState.getValue(BlockStateProperties.HORIZONTAL_FACING).toYRot() + 180) % 360).build();
            }

            return ConfiguredModel.builder().modelFile(fishtrap).rotationY(((int) blockState.getValue(BlockStateProperties.HORIZONTAL_FACING).toYRot() + 180) % 360).build();
        });

    }

    /** Builds the fishtrap block model; geometry is identical for every variant, only the textures differ. */
    private ModelFile fishtrapModel(String name, String texturePrefix, boolean hanging) {
        var modelBuilder = models().getBuilder(hanging ? name + "_hanging" : name)
                .texture("front", "fishweir:block/" + texturePrefix + "_front")
                .texture("side", "fishweir:block/" + texturePrefix + "_side")
                .texture("bottom", "fishweir:block/" + texturePrefix + "_bottom")
                .texture("top", "fishweir:block/" + texturePrefix + "_top")
                .texture("handles", "fishweir:block/" + texturePrefix + "_handles")
                .texture("particle", "fishweir:block/" + texturePrefix + "_front");

        modelBuilder.element().from(0, 0, 3).to(16, 10, 13)
                .face(Direction.NORTH).uvs(0, 3, 16, 13).texture("#front").end()
                .face(Direction.EAST).uvs(3, 3, 13, 13).texture("#side").end()
                .face(Direction.SOUTH).uvs(0, 3, 16, 13).texture("#front").end()
                .face(Direction.WEST).uvs(3, 3, 13, 13).texture("#side").end()
                .face(Direction.UP).uvs(16, 13, 0, 3).texture("#top").end()
                .face(Direction.DOWN).uvs(16, 3, 0, 13).texture("#bottom").end()
                .end();

        int vTop = hanging ? 1 : 7;
        modelBuilder.element().from(2, 10, 8).to(14, 16, 8)
                .face(Direction.NORTH).uvs(2, vTop, 14, vTop + 6).texture("#handles").end()
                .face(Direction.EAST).uvs(2, vTop, 14, vTop + 6).texture("#handles").end()
                .face(Direction.SOUTH).uvs(2, vTop, 14, vTop + 6).texture("#handles").end()
                .face(Direction.WEST).uvs(14, vTop, 2, vTop + 6).texture("#handles").end()
                .face(Direction.UP).uvs(14, vTop + 6, 2, vTop).texture("#handles").end()
                .face(Direction.DOWN).uvs(14, vTop, 2, vTop + 6).texture("#handles").end()
                .end();

        if (!hanging) {
            modelBuilder.transforms()
                    .transform(ItemDisplayContext.THIRD_PERSON_RIGHT_HAND).rotation(75, -77, 2).translation(0, -2.5F, -0.75F).scale(0.64F, 0.64F, 0.64F).end()
                    .transform(ItemDisplayContext.THIRD_PERSON_LEFT_HAND).rotation(75, -77, 2).translation(0, -2.5F, -0.75F).scale(0.64F, 0.64F, 0.64F).end()
                    .transform(ItemDisplayContext.FIRST_PERSON_RIGHT_HAND).rotation(-5, 86, 0).translation(1, -1.25F, 0).scale(0.88F, 0.88F, 0.88F).end()
                    .transform(ItemDisplayContext.FIRST_PERSON_LEFT_HAND).rotation(-5, 86, 0).translation(1, -1.25F, 0).scale(0.88F, 0.88F, 0.88F).end()
                    .transform(ItemDisplayContext.GROUND).translation(0, 2, 0).scale(0.5F, 0.5F, 0.5F).end()
                    .transform(ItemDisplayContext.GUI).rotation(30, 225, 0).translation(0.25F, 2.25F, 0).scale(0.79F, 0.79F, 0.79F).end()
                    .transform(ItemDisplayContext.FIXED).scale(0.5F, 0.5F, 0.5F).end()
                    .end();
        }

        return modelBuilder.renderType("cutout");
    }
}
