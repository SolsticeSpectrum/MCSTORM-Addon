package org.darkreaper.darkhack.modules;

import meteordevelopment.meteorclient.events.packets.PacketEvent;
import meteordevelopment.meteorclient.events.render.Render3DEvent;
import meteordevelopment.meteorclient.events.world.TickEvent;
import meteordevelopment.meteorclient.renderer.*;
import meteordevelopment.meteorclient.settings.*;
import meteordevelopment.meteorclient.systems.modules.Module;
import meteordevelopment.meteorclient.utils.render.color.SettingColor;
import meteordevelopment.orbit.EventHandler;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.Material;
import net.minecraft.network.packet.s2c.play.DisconnectS2CPacket;
import net.minecraft.network.packet.s2c.play.GameJoinS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerRespawnS2CPacket;
import net.minecraft.util.math.*;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.event.listener.VibrationListener;
import org.darkreaper.darkhack.DarkHack;
import org.darkreaper.darkhack.utils.ChunkProcessor;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
public class SculkEsp extends Module {

    private final SettingGroup sgGeneral = settings.getDefaultGroup();
    private final SettingGroup sgRender = settings.createGroup("Render");

    // General

    private final Setting<Integer> radiusSetting = sgGeneral.add(new IntSetting.Builder()
        .name("radius")
        .description("The radius around where it should scan for shriekers.")
        .defaultValue(15)
        .min(0)
        .max(20)
        .sliderMax(20)
        .build()
    );

    // Render

    private final Setting<SettingColor> lineColor = sgRender.add(new ColorSetting.Builder()
        .name("line-color")
        .description("The line color.")
        .defaultValue(new SettingColor(255, 255, 255, 100))
        .build()
    );

    // Constructor

    public SculkEsp() {
        super(DarkHack.CATEGORY, "sculk-esp", "Shows you where you shouldn't stand around sculk sensors.");
    }

    @Override
    public void onActivate() {
        processor.start();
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
        if (mc.player.age % 200 != 0) return;

        Set<BlockPos> blockList = new HashSet<>(foundBlocks);

        for (BlockPos pos : BlockPos.iterate(mc.player.getBlockPos().add(-64, -64, -64), mc.player.getBlockPos().add(64, 64, 64))) {
            if (mc.world.getBlockState(pos).getMaterial() == Material.WOOL && !blockList.contains(pos)) {
                reset(blockList);
                return;
            }
        }

        if (!prevBlockList.equals(blockList) || oldViewDistance != mc.options.getViewDistance().getValue()) reset(blockList);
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
        Set<BlockPos> blocksToRender = new HashSet<>(foundBlocks);

        mesh.depthTest = true;
        mesh.begin();

        for (BlockPos bp : blocksToRender) {
            BlockState state = mc.world.getBlockState(bp);
            VoxelShape shape = state.getOutlineShape(mc.world, bp).getFace(Direction.UP);

            if (shape.isEmpty()) continue;

            Box box = shape.getBoundingBox();

            mesh.line(
                mesh.vec3(bp.getX() + box.minX, bp.getY() + box.maxY + 0.0075, bp.getZ() + box.minZ).color(lineColor.get()).next(),
                mesh.vec3(bp.getX() + box.minX, bp.getY() + box.maxY + 0.0075, bp.getZ() + box.maxZ).color(lineColor.get()).next()
            );

            mesh.line(
                mesh.vec3(bp.getX() + box.minX, bp.getY() + box.maxY + 0.0075, bp.getZ() + box.minZ).color(lineColor.get()).next(),
                mesh.vec3(bp.getX() + box.maxX, bp.getY() + box.maxY + 0.0075, bp.getZ() + box.minZ).color(lineColor.get()).next()
            );

            mesh.line(
                mesh.vec3(bp.getX() + box.maxX, bp.getY() + box.maxY + 0.0075, bp.getZ() + box.minZ).color(lineColor.get()).next(),
                mesh.vec3(bp.getX() + box.maxX, bp.getY() + box.maxY + 0.0075, bp.getZ() + box.maxZ).color(lineColor.get()).next()
            );

            mesh.line(
                mesh.vec3(bp.getX() + box.maxX, bp.getY() + box.maxY + 0.0075, bp.getZ() + box.maxZ).color(lineColor.get()).next(),
                mesh.vec3(bp.getX() + box.minX, bp.getY() + box.maxY + 0.0075, bp.getZ() + box.maxZ).color(lineColor.get()).next()
            );

            mesh.line(
                mesh.vec3(bp.getX() + box.maxX, bp.getY() + box.maxY + 0.0075, bp.getZ() + box.maxZ).color(lineColor.get()).next(),
                mesh.vec3(bp.getX() + box.minX, bp.getY() + box.maxY + 0.0075, bp.getZ() + box.minZ).color(lineColor.get()).next()
            );
        }

        mesh.end();
        mesh.render(event.matrices);
    }

    private final Set<BlockPos> foundBlocks = ConcurrentHashMap.newKeySet();

    private Set<BlockPos> prevBlockList = new HashSet<>();

    private int oldViewDistance = -1;

    private final Mesh mesh = new ShaderMesh(Shaders.POS_COLOR, DrawMode.Lines, Mesh.Attrib.Vec3, Mesh.Attrib.Color);

    // Reset Function

    private void reset(Set<BlockPos> blockList) {
        foundBlocks.clear();
        processor.submitAllLoadedChunks();
        prevBlockList = new HashSet<>(blockList);
        oldViewDistance = mc.options.getViewDistance().getValue();
    }

    // Chunk Processor

    private final ChunkProcessor processor = new ChunkProcessor(1,
        (cp, chunk) -> {
            int dist = radiusSetting.get();
            int radius = 8;

            for (BlockPos shriekerPos : BlockPos.iterateOutwards(mc.player.getBlockPos(), dist, dist, dist)) {
                if (!mc.world.isInBuildLimit(shriekerPos.down()) || mc.world.getBlockState(shriekerPos).getBlock() != Blocks.SCULK_SHRIEKER) continue;

                for (BlockPos sensorPos : BlockPos.iterateOutwards(shriekerPos, radius, radius, radius)) {
                    if (!sensorPos.isWithinDistance(shriekerPos, radius)) continue;
                    if (mc.world.getBlockState(sensorPos).getBlock() != Blocks.SCULK_SENSOR) continue;

                    for (BlockPos dangerSpot : BlockPos.iterateOutwards(sensorPos, radius, radius, radius)) {
                        if (!dangerSpot.isWithinDistance(sensorPos, radius)) continue;

                        BlockState state = mc.world.getBlockState(dangerSpot);
                        Block block = state.getBlock();
                        VoxelShape shape = state.getOutlineShape(mc.world, dangerSpot);

                        HashSet<Block> blocks = new HashSet<>();

                        if (!Block.isFaceFullSquare(shape, Direction.UP)
                            || block.isTransparent(state, mc.world, dangerSpot))
                            blocks.add(block);

                        if (mc.world.getBlockState(dangerSpot).isAir()) continue;
                        if (!mc.world.getBlockState(dangerSpot.up(1)).isAir()) continue;
                        if (mc.world.getBlockState(dangerSpot).getBlock() == Blocks.SCULK_SHRIEKER) continue;

                        if (blocks.contains(block)) {
                            dangerSpot = dangerSpot.down();
                            if (mc.world.getBlockState(dangerSpot).getBlock() == block) continue;
                        }

                        if (VibrationListener.isOccluded(mc.world, new Vec3d(sensorPos.getX(), sensorPos.getY(), sensorPos.getZ()),
                            new Vec3d(dangerSpot.getX(),dangerSpot.getY(),dangerSpot.getZ()))) continue;

                        foundBlocks.add(dangerSpot.toImmutable());
                    }
                }
            }
        },
        (cp, chunk) -> {},
        (pos, state) -> {});
}
