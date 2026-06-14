package org.darkreaper.darkhack.modules;

import meteordevelopment.meteorclient.settings.EnumSetting;
import meteordevelopment.meteorclient.settings.Setting;
import meteordevelopment.meteorclient.settings.SettingGroup;
import meteordevelopment.meteorclient.settings.StringSetting;
import meteordevelopment.meteorclient.systems.modules.Module;
import meteordevelopment.meteorclient.utils.player.ChatUtils;
import net.minecraft.nbt.NbtCompound;
import org.darkreaper.darkhack.DarkHack;
import org.darkreaper.darkhack.utils.DownloadUtils;
import org.darkreaper.darkhack.utils.FileMang;
import org.darkreaper.darkhack.utils.doom.mochadoom.Engine;

import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.util.concurrent.*;

public class Doom extends Module {

    private final SettingGroup sgGeneral = settings.getDefaultGroup();

    // General

    private final Setting<Wad> iWadSetting = sgGeneral.add(new EnumSetting.Builder<Wad>()
        .name("IWAD")
        .description("Switches between different IWADs.")
        .defaultValue(Wad.DOOM)
        .build()
    );

    private final Setting<String> pWadSetting = sgGeneral.add(new StringSetting.Builder()
        .name("PWAD")
        .description("Lets you choose an PWAD (store them in meteor-client/mcstorm/doom/pwads)")
        .defaultValue("")
        .build()
    );

    // Constructor

    public Doom() {
        super(DarkHack.CATEGORY, "doom", "Lets you play DOOM from Minecraft (may crash on Windows/MacOS)");
        runInMainMenu = true;
    }

    @Override
    public Module fromTag(NbtCompound tag) {
        super.fromTag(tag);
        if (isActive()) toggle();
        return this;
    }

    @Override
    public void onActivate() {
        running = true;

        if (!FileMang.fileExists("doom/iwads/DOOM.WAD")
            || !FileMang.fileExists("doom/iwads/DOOM2.WAD")
            || !FileMang.fileExists("doom/iwads/FREEDOOM1.WAD")
            || !FileMang.fileExists("doom/iwads/FREEDOOM2.WAD")
            || !FileMang.fileExists("doom/iwads/PLUTONIA.WAD")
            || !FileMang.fileExists("doom/iwads/TNT.WAD"))
            DownloadUtils.downloadIWads(true);

        if (!FileMang.fileExists("doom/pwads/files must be all caps")) {
            FileMang.getDir().resolve("doom/pwads").toFile().mkdirs();
            FileMang.createFile("doom/pwads/files must be all caps");
        }

        Path dir = FileMang.getDir();
        String iWadPath = dir + File.separator + "doom" + File.separator + "iwads" + File.separator;
        String pWadPath = dir + File.separator + "doom" + File.separator + "pwads" + File.separator;

        String[] finalArgs;

        if (!pWadSetting.get().isBlank()) {
            if (pWadSetting.get().contains(".WAD")) pWadSetting.get().replace(".WAD", "");
            finalArgs = new String[]{"-iwad", iWadPath + iWadSetting.get().wadName + ".WAD", "-file", pWadPath + pWadSetting.get().toUpperCase() + ".WAD"};
        } else {
            finalArgs = new String[]{"-iwad", iWadPath + iWadSetting.get().wadName + ".WAD"};
        }

        executor.execute(() -> {
            while (running) {
                try {
                    Engine.main(finalArgs);
                } catch (IOException e) {
                    if (isActive()) toggle();
                    executor.shutdownNow();
                    ChatUtils.error("Doom failed to start!");
                    e.printStackTrace();
                    return;
                }
            }
        });
    }

    @Override
    public void onDeactivate() {
        running = false;
    }

    public enum Wad {
        DOOM("DOOM"),
        DOOM2("DOOM2"),
        FREEDOOM1("FREEDOOM1"),
        FREEDOOM2("FREEDOOM2"),
        PLUTONIA("PLUTONIA"),
        TNT("TNT");

        public final String wadName;

        Wad(String wadName) {
            this.wadName = wadName;
        }
    }

    public static boolean running = false;

    public static final ThreadPoolExecutor executor = (ThreadPoolExecutor) Executors.newFixedThreadPool(1);
}
