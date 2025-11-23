package com.ryankshah.skyrimoverlay.client.event;

import com.ryankshah.skyrimoverlay.ConfigHandler;
import com.ryankshah.skyrimoverlay.Constants;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderGuiLayerEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;

@EventBusSubscriber(modid = Constants.MOD_ID, value = Dist.CLIENT)
public class GuiGameEvents
{
    @SubscribeEvent
    public static void renderOverlays(RenderGuiLayerEvent.Pre event) {
        // Only cancel vanilla overlays if their Skyrim counterparts are enabled
        if (event.getName() == VanillaGuiLayers.PLAYER_HEALTH && ConfigHandler.showHealth()) {
            event.setCanceled(true);
        } else if (event.getName() == VanillaGuiLayers.CROSSHAIR && ConfigHandler.showCrosshair()) {
            event.setCanceled(true);
        } else if (event.getName() == VanillaGuiLayers.FOOD_LEVEL && ConfigHandler.showStamina()) {
            event.setCanceled(true);
        } else if (event.getName() == VanillaGuiLayers.ARMOR_LEVEL && ConfigHandler.showArmor()) {
            event.setCanceled(true);
        } else if (event.getName() == VanillaGuiLayers.AIR_LEVEL && ConfigHandler.showAir()) {
            event.setCanceled(true);
        } else if (event.getName() == VanillaGuiLayers.VEHICLE_HEALTH && ConfigHandler.showVehicleHealth()) {
            event.setCanceled(true);
        } else if (event.getName() == VanillaGuiLayers.EXPERIENCE_LEVEL && ConfigHandler.showXPBar()) {
            event.setCanceled(true);
        } else if (event.getName() == VanillaGuiLayers.BOSS_OVERLAY && ConfigHandler.showBossOverlay()) {
            event.setCanceled(true);
        }
    }
}