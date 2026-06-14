package org.darkreaper.darkhack.modules;

import com.mojang.authlib.minecraft.BanDetails;
import it.unimi.dsi.fastutil.booleans.BooleanConsumer;
import meteordevelopment.meteorclient.gui.GuiThemes;
import meteordevelopment.meteorclient.settings.*;
import meteordevelopment.meteorclient.systems.modules.Module;
import meteordevelopment.meteorclient.utils.player.ChatUtils;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.Bans;
import net.minecraft.util.Util;
import org.darkreaper.darkhack.DarkHack;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

public class BanScreen extends Module {

    private final SettingGroup sgGeneral = settings.getDefaultGroup();

    // General

    private final Setting<Reason> banDetails = sgGeneral.add(new EnumSetting.Builder<Reason>()
        .name("ban-reason")
        .description("Switches between different reasons.")
        .defaultValue(Reason.HateSpeech)
        .build()
    );

    private final Setting<Double> durationSetting = sgGeneral.add(new DoubleSetting.Builder()
        .name("duration")
        .description("Duration of ban in days (0 = permanent)")
        .defaultValue(0)
        .min(0)
        .max(2000)
        .sliderMax(2000)
        .build()
    );

    // Constructor

    public BanScreen() {
        super(DarkHack.CATEGORY, "ban-screen", "Gives you fake ban.");
        runInMainMenu = true;
    }

    @Override
    public void onActivate() {
        BanDetails details = new BanDetails(UUID.randomUUID(), durationSetting.get().equals(0D) ?
            null : Instant.now().plus(durationSetting.get().longValue() - 1, ChronoUnit.DAYS),
            banDetails.get().reasonId, null);

        if (GuiThemes.get() != null) mc.setScreen(Bans.createBanScreen(consumer, details));
    }

    // Consumer

    public static void consumer(boolean consumed) {
        if (consumed) {
            try {
                Util.getOperatingSystem().open("https://aka.ms/mcjavamoderation");
            } catch (Exception e) {
                ChatUtils.error("Couldn't open https://aka.ms/mcjavamoderation");
                e.printStackTrace();
            }
        } else {
            MinecraftClient.getInstance().setScreen(null);
            accept = true;
        }
    }

    // Duration

    public double duration() {
        return durationSetting.get();
    }

    // Details

    public Reason details() {
        return banDetails.get();
    }

    public enum Reason {
        HateSpeech("5"),
        Terrorism("16"),
        ChildAbuse("17"),
        Threat("18"),
        IntimateImaginary("19"),
        Harassment("21"),
        Defamation("27"),
        SelfHarm("31"),
        Drugs("29");

        public final String reasonId;

        Reason(String reasonId) {
            this.reasonId = reasonId;
        }
    }

    public static final BooleanConsumer consumer = BanScreen::consumer;

    public static boolean accept = false;
}
