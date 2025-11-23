package com.ryankshah.skyrimoverlay.client.event;

import com.ryankshah.skyrimoverlay.ConfigHandler;
import com.ryankshah.skyrimoverlay.Constants;
import com.ryankshah.skyrimoverlay.client.overlay.SkyrimGuiOverlay;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;

@EventBusSubscriber(modid = Constants.MOD_ID, value = Dist.CLIENT)
public class GuiModEvents
{
    @SubscribeEvent
    public static void registerOverlays(RegisterGuiLayersEvent event){
        // Only register overlays if they are enabled in config
        if (ConfigHandler.showCompass()) {
            event.registerAboveAll(ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID,"skyrim_compass"), new SkyrimGuiOverlay.SkyrimCompass());
        }

        if (ConfigHandler.showHealth()) {
            event.registerAbove(VanillaGuiLayers.PLAYER_HEALTH, ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, "skyrim_health"), new SkyrimGuiOverlay.SkyrimHealth());
        }

        if (ConfigHandler.showStamina()) {
            event.registerAbove(VanillaGuiLayers.FOOD_LEVEL, ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, "skyrim_stamina"), new SkyrimGuiOverlay.SkyrimStamina());
        }

        if (ConfigHandler.showArmor()) {
            event.registerAbove(VanillaGuiLayers.ARMOR_LEVEL, ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, "skyrim_armor"), new SkyrimGuiOverlay.SkyrimArmorIcons());
        }

        if (ConfigHandler.showAir()) {
            event.registerAbove(VanillaGuiLayers.AIR_LEVEL, ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, "skyrim_air"), new SkyrimGuiOverlay.SkyrimAir());
        }

        if (ConfigHandler.showCrosshair()) {
            event.registerAbove(VanillaGuiLayers.CROSSHAIR, ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, "skyrim_crosshair"), new SkyrimGuiOverlay.SkyrimCrosshair());
        }

        if (ConfigHandler.showVehicleHealth()) {
            event.registerAbove(VanillaGuiLayers.VEHICLE_HEALTH, ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, "skyrim_vehiclehealth"), new SkyrimGuiOverlay.SkyrimVehicleHealth());
        }

        if (ConfigHandler.showXPBar()) {
            event.registerAbove(VanillaGuiLayers.EXPERIENCE_LEVEL, ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, "skyrim_xpbar"), new SkyrimGuiOverlay.SkyrimXPBar());
        }

        if (ConfigHandler.showBossOverlay()) {
            event.registerAbove(VanillaGuiLayers.BOSS_OVERLAY, ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, "skyrim_boss_overlay"), new SkyrimGuiOverlay.SkyrimBossOverlay());
        }
    }
}