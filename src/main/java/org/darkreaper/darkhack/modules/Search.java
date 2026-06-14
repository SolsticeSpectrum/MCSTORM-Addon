package org.darkreaper.darkhack.modules;

import com.google.common.collect.Sets;
import meteordevelopment.meteorclient.events.packets.PacketEvent;
import meteordevelopment.meteorclient.events.render.Render3DEvent;
import meteordevelopment.meteorclient.events.world.TickEvent;
import meteordevelopment.meteorclient.renderer.ShapeMode;
import meteordevelopment.meteorclient.settings.*;
import meteordevelopment.meteorclient.systems.modules.Module;
import meteordevelopment.meteorclient.utils.render.color.Color;
import meteordevelopment.orbit.EventHandler;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.network.packet.s2c.play.DisconnectS2CPacket;
import net.minecraft.network.packet.s2c.play.GameJoinS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerRespawnS2CPacket;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;
import org.darkreaper.darkhack.DarkHack;
import org.darkreaper.darkhack.utils.ChunkProcessor;
import org.darkreaper.darkhack.utils.FileMang;
import org.darkreaper.darkhack.utils.Utils;

import java.io.File;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class Search extends Module {

    private final SettingGroup sgGeneral = settings.getDefaultGroup();
    private final SettingGroup sgRender = settings.createGroup("Render");

    // General

    private final Setting<List<Block>> searchBlocks = sgGeneral.add(new BlockListSetting.Builder()
        .name("search-blocks")
        .description("Edit the Search blocks.")
        .defaultValue(Blocks.DIAMOND_ORE,
            Blocks.EMERALD_ORE,
            Blocks.DIAMOND_BLOCK,
            Blocks.EMERALD_BLOCK,
            Blocks.ANCIENT_DEBRIS)
        .build()
    );

    private final Setting<Boolean> logBlocks = sgGeneral.add(new BoolSetting.Builder()
        .name("log-blocks")
        .description("Saves all the found blocks in .minecraft/meteor-client/mcstorm/search/")
        .defaultValue(false)
        .build()
    );

    // Render

    private final Setting<Boolean> tracersSetting = sgRender.add(new BoolSetting.Builder()
        .name("tracers")
        .description("Renders a line from the player to all found blocks.")
        .defaultValue(false)
        .build()
    );

    private final Setting<Integer> tracerOpacity = sgRender.add(new IntSetting.Builder()
        .name("tracer-opacity")
        .description("How opaque should the tracers be.")
        .defaultValue(50)
        .min(0)
        .max(255)
        .sliderMax(255)
        .visible(tracersSetting::get)
        .build()
    );

    private final Setting<Boolean> advancedSetting = sgRender.add(new BoolSetting.Builder()
        .name("advanced")
        .description("Shows a more advanced outline on different types of shape blocks.")
        .defaultValue(true)
        .build()
    );

    private final Setting<ShapeMode> shapeMode = sgRender.add(new EnumSetting.Builder<ShapeMode>()
        .name("shape-mode")
        .description("How the shapes are rendered.")
        .defaultValue(ShapeMode.Both)
        .build()
    );

    private final Setting<Integer> lineOpacity = sgRender.add(new IntSetting.Builder()
        .name("line-opacity")
        .description("How opaque should the lines be.")
        .defaultValue(255)
        .min(0)
        .max(255)
        .sliderMax(255)
        .visible(() -> shapeMode.get() == ShapeMode.Both || shapeMode.get() == ShapeMode.Lines)
        .build()
    );

    private final Setting<Integer> boxOpacity = sgRender.add(new IntSetting.Builder()
        .name("box-opacity")
        .description("How opaque should the box be.")
        .defaultValue(10)
        .min(0)
        .max(255)
        .sliderMax(255)
        .visible(() -> shapeMode.get() == ShapeMode.Both || shapeMode.get() == ShapeMode.Sides)
        .build()
    );

    // Constructor

    public Search() {
        super(DarkHack.CATEGORY, "search", "Highlights certain blocks.");
    }

    @Override
    public void onActivate() {
        processor.start();
        logFile = "Search-" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss")) + ".log";
    }

    @Override
    public void onDeactivate() {
        foundBlocks.clear();
        prevBlockList.clear();
        processor.stop();
    }

    // Pre Tick Event

    @EventHandler
    private void onPreTick(TickEvent.Pre event) {
        Set<Block> blockList = new HashSet<>(searchBlocks.get());

        if (!prevBlockList.equals(blockList) || oldViewDistance != mc.options.getViewDistance().getValue()) {
            foundBlocks.clear();

            processor.submitAllLoadedChunks();

            prevBlockList = new HashSet<>(blockList);
            oldViewDistance = mc.options.getViewDistance().getValue();
        }
    }

    // Receive Packet Event

    @EventHandler
    private void onReceivePacket(PacketEvent.Receive event) {
        if (event.packet instanceof DisconnectS2CPacket
            || event.packet instanceof GameJoinS2CPacket
            || event.packet instanceof PlayerRespawnS2CPacket) {
            foundBlocks.clear();
            prevBlockList.clear();
            processor.restartExecutor();
        }
    }

    // Render 3D Event

    @EventHandler
    private void onRender3D(Render3DEvent event) {
        int i = 0;
        for (BlockPos bp : foundBlocks) {
            if (i > 3000) return;

            BlockState state = mc.world.getBlockState(bp);
            Color lineColor = Utils.getColorForBlock(state, bp, lineOpacity.get());
            VoxelShape shape = state.getOutlineShape(mc.world, bp);

            if (shape.isEmpty()) shape = VoxelShapes.cuboid(0, 0, 0, 1, 1, 1);

            Box box = shape.getBoundingBox();

            if (advancedSetting.get()) {
                if (shapeMode.get() == ShapeMode.Both || shapeMode.get() == ShapeMode.Lines) {
                    shape.forEachEdge((minX, minY, minZ, maxX, maxY, maxZ) -> event.renderer.line(bp.getX() + minX, bp.getY() + minY, bp.getZ() + minZ, bp.getX() + maxX, bp.getY() + maxY, bp.getZ() + maxZ, lineColor));
                }

                if (shapeMode.get() == ShapeMode.Both || shapeMode.get() == ShapeMode.Sides) {
                    for (Box b : shape.getBoundingBoxes()) {
                        event.renderer.box(bp.getX() + b.minX, bp.getY() + b.minY, bp.getZ() + b.minZ, bp.getX() + b.maxX, bp.getY() + b.maxY, bp.getZ() + b.maxZ, new Color(lineColor.r, lineColor.g, lineColor.b, boxOpacity.get()), lineColor, shapeMode.get(), 0);
                    }
                }
            } else {
                event.renderer.box(bp.getX() + box.minX, bp.getY() + box.minY, bp.getZ() + box.minZ, bp.getX() + box.maxX, bp.getY() + box.maxY, bp.getZ() + box.maxZ, new Color(lineColor.r, lineColor.g, lineColor.b, boxOpacity.get()), lineColor, shapeMode.get(), 0);
            }

            if (tracersSetting.get()) {
                // This is bad when bobbing is enabled!
                Vec3d lookVec = new Vec3d(0, 0, 75)
                    .rotateX(-(float) Math.toRadians(mc.gameRenderer.getCamera().getPitch()))
                    .rotateY(-(float) Math.toRadians(mc.gameRenderer.getCamera().getYaw()))
                    .add(mc.cameraEntity.getEyePos());

                event.renderer.line(lookVec.x, lookVec.y, lookVec.z, bp.getX() + 0.5, bp.getY() + 0.5, bp.getZ() + 0.5, new Color(lineColor.r, lineColor.g, lineColor.b, tracerOpacity.get()));
            }

            i++;
        }
    }

    private String logFile;

    private final Set<BlockPos> foundBlocks = Sets.newConcurrentHashSet();

    private Set<Block> prevBlockList = new HashSet<>();

    private int oldViewDistance = -1;

    // Chunk Processor

    private final ChunkProcessor processor = new ChunkProcessor(1,
        (cp, chunk) -> {
            if (foundBlocks.size() > 1000000) return;

            boolean log = logBlocks.get();
            StringBuilder logBuilder = new StringBuilder();

            for (int x = 0; x < 16; x++) {
                for (int y = mc.world.getBottomY(); y < mc.world.getTopY(); y++) {
                    for (int z = 0; z < 16; z++) {
                        BlockPos pos = new BlockPos(cp.getStartX() + x, y, cp.getStartZ() + z);
                        BlockState state = chunk.getBlockState(pos);
                        if (searchBlocks.get().contains(state.getBlock())) {
                            foundBlocks.add(pos);
                            if (log) {
                                logBuilder
                                    .append('[')
                                    .append(LocalDateTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss")))
                                    .append("] {")
                                    .append(pos.toShortString()).append("} ")
                                    .append(state);

                                BlockEntity be = mc.world.getBlockEntity(pos);
                                if (be != null) {
                                    logBuilder
                                        .append(" BlockEntity")
                                        .append(be.createNbt().asString());
                                }

                                logBuilder.append('\n');
                            }
                        }
                    }
                }
            }

            if (logBuilder.length() != 0) {
                FileMang.createFile("search/" + logFile);
                FileMang.appendFile("search/" + logFile, logBuilder.toString());
            }
        },
        (cp, chunk) ->
            foundBlocks.removeIf(pos
                -> pos.getX() >= cp.getStartX()
                && pos.getX() <= cp.getEndX()
                && pos.getZ() >= cp.getStartZ()
                && pos.getZ() <= cp.getEndZ()),
        (pos, state) -> {
            if (searchBlocks.get().contains(state.getBlock())) {
                foundBlocks.add(pos);
            } else {
                foundBlocks.remove(pos);
            }
        });
}
