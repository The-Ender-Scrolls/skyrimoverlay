package com.ryankshah.skyrimoverlay.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import com.ryankshah.skyrimoverlay.client.overlay.SkyrimGuiOverlay;

public class SkyrimOverlayFabricClient implements ClientModInitializer
{
    protected SkyrimGuiOverlay.SkyrimCompass compass = new SkyrimGuiOverlay.SkyrimCompass();
    protected SkyrimGuiOverlay.SkyrimHealth health = new SkyrimGuiOverlay.SkyrimHealth();
    protected SkyrimGuiOverlay.SkyrimStamina stamina = new SkyrimGuiOverlay.SkyrimStamina();
    protected SkyrimGuiOverlay.SkyrimArmorIcons armorIcons = new SkyrimGuiOverlay.SkyrimArmorIcons();
    protected SkyrimGuiOverlay.SkyrimAir air = new SkyrimGuiOverlay.SkyrimAir();
    protected SkyrimGuiOverlay.SkyrimCrosshair crosshair = new SkyrimGuiOverlay.SkyrimCrosshair();
    protected SkyrimGuiOverlay.SkyrimXPBar xpBar = new SkyrimGuiOverlay.SkyrimXPBar();
    protected SkyrimGuiOverlay.SkyrimVehicleHealth vehicleHealth = new SkyrimGuiOverlay.SkyrimVehicleHealth();
    protected SkyrimGuiOverlay.SkyrimBossOverlay bossHealth = new SkyrimGuiOverlay.SkyrimBossOverlay();

    @Override
    public void onInitializeClient() {
        HudRenderCallback.EVENT.register((guiGraphics, deltaTime) -> {
            compass.render(guiGraphics, deltaTime);
            health.render(guiGraphics, deltaTime);
            stamina.render(guiGraphics, deltaTime);
            armorIcons.render(guiGraphics, deltaTime);
            air.render(guiGraphics, deltaTime);
            crosshair.render(guiGraphics, deltaTime);
            xpBar.render(guiGraphics, deltaTime);
            vehicleHealth.render(guiGraphics, deltaTime);
            bossHealth.render(guiGraphics, deltaTime);
        });
    }
}
