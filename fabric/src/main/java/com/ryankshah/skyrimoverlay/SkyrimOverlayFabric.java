package com.ryankshah.skyrimoverlay;

import fuzs.forgeconfigapiport.fabric.api.v5.ConfigRegistry;
import fuzs.forgeconfigapiport.fabric.api.v5.ModConfigEvents;
import net.fabricmc.api.ModInitializer;
import net.neoforged.fml.config.ModConfig;

public class SkyrimOverlayFabric implements ModInitializer {
    
    @Override
    public void onInitialize() {
        Constants.LOG.info("Initializing Skyrim Overlay");
        CommonClass.init();
        ModConfigEvents.reloading(Constants.MOD_ID).register(SkyrimOverlayFabric::onReload);
        ConfigRegistry.INSTANCE.register(Constants.MOD_ID, ModConfig.Type.COMMON, ConfigHandler.COMMON_SPEC);
        ConfigRegistry.INSTANCE.register(Constants.MOD_ID, ModConfig.Type.CLIENT, ConfigHandler.CLIENT_SPEC);
        Constants.LOG.info("Finished Initializing Skyrim Overlay");
    }

    private static void onReload(ModConfig config) {
        if (config.getModId().equals(Constants.MOD_ID)) {
            ConfigHandler.onReload();
        }
    }
}
