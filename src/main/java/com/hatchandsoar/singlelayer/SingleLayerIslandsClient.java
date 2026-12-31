package com.hatchandsoar.singlelayer;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;

/** Client only: the settings screen in the mod list. */
@Mod(value = SingleLayerIslands.MOD_ID, dist = Dist.CLIENT)
public final class SingleLayerIslandsClient {
    public SingleLayerIslandsClient(ModContainer container) {
        container.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
    }
}
