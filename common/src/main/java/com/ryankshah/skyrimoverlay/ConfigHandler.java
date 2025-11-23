package com.ryankshah.skyrimoverlay;

import com.ryankshah.skyrimoverlay.util.Lazy;
import com.ryankshah.skyrimoverlay.util.Signal;
import net.neoforged.neoforge.common.ModConfigSpec;
import org.apache.commons.lang3.text.WordUtils;
import org.apache.commons.lang3.tuple.Pair;

import java.util.Arrays;
import java.util.stream.Collectors;

public class ConfigHandler
{
    public static final Common COMMON;
    public static final ModConfigSpec COMMON_SPEC;
    public static final Client CLIENT;
    public static final ModConfigSpec CLIENT_SPEC;
    public static final Signal<Lazy<?>> RELOAD = new Signal<>(Lazy::reset);

    static {
        final Pair<Common, ModConfigSpec> specPair = new ModConfigSpec.Builder().configure(Common::new);
        COMMON_SPEC = specPair.getRight();
        COMMON = specPair.getLeft();
    }

    static {
        final Pair<Client, ModConfigSpec> specPair = new ModConfigSpec.Builder().configure(Client::new);
        CLIENT_SPEC = specPair.getRight();
        CLIENT = specPair.getLeft();
    }

    public static void onReload() {
        RELOAD.run();
    }

    // GUI overlay toggle methods
    public static boolean showCompass() { return CLIENT.showCompass.get(); }
    public static boolean showHealth() { return CLIENT.showHealth.get(); }
    public static boolean showStamina() { return CLIENT.showStamina.get(); }
    public static boolean showArmor() { return CLIENT.showArmor.get(); }
    public static boolean showAir() { return CLIENT.showAir.get(); }
    public static boolean showCrosshair() { return CLIENT.showCrosshair.get(); }
    public static boolean showVehicleHealth() { return CLIENT.showVehicleHealth.get(); }
    public static boolean showXPBar() { return CLIENT.showXPBar.get(); }
    public static boolean showBossOverlay() { return CLIENT.showBossOverlay.get(); }

    public static class Common {

        public Common(ModConfigSpec.Builder builder) {
        }

        @SuppressWarnings("deprecation")
        private String getPrettyValueName(Object value) {
            return Arrays.stream(value.toString().toLowerCase().split("_"))
                    .map(WordUtils::capitalize)
                    .collect(Collectors.joining());
        }
    }

    public static class Client {
        // GUI overlay toggles
        public final ModConfigSpec.BooleanValue showCompass;
        public final ModConfigSpec.BooleanValue showHealth;
        public final ModConfigSpec.BooleanValue showStamina;
        public final ModConfigSpec.BooleanValue showArmor;
        public final ModConfigSpec.BooleanValue showAir;
        public final ModConfigSpec.BooleanValue showCrosshair;
        public final ModConfigSpec.BooleanValue showVehicleHealth;
        public final ModConfigSpec.BooleanValue showXPBar;
        public final ModConfigSpec.BooleanValue showBossOverlay;

        public Client(ModConfigSpec.Builder builder) {
            builder.push("gui_overlays");
            showCompass = builder.comment("Show Skyrim Compass Overlay").define("showCompass", true);
            showHealth = builder.comment("Show Skyrim Health Overlay").define("showHealth", true);
            showStamina = builder.comment("Show Skyrim Stamina Overlay").define("showStamina", true);
            showArmor = builder.comment("Show Skyrim Armor Icons Overlay").define("showArmor", true);
            showAir = builder.comment("Show Skyrim Air Overlay").define("showAir", true);
            showCrosshair = builder.comment("Show Skyrim Crosshair Overlay").define("showCrosshair", true);
            showVehicleHealth = builder.comment("Show Skyrim Vehicle Health Overlay").define("showVehicleHealth", true);
            showXPBar = builder.comment("Show Skyrim XP Bar Overlay").define("showXPBar", true);
            showBossOverlay = builder.comment("Show Skyrim Boss Bar Overlay").define("showBossOverlay", true);
            builder.pop();
        }

        @SuppressWarnings("deprecation")
        private String getPrettyValueName(Object value) {
            return Arrays.stream(value.toString().toLowerCase().split("_"))
                    .map(WordUtils::capitalize)
                    .collect(Collectors.joining());
        }
    }
}