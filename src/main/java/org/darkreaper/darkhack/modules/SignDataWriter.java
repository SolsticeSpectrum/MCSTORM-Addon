package org.darkreaper.darkhack.modules;

import meteordevelopment.meteorclient.events.world.TickEvent;
import meteordevelopment.meteorclient.settings.IntSetting;
import meteordevelopment.meteorclient.settings.Setting;
import meteordevelopment.meteorclient.settings.SettingGroup;
import meteordevelopment.meteorclient.systems.modules.Module;
import meteordevelopment.meteorclient.utils.player.ChatUtils;
import meteordevelopment.orbit.EventHandler;
import net.minecraft.block.entity.SignBlockEntity;
import net.minecraft.util.math.BlockPos;
import org.darkreaper.darkhack.DarkHack;
import org.darkreaper.darkhack.utils.FileMang;

import java.util.List;

public class SignDataWriter extends Module {

    private final SettingGroup sgGeneral = settings.getDefaultGroup();

    // General

    private final Setting<Integer> radiusSetting = sgGeneral.add(new IntSetting.Builder()
        .name("radius")
        .description("The radius where the signs should be searched for.")
        .defaultValue(15)
        .min(0)
        .max(30)
        .sliderMax(30)
        .build()
    );

    // Constructor

    public SignDataWriter() {
        super(DarkHack.CATEGORY, "sign-data-writer", "Searches for signs around the player and saves the data to a JSON file.");
    }

    @Override
    public void onActivate() {
        if (FileMang.fileExists("signs.json")) FileMang.deleteFile("signs.json");
        FileMang.createFile("signs.json");
        FileMang.appendFile("signs.json", "[");
    }

    @Override
    public void onDeactivate() {
        FileMang.appendFile("signs.json", "  {\"coordinates\":\"0 64 0\",\"text\":[\"MCSTORM\",\"has been on top\",\"\",\"since 2021\"]}");

        FileMang.appendFile("signs.json", "  ]");
        ChatUtils.info("Saved signs data as: signs.json");
    }

    // Pre Tick Event

    @EventHandler
    private void onPreTick(TickEvent.Pre event) {
        if (mc.player.age % 20 != 0) return;

        int range = radiusSetting.get();
        int playerX = (int) mc.player.getX();
        int playerY = (int) mc.player.getY();
        int playerZ = (int) mc.player.getZ();

        List<String> existingLines = FileMang.readFileLines("signs.json");

        for (int x = playerX - range; x <= playerX + range; x++) {
            for (int y = playerY - range; y <= playerY + range; y++) {
                for (int z = playerZ - range; z <= playerZ + range; z++) {
                    if (mc.world.getBlockEntity(new BlockPos(x, y, z)) instanceof SignBlockEntity sign) {
                        String coordinates = x + " " + y + " " + z;
                        boolean alreadyExists = false;

                        for (String line : existingLines) {
                            if (line.contains(coordinates)) {
                                alreadyExists = true;
                                break;
                            }
                        }

                        if (alreadyExists) break;

                        StringBuilder builder = new StringBuilder();

                        builder.append("  {\"coordinates\":\"" + coordinates + "\",\"text\":[\""
                            + sign.getTextOnRow(0, false).getString() + "\",\""
                            + sign.getTextOnRow(1, false).getString() + "\",\""
                            + sign.getTextOnRow(2, false).getString() + "\",\""
                            + sign.getTextOnRow(3, false).getString() + "\"]},");

                        FileMang.appendFile("signs.json", builder.toString());
                    }
                }
            }
        }
    }
}
