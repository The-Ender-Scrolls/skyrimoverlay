package com.ryankshah.skyrimoverlay.mixin.client;

import com.ryankshah.skyrimoverlay.ConfigHandler;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.contextualbar.ContextualBarRenderer;
import net.minecraft.client.gui.contextualbar.ExperienceBarRenderer;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Gui.class)
public abstract class SkyrimGuiOverlayMixin
{
    @Inject(method="renderCrosshair", at=@At(value="HEAD"), cancellable = true)
    public void renderCrosshair(GuiGraphics guiGraphics, DeltaTracker deltaTracker, CallbackInfo ci) {
        if (ConfigHandler.showCrosshair()) {
            ci.cancel();
        }
    }

    @Inject(method="renderPlayerHealth", at=@At(value="HEAD"), cancellable = true)
    public void renderPlayerHealth(GuiGraphics guiGraphics, CallbackInfo ci) {
        if (ConfigHandler.showHealth()) {
            ci.cancel();
        }
    }

    @Inject(method="renderFood", at=@At(value="HEAD"), cancellable = true)
    public void renderFood(GuiGraphics guiGraphics, Player player, int y, int x, CallbackInfo ci) {
        if (ConfigHandler.showStamina()) {
            ci.cancel();
        }
    }

    @Inject(method="renderAirBubbles", at=@At(value="HEAD"), cancellable = true)
    public void renderAirBubbles(GuiGraphics guiGraphics, Player player, int vehicleMaxHealth, int y, int x, CallbackInfo ci) {
        if (ConfigHandler.showAir()) {
            ci.cancel();
        }
    }

    @Inject(method="renderVehicleHealth", at=@At(value="HEAD"), cancellable = true)
    public void renderVehicleHealth(GuiGraphics guiGraphics, CallbackInfo ci) {
        if (ConfigHandler.showVehicleHealth()) {
            ci.cancel();
        }
    }

    @Inject(method="renderBossOverlay", at=@At(value="HEAD"), cancellable = true)
    public void renderBossOverlay(GuiGraphics guiGraphics, DeltaTracker deltaTracker, CallbackInfo ci) {
        if (ConfigHandler.showBossOverlay()) {
            ci.cancel();
        }
    }

//    @Inject(method="renderBossOverlay", at=@At(value="HEAD"), cancellable = true)
//    public void renderBossOverlay(GuiGraphics guiGraphics, DeltaTracker deltaTracker, CallbackInfo ci) {
//        // Boss overlay is always cancelled in your NeoForge version
//        ci.cancel();
//    }

    // Cancel the armor rendering within renderPlayerHealth
    @Inject(method="renderArmor", at=@At(value="HEAD"), cancellable = true)
    private static void renderArmor(GuiGraphics guiGraphics, Player player, int y, int heartRows, int height, int x, CallbackInfo ci) {
        if (ConfigHandler.showArmor()) {
            ci.cancel();
        }
    }

    @Redirect(method = "renderHotbarAndDecorations",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/contextualbar/ContextualBarRenderer;render(Lnet/minecraft/client/gui/GuiGraphics;Lnet/minecraft/client/DeltaTracker;)V"))
    public void redirectContextualBarRender(ContextualBarRenderer renderer, GuiGraphics guiGraphics, DeltaTracker deltaTracker) {
        // Only render if it's not an experience bar or if our XP overlay is disabled
        if (!(renderer instanceof ExperienceBarRenderer) || !ConfigHandler.showXPBar()) {
            renderer.render(guiGraphics, deltaTracker);
        }
    }

    @Redirect(method = "renderHotbarAndDecorations",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/contextualbar/ContextualBarRenderer;renderBackground(Lnet/minecraft/client/gui/GuiGraphics;Lnet/minecraft/client/DeltaTracker;)V"))
    public void redirectContextualBarBackground(ContextualBarRenderer renderer, GuiGraphics guiGraphics, DeltaTracker deltaTracker) {
        // Only render background if it's not an experience bar or if our XP overlay is disabled
        if (!(renderer instanceof ExperienceBarRenderer) || !ConfigHandler.showXPBar()) {
            renderer.renderBackground(guiGraphics, deltaTracker);
        }
    }
}