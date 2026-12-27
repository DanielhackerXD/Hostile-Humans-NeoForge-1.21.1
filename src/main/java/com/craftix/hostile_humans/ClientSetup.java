package com.craftix.hostile_humans;

import com.craftix.hostile_humans.client.renderer.ClientRenderer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;

/**
 * Client-only entry point. Never loaded on a dedicated server, so client classes are safe to reference here.
 */
@Mod(value = HostileHumans.MOD_ID, dist = Dist.CLIENT)
public class ClientSetup {

    public ClientSetup(IEventBus modEventBus) {
        modEventBus.addListener(ClientRenderer::registerEntityLayerDefinitions);
        modEventBus.addListener(ClientRenderer::registerEntityRenderers);
    }
}
