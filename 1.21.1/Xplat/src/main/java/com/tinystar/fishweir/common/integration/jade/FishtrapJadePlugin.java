package com.tinystar.fishweir.common.integration.jade;

import com.tinystar.fishweir.common.blocks.FishtrapBlock;
import com.tinystar.fishweir.common.blocks.FishtrapBlockEntity;
import snownee.jade.api.IWailaClientRegistration;
import snownee.jade.api.IWailaCommonRegistration;
import snownee.jade.api.IWailaPlugin;
import snownee.jade.api.WailaPlugin;

/**
 * Jade plugin entry point. Loaded only when Jade is installed:
 * Fabric via the "jade" entrypoint, NeoForge via {@link WailaPlugin} scanning.
 * <p>
 * Registered once on the base classes only. Jade resolves subclasses through its
 * class hierarchy lookup, so {@code SturdyFishtrapBlockEntity} / {@code SturdyFishtrapBlock}
 * inherit this tooltip; registering them again made the provider run twice and
 * printed every line (progress + active) twice in the tooltip.
 */
@WailaPlugin
public class FishtrapJadePlugin implements IWailaPlugin {

    @Override
    public void register(IWailaCommonRegistration registration) {
        registration.registerBlockDataProvider(FishtrapJadeProvider.INSTANCE, FishtrapBlockEntity.class);
    }

    @Override
    public void registerClient(IWailaClientRegistration registration) {
        registration.registerBlockComponent(FishtrapJadeProvider.INSTANCE, FishtrapBlock.class);
    }
}
