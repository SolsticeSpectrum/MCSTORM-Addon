package org.darkreaper.darkhack.modules;

import meteordevelopment.meteorclient.events.render.Render3DEvent;
import meteordevelopment.meteorclient.events.world.TickEvent;
import meteordevelopment.meteorclient.renderer.ShapeMode;
import meteordevelopment.meteorclient.settings.*;
import meteordevelopment.meteorclient.systems.modules.Module;
import meteordevelopment.meteorclient.utils.render.color.SettingColor;
import meteordevelopment.orbit.EventHandler;
import net.minecraft.block.BlockState;
import net.minecraft.block.LadderBlock;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;
import org.darkreaper.darkhack.DarkHack;
import org.darkreaper.darkhack.events.ClientMoveEvent;

import java.util.Comparator;

public class AutoParkour extends Module {

    private final SettingGroup sgGeneral = settings.getDefaultGroup();
    private final SettingGroup sgRender = settings.createGroup("Render");

    // General

    private final Setting<Boolean> autoSprintSetting = sgGeneral.add(new BoolSetting.Builder()
        .name("auto-sprint")
        .description("Automatically makes you sprint when jumping.")
        .defaultValue(true)
        .build()
    );

    private final Setting<Boolean> smartSetting = sgGeneral.add(new BoolSetting.Builder()
        .name("smart")
        .description("Tries to figure out what block you're jumping to then jumps to that block.")
        .defaultValue(true)
        .build()
    );

    private final Setting<Boolean> snapSetting = sgGeneral.add(new BoolSetting.Builder()
        .name("snap")
        .description("Snaps you to the target block to prevent you from overshooting it.")
        .defaultValue(false)
        .visible(smartSetting::get)
        .build()
    );

    // Render

    private final Setting<Boolean> highlightSetting = sgRender.add(new BoolSetting.Builder()
        .name("highlight")
        .description("Highlights the target block you're jumping to.")
        .defaultValue(false)
        .visible(smartSetting::get)
        .build()
    );

    private final Setting<ShapeMode> shapeMode = sgRender.add(new EnumSetting.Builder<ShapeMode>()
        .name("shape-mode")
        .description("How the shapes are rendered.")
        .defaultValue(ShapeMode.Both)
        .visible(highlightSetting::get)
        .build()
    );

    private final Setting<SettingColor> sideColor = sgRender.add(new ColorSetting.Builder()
        .name("side-color")
        .description("The side color.")
        .defaultValue(new SettingColor(255, 0, 250, 50))
        .visible(highlightSetting::get)
        .build()
    );

    private final Setting<SettingColor> lineColor = sgRender.add(new ColorSetting.Builder()
        .name("line-color")
        .description("The line color.")
        .defaultValue(new SettingColor(255, 0, 250, 255))
        .visible(highlightSetting::get)
        .build()
    );

    // Constructor

    public AutoParkour() {
        super(DarkHack.CATEGORY, "auto-parkour", "Makes you jump when you reach the edge of a block.");
    }

    @Override
    public void onDeactivate() {
        smartPos = null;
    }

    // Pre Tick Event

    @EventHandler
    private void onPreTick(TickEvent.Pre event) {
        if (smartPos != null) {
            if (mc.player.getY() - 0.5 < smartPos.getY() && mc.player.getVelocity().y < 0) {
                smartPos = null;
            }
        }

        if (!mc.player.isSneaking() && mc.player.isOnGround()) {
            smartPos = null;

            Box box = mc.player.getBoundingBox().offset(0, -0.51, 0);
            Iterable<VoxelShape> blockCollisions = mc.world.getBlockCollisions(mc.player, box);

            if (!blockCollisions.iterator().hasNext()) {
                if (autoSprintSetting.get() && !mc.player.isSprinting()) {
                    mc.player.setSprinting(true);
                    mc.player.networkHandler.sendPacket(
                        new ClientCommandC2SPacket(mc.player, ClientCommandC2SPacket.Mode.START_SPRINTING));
                }

                if (smartSetting.get()) {
                    Vec3d lookVec = mc.player.getPos().add(new Vec3d(0, 0, 3.5).rotateY(-(float) Math.toRadians(mc.player.getYaw())));

                    BlockPos nearestPos = BlockPos.streamOutwards(mc.player.getBlockPos().down(), 4, 1, 4)
                        .map(BlockPos::toImmutable)
                        .filter(pos -> (mc.world.isTopSolid(pos, mc.player) && !mc.world.getBlockCollisions(mc.player, new Box(pos.up(), pos.add(1, 3, 1))).iterator().hasNext())
                            || mc.world.getBlockState(pos).getBlock() instanceof LadderBlock
                            || mc.world.getBlockState(pos.up()).getBlock() instanceof LadderBlock)
                        .filter(pos -> mc.player.getPos().distanceTo(Vec3d.of(pos).add(0.5, 1, 0.5)) >= 1)
                        .filter(pos -> mc.player.getPos().distanceTo(Vec3d.of(pos).add(0.5, 1, 0.5)) <= 4.5 /* ? */)
                        .sorted(Comparator.comparing(pos -> pos.getSquaredDistance(lookVec)))
                        .findFirst().orElse(null);

                    if (nearestPos != null) {
                        smartPos = nearestPos;
                    }
                }

                mc.player.jump();
            }
        }
    }

    // Render 3D Event

    @EventHandler
    private void onRender3D(Render3DEvent event) {
        if (smartPos != null && snapSetting.get()) {
            BlockState state = mc.world.getBlockState(smartPos);
            VoxelShape shape = state.getCollisionShape(mc.world, smartPos);

            if (shape.isEmpty()) shape = VoxelShapes.cuboid(0, 0, 0, 1, 1, 1);
            Box box = shape.getBoundingBox();

            event.renderer.box(smartPos.getX() + box.minX, smartPos.getY() + box.minY, smartPos.getZ() + box.minZ, smartPos.getX() + box.maxX, smartPos.getY() + box.maxY, smartPos.getZ() + box.maxZ, sideColor.get(), lineColor.get(), shapeMode.get(), 0);
        }
    }

    // Client Move Event

    @EventHandler
    private void onClientMove(ClientMoveEvent event) {
        if (smartPos != null && smartSetting.get()) {
            if (!snapSetting.get()
                && (mc.player.getBoundingBox().maxX < smartPos.getX()
                || mc.player.getBoundingBox().minX > smartPos.getX() + 1
                || mc.player.getBoundingBox().maxZ < smartPos.getZ()
                || mc.player.getBoundingBox().minZ > smartPos.getZ() + 1)) {
                return;
            }

            double targetDiffX = (smartPos.getX() + 0.5) - mc.player.getX();
            double targetDiffZ = (smartPos.getZ() + 0.5) - mc.player.getZ();

            float targetYaw = (float) Math.toDegrees(Math.atan2(targetDiffZ, targetDiffX)) - 90F;

            double currentDiffX = (mc.player.getX() + event.getVec().x) - mc.player.getX();
            double currentDiffZ = (mc.player.getZ() + event.getVec().z) - mc.player.getZ();

            float currentYaw = (float) Math.toDegrees(Math.atan2(currentDiffZ, currentDiffX)) - 90F;

            event.setVec(event.getVec().rotateY(-(float) Math.toRadians(targetYaw - currentYaw)));
        }
    }

    private BlockPos smartPos = null;
}
