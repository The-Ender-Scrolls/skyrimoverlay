package com.ryankshah.skyrimoverlay.client.overlay;

import com.mojang.blaze3d.platform.Window;
import com.ryankshah.skyrimoverlay.Constants;
import net.minecraft.client.AttackIndicatorStatus;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.BossHealthOverlay;
import net.minecraft.client.gui.components.LerpingBossEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.util.profiling.Profiler;
import net.minecraft.world.Difficulty;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ProjectileWeaponItem;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.gui.GuiLayer;

import javax.annotation.Nullable;
import java.util.List;
import java.util.stream.Collectors;

public class SkyrimGuiOverlay
{
    public static final int PLAYER_BAR_MAX_WIDTH = 78;

    // Shared positioning helper class for right-side elements
    public static class RightSideElementPositioner {
        private static int currentRightHeight = 40; // Base height like vanilla

        public static void resetHeight() {
            currentRightHeight = 40;
        }

        public static int getNextPosition(int scaledHeight, boolean increment) {
            int position = scaledHeight - currentRightHeight;
            if (increment) {
                currentRightHeight += 12; // 10 for bar + 2 for padding
            }
            return position;
        }

        public static boolean shouldRenderVehicleHealth(Minecraft mc) {
            Player player = mc.player;
            if (player != null) {
                Entity entity = player.getVehicle();
                if (entity instanceof LivingEntity livingEntity) {
                    return livingEntity.showVehicleHealth();
                }
            }
            return false;
        }

        public static boolean shouldRenderAir(Minecraft mc) {
            Player player = mc.player;
            if (player != null) {
                return player.isEyeInFluid(FluidTags.WATER) || player.getAirSupply() < 300;
            }
            return false;
        }
    }

    public static class SkyrimCrosshair implements GuiLayer
    {
        private final ResourceLocation OVERLAY_ICONS = ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, "textures/gui/overlay_icons.png");
        protected static final ResourceLocation CROSSHAIR_ATTACK_INDICATOR_FULL_SPRITE = ResourceLocation.withDefaultNamespace("hud/crosshair_attack_indicator_full");
        protected static final ResourceLocation CROSSHAIR_ATTACK_INDICATOR_BACKGROUND_SPRITE = ResourceLocation.withDefaultNamespace("hud/crosshair_attack_indicator_background");
        protected static final ResourceLocation CROSSHAIR_ATTACK_INDICATOR_PROGRESS_SPRITE = ResourceLocation.withDefaultNamespace("hud/crosshair_attack_indicator_progress");

        @Override
        public void render(GuiGraphics guiGraphics, DeltaTracker partialTick) {
            Minecraft mc = Minecraft.getInstance();
            Window window = mc.getWindow();
            int scaledWidth = window.getGuiScaledWidth();
            int scaledHeight = window.getGuiScaledHeight();

            if(mc.options.hideGui)
                return;

            if(mc.hitResult.getType() == HitResult.Type.BLOCK) {
                BlockPos blockpos = ((BlockHitResult)mc.hitResult).getBlockPos();
                BlockState blockstate = mc.level.getBlockState(blockpos);
                if (blockstate.isAir()) {
                    return;
                }
                Block block = blockstate.getBlock();
                if(block.builtInRegistryHolder().is(BlockTags.WOODEN_DOORS)
                        || block.builtInRegistryHolder().is(BlockTags.WOODEN_TRAPDOORS)
                        || block.builtInRegistryHolder().is(BlockTags.SHULKER_BOXES)
                        || block.builtInRegistryHolder().is(BlockTags.ANVIL)
                        || block.builtInRegistryHolder().is(BlockTags.BUTTONS)
                        || block.builtInRegistryHolder().is(BlockTags.BEDS)
                        || block.builtInRegistryHolder().is(BlockTags.FENCE_GATES)
                        || block instanceof AbstractFurnaceBlock
                        || block instanceof AbstractChestBlock<?>
                        || block instanceof CartographyTableBlock
                        || block instanceof CraftingTableBlock
                        || block instanceof EnchantingTableBlock
                        || block instanceof GrindstoneBlock
                        || block instanceof LoomBlock
                        || block instanceof BrewingStandBlock
                        || block instanceof LeverBlock
                        || block instanceof RepeaterBlock
                        || block instanceof HopperBlock
                        || block instanceof ComparatorBlock
                        || block instanceof DispenserBlock
                        || block instanceof DaylightDetectorBlock
                        || block instanceof BeaconBlock
                ) {
                    int blockNameWidth = mc.font.width(block.getName());
                    guiGraphics.blit(RenderPipelines.GUI_TEXTURED, OVERLAY_ICONS, (scaledWidth / 2) - (blockNameWidth / 2) - 10, scaledHeight / 2 + 4, 91, 133, 8, 16, 256, 256);
                    guiGraphics.drawString(mc.font, block.getName(), (scaledWidth / 2) - (blockNameWidth / 2) + 8, scaledHeight / 2 + 10, 0xFFFFFFFF);
                }
            }

            if(mc.player.getMainHandItem().getItem() instanceof ProjectileWeaponItem
                    && !mc.player.isCreative() && !mc.player.isSpectator()
                    && !mc.player.isUnderWater() && !(mc.player.getAirSupply() < 300)) {
                int top = scaledHeight - 48;
                if(mc.player.getArmorValue() > 0) top = scaledHeight - 60;
                ItemStack itemstack = mc.player.getProjectile(mc.player.getMainHandItem());
                if(itemstack != ItemStack.EMPTY) {
                    Component nameAndCount = Component.translatable(itemstack.getHoverName().copy().append("(" + itemstack.getCount() + ")").getString());
                    guiGraphics.drawString(mc.font, nameAndCount, scaledWidth - 18 - mc.font.width(nameAndCount), top, 0xFFFFFFFF);
                }
            }

            int texX = 86;
            int texY = 121;
            int texWidth = 9;
            int texHeight = 9;
            if(!mc.player.isSpectator()) {
                if (mc.player.isCrouching()) {
                    texX = 98; // Seen crosshair
                    texWidth = 15;

                    if(!mc.player.canBeSeenAsEnemy()) {
                        texX = 114; // Unseen crosshair
                        texWidth = 13;
                    }
                }
            }
            guiGraphics.blit(RenderPipelines.GUI_TEXTURED, OVERLAY_ICONS, (scaledWidth - texWidth) / 2, (scaledHeight - texHeight) / 2, texX, texY, texWidth, texHeight, 256, 256);

            if (mc.options.attackIndicator().get() == AttackIndicatorStatus.CROSSHAIR) {
                float f = mc.player.getAttackStrengthScale(0.0F);
                boolean flag = false;
                if (mc.crosshairPickEntity != null && mc.crosshairPickEntity instanceof LivingEntity && f >= 1.0F) {
                    flag = mc.player.getCurrentItemAttackStrengthDelay() > 5.0F;
                    flag = flag & mc.crosshairPickEntity.isAlive();
                }

                int j = scaledHeight / 2 - 7 + 16;
                int k = scaledWidth / 2 - 8;
                if (flag) {
                    guiGraphics.blitSprite(RenderPipelines.GUI_TEXTURED, CROSSHAIR_ATTACK_INDICATOR_FULL_SPRITE, k, j, 16, 16);
                } else if (f < 1.0F) {
                    int l = (int)(f * 17.0F);
                    guiGraphics.blitSprite(RenderPipelines.GUI_TEXTURED, CROSSHAIR_ATTACK_INDICATOR_BACKGROUND_SPRITE, k, j, 16, 4);
                    guiGraphics.blitSprite(RenderPipelines.GUI_TEXTURED, CROSSHAIR_ATTACK_INDICATOR_PROGRESS_SPRITE, 16, 4, 0, 0, k, j, l, 4);
                }
            }
        }
    }

    public static class SkyrimXPBar implements GuiLayer
    {
        @Override
        public void render(GuiGraphics guiGraphics, DeltaTracker partialTick) {
            Minecraft mc = Minecraft.getInstance();
            Window window = mc.getWindow();
            int scaledWidth = window.getGuiScaledWidth();
            int scaledHeight = window.getGuiScaledHeight();

            final ResourceLocation EXPERIENCE_BAR_BACKGROUND_SPRITE = ResourceLocation.withDefaultNamespace("hud/experience_bar_background");
            final ResourceLocation EXPERIENCE_BAR_PROGRESS_SPRITE = ResourceLocation.withDefaultNamespace("hud/experience_bar_progress");

            if (mc.gameMode.hasExperience()) {
                int pX = guiGraphics.guiWidth() / 2 - 91;

                Profiler.get().popPush("expBar");
                int i = mc.player.getXpNeededForNextLevel();
                if (i > 0) {
                    int j = 182;
                    int k = (int)(mc.player.experienceProgress * 183.0F);
                    int l = guiGraphics.guiHeight() - 32 + 3;
                    guiGraphics.blitSprite(RenderPipelines.GUI_TEXTURED, EXPERIENCE_BAR_BACKGROUND_SPRITE, pX, l, 182, 5);
                    if (k > 0) {
                        guiGraphics.blitSprite(RenderPipelines.GUI_TEXTURED, EXPERIENCE_BAR_PROGRESS_SPRITE, 182, 5, 0, 0, pX, l, k, 5);
                    }
                }

                Profiler.get().pop();
                if (mc.player.experienceLevel > 0) {
                    Profiler.get().popPush("expLevel");
                    String s = mc.player.experienceLevel + "";
                    int i1 = (guiGraphics.guiWidth() - mc.font.width(s)) / 2;
                    int j1 = guiGraphics.guiHeight() - 31 - 4;
                    guiGraphics.drawString(mc.font, s, i1 + 1, j1, 0, false);
                    guiGraphics.drawString(mc.font, s, i1 - 1, j1, 0, false);
                    guiGraphics.drawString(mc.font, s, i1, j1 + 1, 0, false);
                    guiGraphics.drawString(mc.font, s, i1, j1 - 1, 0, false);
                    guiGraphics.drawString(mc.font, s, i1, j1, 8453920, false);
                    Profiler.get().pop();
                }
            }
        }
    }

    public static class SkyrimHealth implements GuiLayer
    {
        private final ResourceLocation OVERLAY_ICONS = ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, "textures/gui/overlay_icons.png");

        @Override
        public void render(GuiGraphics guiGraphics, DeltaTracker partialTick) {
            Minecraft mc = Minecraft.getInstance();
            Window window = mc.getWindow();
            int scaledWidth = window.getGuiScaledWidth();
            int scaledHeight = window.getGuiScaledHeight();

            if(mc.options.hideGui)
                return;

            float healthPercentage = mc.player.getHealth() / mc.player.getMaxHealth();

            // Fixed: Use integer math for pixel-perfect alignment
            int fillableWidth = 78; // Full fillable width
            int healthBarWidth = Math.round(fillableWidth * healthPercentage);

            // Center the remaining fill within the 78px area using integer math
            int emptySpace = fillableWidth - healthBarWidth;
            int healthBarStartX = (scaledWidth / 2 - 51) + 12 + (emptySpace / 2);
            int textureStartX = 11 + (emptySpace / 2);
            int v = 74;

            if(mc.player.hasEffect(MobEffects.WITHER)) {
                textureStartX = 11 + (emptySpace / 2);
                v = 90;
            } else if(mc.player.hasEffect(MobEffects.REGENERATION)) {
                textureStartX = 92 + (emptySpace / 2);
                v = 90;
            } else if(mc.player.hasEffect(MobEffects.POISON)) {
                textureStartX = 92 + (emptySpace / 2);
                v = 74;
            } else if(mc.player.isFullyFrozen()) {
                textureStartX = 92 + (emptySpace / 2);
                v = 90;
            }

            if(mc.player.level().getDifficulty() == Difficulty.HARD) {
                // Render background
                guiGraphics.blit(RenderPipelines.GUI_TEXTURED, OVERLAY_ICONS, scaledWidth / 2 - 51, scaledHeight - 46, 103, 48, 100, 16, 256, 256);

                // Render health bar fill (adjust Y for hard mode)
                if (healthBarWidth > 0) {
                    guiGraphics.blit(RenderPipelines.GUI_TEXTURED, OVERLAY_ICONS, healthBarStartX, scaledHeight - 40, textureStartX, v, healthBarWidth, 6, 256, 256);
                }
            } else {
                // Render background
                guiGraphics.blit(RenderPipelines.GUI_TEXTURED, OVERLAY_ICONS, scaledWidth / 2 - 51, scaledHeight - 40, 0, 54, 102, 10, 256, 256);

                // Render health bar fill
                if (healthBarWidth > 0) {
                    guiGraphics.blit(RenderPipelines.GUI_TEXTURED, OVERLAY_ICONS, healthBarStartX, scaledHeight - 38, textureStartX, v, healthBarWidth, 6, 256, 256);
                }
            }
        }
    }

    public static class SkyrimBossOverlay implements GuiLayer
    {
        private final ResourceLocation OVERLAY_ICONS = ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, "textures/gui/overlay_icons.png");

        @Override
        public void render(GuiGraphics guiGraphics, DeltaTracker partialTick) {
            Minecraft mc = Minecraft.getInstance();
            Window window = mc.getWindow();
            int scaledWidth = window.getGuiScaledWidth();
            int scaledHeight = window.getGuiScaledHeight();

            if(mc.options.hideGui)
                return;

            // Get the boss overlay from the vanilla GUI
            BossHealthOverlay bossOverlay = mc.gui.getBossOverlay();

            if (!bossOverlay.events.isEmpty()) {
                Profiler.get().push("skyrimBossHealth");

                // Position below compass (compass is at y=10 with height=14, so start at y=35 for some spacing)
                int startY = 28;
                int currentY = startY;

                for (LerpingBossEvent bossEvent : bossOverlay.events.values()) {
                    // Calculate boss health percentage
                    float healthPercentage = bossEvent.getProgress();

                    // Center the boss bar horizontally
                    int barX = (scaledWidth - 157) / 2; // 157 is the width of our boss bar background

                    // Render background at (0,17) with size (157,8)
                    guiGraphics.blit(RenderPipelines.GUI_TEXTURED, OVERLAY_ICONS, barX, currentY, 0, 17, 157, 8, 256, 256);

                    // Calculate health bar fill width (146 is the max fillable width)
                    int fillableWidth = 146;
                    int healthBarWidth = Math.round(fillableWidth * healthPercentage);

                    int emptySpace = fillableWidth - healthBarWidth;
                    int healthBarStartX = barX + 5 + (emptySpace / 2); // Start from center of empty space
                    int textureStartX = 5 + (emptySpace / 2); // Corresponding texture position

                    if (healthBarWidth > 0) {
                        int fillY = currentY + 2; // 2 pixels down from background

                        guiGraphics.blit(RenderPipelines.GUI_TEXTURED, OVERLAY_ICONS, healthBarStartX, fillY, textureStartX, 26, healthBarWidth, 4, 256, 256);
                    }

                    // Render boss name above the bar
                    Component bossName = bossEvent.getName();
                    int nameWidth = mc.font.width(bossName);
                    int nameX = (scaledWidth - nameWidth) / 2;
                    int nameY = currentY + 14; // 10 pixels below the bar

                    // left banner
                    guiGraphics.blit(RenderPipelines.GUI_TEXTURED, OVERLAY_ICONS, (scaledWidth / 2) - 3 - (41 + nameWidth / 2), nameY - 1, 0, 101, 41, 12, 256, 256);
                    // right banner
                    guiGraphics.blit(RenderPipelines.GUI_TEXTURED, OVERLAY_ICONS, (scaledWidth / 2) + 2 + nameWidth / 2, nameY - 1, 59, 101, 41, 12, 256, 256);

                    // bossName (fixed color - removed alpha of 0)
                    guiGraphics.drawString(mc.font, bossName, nameX, nameY, 0xFFC0C0C0);

                    // Move to next position for multiple bosses (bar height + name height + spacing)
                    currentY += 8 + 10 + 5; // 8 for bar, 10 for name, 5 for spacing

                    // Stop if we're getting too close to the bottom third of the screen
                    if (currentY >= scaledHeight / 3) {
                        break;
                    }
                }

                Profiler.get().pop();
            }
        }
    }

    // Fixed Stamina Bar - Right-aligned, shrinks from left with pixel-perfect alignment
    public static class SkyrimStamina implements GuiLayer
    {
        private final ResourceLocation OVERLAY_ICONS = ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, "textures/gui/overlay_icons.png");

        @Override
        public void render(GuiGraphics guiGraphics, DeltaTracker partialTick) {
            Minecraft mc = Minecraft.getInstance();
            Window window = mc.getWindow();
            int scaledWidth = window.getGuiScaledWidth();
            int scaledHeight = window.getGuiScaledHeight();

            if(mc.options.hideGui)
                return;

            // Reset positioning for right-side elements at the start of stamina rendering
            RightSideElementPositioner.resetHeight();

            // Check if vehicle health should be rendered first (it goes on top)
            boolean hasVehicleHealth = RightSideElementPositioner.shouldRenderVehicleHealth(mc);

            // Get position for stamina bar (accounting for vehicle health if present)
            int staminaY = RightSideElementPositioner.getNextPosition(scaledHeight, false);
            if (hasVehicleHealth) {
                staminaY = RightSideElementPositioner.getNextPosition(scaledHeight, true); // Skip vehicle health position
            }

            float staminaPercentage = mc.player.getFoodData().getFoodLevel() / 20.0f;

            // Fixed: Proper positioning with integer math for pixel-perfect alignment
            int backgroundX = scaledWidth - 120;
            int fillX = backgroundX + 12; // 12 pixel offset to fill area
            int fillY = staminaY + 2; // 2 pixel offset to fill area

            // Calculate stamina bar fill - shrinks from LEFT within the 78px fill area
            int fillableWidth = 78; // Full fillable width
            int staminaBarWidth = Math.round(fillableWidth * staminaPercentage);
            int emptySpace = fillableWidth - staminaBarWidth;
            int staminaBarStartX = fillX + emptySpace; // Start from right edge of empty space

            // Render background
            guiGraphics.blit(RenderPipelines.GUI_TEXTURED, OVERLAY_ICONS, backgroundX, staminaY, 0, 54, 102, 10, 256, 256);

            // Render stamina bar fill - shrinks from left
            if (staminaBarWidth > 0) {
                int textureStartX = 11 + emptySpace; // Corresponding texture position
                guiGraphics.blit(RenderPipelines.GUI_TEXTURED, OVERLAY_ICONS, staminaBarStartX, fillY, textureStartX, 82, staminaBarWidth, 6, 256, 256);
            }
        }
    }

    // Fixed Air Bar - Right-aligned, shrinks from left with pixel-perfect alignment
    public static class SkyrimAir implements GuiLayer
    {
        private final ResourceLocation OVERLAY_ICONS = ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, "textures/gui/overlay_icons.png");

        @Override
        public void render(GuiGraphics guiGraphics, DeltaTracker partialTick) {
            Minecraft mc = Minecraft.getInstance();
            Window window = mc.getWindow();
            int scaledWidth = window.getGuiScaledWidth();
            int scaledHeight = window.getGuiScaledHeight();

            if(mc.options.hideGui)
                return;

            Profiler.get().popPush("air");
            Player player = (Player)mc.getCameraEntity();
            int air = player.getAirSupply();

            if(RightSideElementPositioner.shouldRenderAir(mc)) {
                // Calculate position accounting for other right-side elements
                int airY = scaledHeight - 40; // Base position
                if (RightSideElementPositioner.shouldRenderVehicleHealth(mc)) {
                    airY -= 12; // Account for vehicle health bar
                }
                airY -= 12; // Account for stamina bar (always rendered)

                // Fixed: Proper positioning with integer math for pixel-perfect alignment
                int backgroundX = scaledWidth - 120;
                int fillX = backgroundX + 12; // 12 pixel offset to fill area
                int fillY = airY + 2; // 2 pixel offset to fill area

                // Calculate air bar fill - shrinks from LEFT within the 78px fill area
                float airPercentage = Math.max(0.0f, air / 300.0f); // Max air is 300, ensure not negative
                int fillableWidth = 78; // Full fillable width
                int airBarWidth = Math.round(fillableWidth * airPercentage);
                int emptySpace = fillableWidth - airBarWidth;
                int airBarStartX = fillX + emptySpace; // Start from right edge of empty space

                // Render background
                guiGraphics.blit(RenderPipelines.GUI_TEXTURED, OVERLAY_ICONS, backgroundX, airY, 0, 54, 102, 10, 256, 256);

                // Render air bar fill - shrinks from left
                if (airBarWidth > 0) {
                    int textureStartX = 173 + emptySpace; // Corresponding texture position
                    guiGraphics.blit(RenderPipelines.GUI_TEXTURED, OVERLAY_ICONS, airBarStartX, fillY, textureStartX, 66, airBarWidth, 6, 256, 256);
                }
            }
            Profiler.get().pop();
        }
    }

    // Fixed Armor Bar - Right-aligned, shrinks from left with pixel-perfect alignment
    public static class SkyrimArmorIcons implements GuiLayer
    {
        private final ResourceLocation OVERLAY_ICONS = ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, "textures/gui/overlay_icons.png");

        @Override
        public void render(GuiGraphics guiGraphics, DeltaTracker partialTick) {
            Minecraft mc = Minecraft.getInstance();
            Window window = mc.getWindow();
            int scaledWidth = window.getGuiScaledWidth();
            int scaledHeight = window.getGuiScaledHeight();

            if(mc.options.hideGui)
                return;

            Player player = mc.player;
            if (player != null && player.getArmorValue() > 0) {
                Profiler.get().popPush("armor");

                // Calculate position - RIGHT side, stacked with other bars
                int armorY = scaledHeight - 40; // Base position
                if (RightSideElementPositioner.shouldRenderVehicleHealth(mc)) {
                    armorY -= 12; // Account for vehicle health bar
                }
                armorY -= 12; // Account for stamina bar
                if (RightSideElementPositioner.shouldRenderAir(mc)) {
                    armorY -= 12; // Account for air bar (armor goes above air)
                }

                // Fixed: Proper positioning with integer math for pixel-perfect alignment
                int backgroundX = scaledWidth - 120;
                int fillX = backgroundX + 12; // 12 pixel offset to fill area
                int fillY = armorY + 2; // 2 pixel offset to fill area

                // Calculate armor bar fill - shrinks from LEFT within the 78px fill area
                float armorPercentage = player.getArmorValue() / 20.0f; // Max armor is 20
                int fillableWidth = 78; // Full fillable width
                int armorBarWidth = Math.round(fillableWidth * armorPercentage);
                int emptySpace = fillableWidth - armorBarWidth;
                int armorBarStartX = fillX + emptySpace; // Start from right edge of empty space

                // Render background
                guiGraphics.blit(RenderPipelines.GUI_TEXTURED, OVERLAY_ICONS, backgroundX, armorY, 0, 54, 102, 10, 256, 256);

                // Render armor bar fill - shrinks from left
                if (armorBarWidth > 0) {
                    int textureStartX = 173 + emptySpace; // Corresponding texture position
                    guiGraphics.blit(RenderPipelines.GUI_TEXTURED, OVERLAY_ICONS, armorBarStartX, fillY, textureStartX, 74, armorBarWidth, 6, 256, 256);
                }

                Profiler.get().pop();
            }
        }
    }

    // Fixed Vehicle Health Bar - Right-aligned, shrinks from left with pixel-perfect alignment
    public static class SkyrimVehicleHealth implements GuiLayer
    {
        private final ResourceLocation OVERLAY_ICONS = ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, "textures/gui/overlay_icons.png");

        @Override
        public void render(GuiGraphics guiGraphics, DeltaTracker partialTick) {
            Minecraft mc = Minecraft.getInstance();
            Window window = mc.getWindow();
            int scaledWidth = window.getGuiScaledWidth();
            int scaledHeight = window.getGuiScaledHeight();

            if(mc.options.hideGui)
                return;

            LivingEntity vehicle = getPlayerVehicleWithHealth(mc);
            if (vehicle != null) {
                int maxHearts = getVehicleMaxHearts(vehicle);
                if (maxHearts > 0) {
                    // Get the top position for vehicle health (it renders first on right side)
                    int vehicleY = RightSideElementPositioner.getNextPosition(scaledHeight, true);

                    float healthPercentage = vehicle.getHealth() / vehicle.getMaxHealth();

                    // Fixed: Proper positioning with integer math for pixel-perfect alignment
                    int backgroundX = scaledWidth - 120;
                    int fillX = backgroundX + 12; // 12 pixel offset to fill area
                    int fillY = vehicleY + 2; // 2 pixel offset to fill area

                    // Calculate vehicle health bar fill - shrinks from LEFT within the 78px fill area
                    int fillableWidth = 78; // Full fillable width
                    int healthBarWidth = Math.round(fillableWidth * healthPercentage);
                    int emptySpace = fillableWidth - healthBarWidth;
                    int healthBarStartX = fillX + emptySpace; // Start from right edge of empty space

                    // Render background
                    guiGraphics.blit(RenderPipelines.GUI_TEXTURED, OVERLAY_ICONS, backgroundX, vehicleY, 0, 54, 102, 10, 256, 256);

                    // Render vehicle health bar fill - shrinks from left
                    if (healthBarWidth > 0) {
                        int textureStartX = 92 + emptySpace; // Corresponding texture position
                        guiGraphics.blit(RenderPipelines.GUI_TEXTURED, OVERLAY_ICONS, healthBarStartX, fillY, textureStartX, 66, healthBarWidth, 6, 256, 256);
                    }
                }
            }
        }

        @Nullable
        private LivingEntity getPlayerVehicleWithHealth(Minecraft mc) {
            Player player = mc.player;
            if (player != null) {
                Entity entity = player.getVehicle();
                if (entity == null) {
                    return null;
                }
                if (entity instanceof LivingEntity livingEntity) {
                    return livingEntity;
                }
            }
            return null;
        }

        private int getVehicleMaxHearts(@Nullable LivingEntity vehicle) {
            if (vehicle != null && vehicle.showVehicleHealth()) {
                float f = vehicle.getMaxHealth();
                int i = (int)(f + 0.5F) / 2;
                if (i > 30) {
                    i = 30;
                }
                return i;
            } else {
                return 0;
            }
        }
    }

    public static class SkyrimCompass implements GuiLayer
    {
        private final ResourceLocation OVERLAY_ICONS = ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, "textures/gui/overlay_icons.png");

        @Override
        public void render(GuiGraphics guiGraphics, DeltaTracker partialTick) {
            Minecraft mc = Minecraft.getInstance();
            Window window = mc.getWindow();
            int scaledWidth = window.getGuiScaledWidth();

            if(mc.options.hideGui)
                return;

            guiGraphics.pose().pushMatrix();
            guiGraphics.blit(RenderPipelines.GUI_TEXTURED, OVERLAY_ICONS, scaledWidth / 2 - 110, 10, 0, 0, 221, 14, 256, 256);
            guiGraphics.pose().popMatrix();

            assert mc.player != null;
            float yaw = Mth.lerp(mc.getDeltaTracker().getRealtimeDeltaTicks(), mc.player.yHeadRotO, mc.player.yHeadRot) % 360;
            if (yaw < 0) yaw += 360;

            drawCardinalDirection(guiGraphics, yaw, 0, scaledWidth / 2, "S");
            drawCardinalDirection(guiGraphics, yaw, 90, scaledWidth / 2, "W");
            drawCardinalDirection(guiGraphics, yaw, 180, scaledWidth / 2, "N");
            drawCardinalDirection(guiGraphics, yaw, 270, scaledWidth / 2, "E");

            double playerPosX = Mth.lerp(mc.getDeltaTracker().getRealtimeDeltaTicks(), mc.player.xo, mc.player.getX());
            double playerPosY = Mth.lerp(mc.getDeltaTracker().getRealtimeDeltaTicks(), mc.player.yo, mc.player.getY());
            double playerPosZ = Mth.lerp(mc.getDeltaTracker().getRealtimeDeltaTicks(), mc.player.zo, mc.player.getZ());
            final float finalYaw = yaw;

            List<Mob> targetingEntities = mc.player.level().getEntitiesOfClass(Mob.class, mc.player.getBoundingBox().inflate(32)).stream().filter(Mob::isAggressive).collect(Collectors.toUnmodifiableList());
            for (LivingEntity entity : targetingEntities) {
                // Check player is out of target range
                if (!mc.player.closerThan(entity, 16.0D))
                    continue; // Use continue instead of return

                Vec3 a = new Vec3(playerPosX, playerPosY, playerPosZ);
                Vec3 b = entity.position();

                Vec2 angleYd = angleFromTarget(b, a);
                drawTargetIndicator(guiGraphics, finalYaw, angleYd.x, scaledWidth / 2);
            }
        }

        private static void drawCardinalDirection(GuiGraphics guiGraphics, float yaw, float angle, int xPos, String text) {
            float nDist = angleDistance(yaw, angle);
            if (Mth.abs(nDist) <= 90) {
                float nPos = xPos + nDist;
                guiGraphics.drawCenteredString(Minecraft.getInstance().font, text, (int)nPos, 13, 0xFFFFFFFF);
            }
        }

        private static Vec2 angleFromTarget(Vec3 targetPos, Vec3 playerPos) {
            double xd = targetPos.x - playerPos.x;
            double yd = targetPos.y - playerPos.y;
            double zd = targetPos.z - playerPos.z;
            return new Vec2((float) Math.toDegrees(-Math.atan2(xd, zd)), (float)yd);
        }

        private static float angleDistance(float yaw, float other) {
            float dist = other - yaw;
            if (dist > 0) return dist > 180 ? (dist - 360) : dist;
            else return dist < -180 ? (dist + 360) : dist;
        }

        private void drawTargetIndicator(GuiGraphics graphics, float yaw, float angle, int xPos) {
            float nDist = angleDistance(yaw, angle);
            if (Mth.abs(nDist) <= 90) {
                float nPos = xPos + nDist;
                graphics.blit(RenderPipelines.GUI_TEXTURED, OVERLAY_ICONS, (int)nPos-2, 15, 225, 5, 4, 4, 256, 256);
            }
        }
    }
}