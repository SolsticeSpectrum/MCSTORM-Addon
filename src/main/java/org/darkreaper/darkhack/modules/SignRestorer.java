package org.darkreaper.darkhack.modules;

import com.google.gson.Gson;
import meteordevelopment.meteorclient.events.render.Render3DEvent;
import meteordevelopment.meteorclient.renderer.ShapeMode;
import meteordevelopment.meteorclient.settings.ColorSetting;
import meteordevelopment.meteorclient.settings.EnumSetting;
import meteordevelopment.meteorclient.settings.Setting;
import meteordevelopment.meteorclient.settings.SettingGroup;
import meteordevelopment.meteorclient.systems.modules.Module;
import meteordevelopment.meteorclient.utils.player.ChatUtils;
import meteordevelopment.meteorclient.utils.render.color.SettingColor;
import meteordevelopment.orbit.EventHandler;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;
import org.darkreaper.darkhack.DarkHack;
import org.darkreaper.darkhack.utils.FileMang;
import org.darkreaper.darkhack.utils.SignData;

import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;

public class SignRestorer extends Module {

    private final SettingGroup sgRender = settings.createGroup("Render");

    // Render

    private final Setting<ShapeMode> shapeMode = sgRender.add(new EnumSetting.Builder<ShapeMode>()
        .name("shape-mode")
        .description("How the shapes are rendered.")
        .defaultValue(ShapeMode.Both)
        .build()
    );

    private final Setting<SettingColor> sideColor = sgRender.add(new ColorSetting.Builder()
        .name("side-color")
        .description("The side color.")
        .defaultValue(new SettingColor(255, 255, 0, 50))
        .build()
    );

    private final Setting<SettingColor> lineColor = sgRender.add(new ColorSetting.Builder()
        .name("line-color")
        .description("The line color.")
        .defaultValue(new SettingColor(255, 255, 0, 255))
        .build()
    );

    // Constructor

    public SignRestorer() {
        super(DarkHack.CATEGORY, "sign-restorer", "Restores signs from signs.json");
    }

    @Override
    public void onActivate() {
        reloadSignData();
    }

    // Render 3D Event

    @EventHandler
    private void onRender3D(Render3DEvent event) {
        for (String key : signData.keySet()) {
            BlockPos bp = this.stringToBlockPos(key);
            BlockState state = mc.world.getBlockState(bp);
            VoxelShape shape = state.getOutlineShape(mc.world, bp);

            if (shape.isEmpty()) shape = VoxelShapes.cuboid(0, 0, 0, 1, 1, 1);
            Box box = shape.getBoundingBox();

            if (!signs.contains(state.getBlock())) {
                event.renderer.box(bp.getX() + box.minX, bp.getY() + box.minY, bp.getZ() + box.minZ, bp.getX() + box.maxX, bp.getY() + box.maxY, bp.getZ() + box.maxZ, sideColor.get(), lineColor.get(), shapeMode.get(), 0);
            }
        }
    }

    // Sign Data Reload Function

    public static void reloadSignData() {
        String fileData;
        try {
            Gson gson = new Gson();
            fileData = fetchFile();
            SignData[] signDataJson = gson.fromJson(fileData, SignData[].class);

            signData = new HashMap<>();

            for (SignData s : signDataJson) {
                if (s == null) continue;
                signData.put(s.coordinates, s);
            }
        } catch (Exception e) {
            ChatUtils.error("Couldn't reload sign data!");
            e.printStackTrace();
        }
    }

    // File Fetch Function

    public static String fetchFile() {
        if (!FileMang.fileExists("signs.json")) {
            FileMang.createFile("signs.json");
            FileMang.appendFile("signs.json", "[\n" + "  {\"coordinates\":\"0 64 0\",\"text\":[\"MCSTORM\",\"has been on top\",\"\",\"since 2021\"]}\n" + "  ]");
        }

        if (FileMang.readFile("signs.json").isEmpty()) {
            FileMang.appendFile("signs.json", "[\n" + "  {\"coordinates\":\"0 64 0\",\"text\":[\"MCSTORM\",\"has been on top\",\"\",\"since 2021\"]}\n" + "  ]");
        }

        String output = "";
        for (String line : FileMang.readFileLines("signs.json")) {
            output += line;
        }

        return output;
    }

    // Block Pos Function

    private BlockPos stringToBlockPos(String string) {
        String[] parts = string.split(" ");
        return new BlockPos(
            Integer.parseInt(parts[0]),
            Integer.parseInt(parts[1]),
            Integer.parseInt(parts[2])
        );
    }

    public static Map<String, SignData> signData = null;

    private final HashSet<Block> signs = new HashSet<>(Arrays.asList(
        Blocks.OAK_SIGN,
        Blocks.ACACIA_SIGN,
        Blocks.SPRUCE_SIGN,
        Blocks.JUNGLE_SIGN,
        Blocks.BIRCH_SIGN,
        Blocks.DARK_OAK_SIGN,
        Blocks.MANGROVE_SIGN,
        Blocks.WARPED_SIGN,
        Blocks.CRIMSON_SIGN,
        Blocks.OAK_WALL_SIGN,
        Blocks.ACACIA_WALL_SIGN,
        Blocks.SPRUCE_WALL_SIGN,
        Blocks.JUNGLE_WALL_SIGN,
        Blocks.BIRCH_WALL_SIGN,
        Blocks.DARK_OAK_WALL_SIGN,
        Blocks.MANGROVE_WALL_SIGN,
        Blocks.WARPED_WALL_SIGN,
        Blocks.CRIMSON_WALL_SIGN));
}
