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
import net.minecraft.network.packet.s2c.play.DisconnectS2CPacket;
import net.minecraft.network.packet.s2c.play.GameJoinS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerRespawnS2CPacket;
import net.minecraft.registry.tag.FluidTags;
import net.minecraft.util.math.*;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;
import org.darkreaper.darkhack.DarkHack;
import org.darkreaper.darkhack.utils.ChunkProcessor;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
public class FarmEsp extends Module {

    private final SettingGroup sgGeneral = settings.getDefaultGroup();
    private final SettingGroup sgRender = settings.createGroup("Render");

    // General

    private final Setting<Integer> radiusSetting = sgGeneral.add(new IntSetting.Builder()
        .name("radius")
        .description("The radius around where it should scan for water.")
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

    private final Setting<Boolean> renderPath = sgRender.add(new BoolSetting.Builder()
        .name("render-path")
        .description("Render path blocks.")
        .defaultValue(false)
        .build()
    );

    private final Setting<Boolean> renderFarmland = sgRender.add(new BoolSetting.Builder()
        .name("render-farmland")
        .description("Render tilled farmland.")
        .defaultValue(false)
        .build()
    );

    private final Setting<Boolean> renderTranslucent = sgRender.add(new BoolSetting.Builder()
        .name("render-translucent")
        .description("Render blocks that have translucent blocks above them.")
        .defaultValue(false)
        .build()
    );

    // Constructor

    public FarmEsp() {
        super(DarkHack.CATEGORY, "farm-esp", "Shows you blocks that you should till around water.");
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
            if (!blockList.contains(pos)) {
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

            if (shape.isEmpty()) shape = VoxelShapes.cuboid(0, 0, 0, 1, 0.9375, 1);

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
            int range = 4;

            for (BlockPos waterPos : BlockPos.iterateOutwards(mc.player.getBlockPos(), dist, dist, dist)) {
                if (!mc.world.isInBuildLimit(waterPos.down()) || !mc.world.getBlockState(waterPos).getFluidState().isIn(FluidTags.WATER)) continue;

                for (int dx = -range; dx <= range; dx++) {
                    for (int dy = -1; dy <= 0; dy++) {
                        for (int dz = -range; dz <= range; dz++) {
                            BlockPos nearbyPos = waterPos.add(dx, dy, dz);
                            nearbyPos.add(waterPos.add(dx, -1, dz));
                            BlockState state = mc.world.getBlockState(nearbyPos);
                            Block block = state.getBlock();

                            if ((block == Blocks.DIRT || block == Blocks.GRASS_BLOCK || block == Blocks.COARSE_DIRT || block == Blocks.ROOTED_DIRT
                                || (renderPath.get() && block == Blocks.DIRT_PATH) || (renderFarmland.get() && block == Blocks.FARMLAND))
                                && (mc.world.isAir(nearbyPos.up())
                                || (renderTranslucent.get() && mc.world.getBlockState(nearbyPos.up()).isTransparent(mc.world, nearbyPos.up())))) {
                                foundBlocks.add(nearbyPos.toImmutable());
                            }
                        }
                    }
                }
            }
        },
        (cp, chunk) -> {},
        (pos, state) -> {});
}
