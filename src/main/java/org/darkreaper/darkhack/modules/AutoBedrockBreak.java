package org.darkreaper.darkhack.modules;

import meteordevelopment.meteorclient.events.entity.player.InteractBlockEvent;
import meteordevelopment.meteorclient.events.render.Render3DEvent;
import meteordevelopment.meteorclient.events.world.TickEvent;
import meteordevelopment.meteorclient.renderer.ShapeMode;
import meteordevelopment.meteorclient.settings.*;
import meteordevelopment.meteorclient.systems.modules.Module;
import meteordevelopment.meteorclient.utils.player.ChatUtils;
import meteordevelopment.meteorclient.utils.render.color.SettingColor;
import meteordevelopment.orbit.EventHandler;
import net.minecraft.block.BlockState;
import net.minecraft.block.PistonBlock;
import net.minecraft.item.Items;
import net.minecraft.network.packet.c2s.play.PlayerInteractBlockC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;
import org.darkreaper.darkhack.DarkHack;
import org.darkreaper.darkhack.utils.InventoryUtils;

public class AutoBedrockBreak extends Module {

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
        .defaultValue(new SettingColor(255, 0, 0, 50))
        .build()
    );

    private final Setting<SettingColor> lineColor = sgRender.add(new ColorSetting.Builder()
        .name("line-color")
        .description("The line color.")
        .defaultValue(new SettingColor(255, 0, 0, 255))
        .build()
    );

    // Constructor

    public AutoBedrockBreak() {
        super(DarkHack.CATEGORY, "auto-bedrock-break", "Automatically does the bedrock break exploit.");
    }

    @Override
    public void onDeactivate() {
        reset();
    }

    // Pre Tick Event

    @EventHandler
    private void onPreTick(TickEvent.Pre event) {
        if (pos != null) {
            switch (step) {
                case 0 -> {
                    if (!mc.world.isSpaceEmpty(new Box(pos.up(), pos.add(1, 8, 1)))) {
                        reset();
                        ChatUtils.error("Not enough empty space to break this block!");
                    } else if (InventoryUtils.getSlot(true, i -> mc.player.getInventory().getStack(i).getItem() == Items.PISTON) == -1) {
                        reset();
                        ChatUtils.error("Missing pistons!");
                    } else if (InventoryUtils.getSlot(true, i -> mc.player.getInventory().getStack(i).getItem() == Items.REDSTONE_BLOCK) == -1) {
                        reset();
                        ChatUtils.error("Missing a redstone block!");
                    } else if (InventoryUtils.getSlot(true, i -> mc.player.getInventory().getStack(i).getItem() == Items.TNT) == -1) {
                        reset();
                        ChatUtils.error("Missing TNT!");
                    } else if (InventoryUtils.getSlot(true, i -> mc.player.getInventory().getStack(i).getItem() == Items.LEVER) == -1) {
                        reset();
                        ChatUtils.error("Missing a lever!");
                    } else if (dirtyPlace(pos.up(3), InventoryUtils.getSlot(true, i -> mc.player.getInventory().getStack(i).getItem() == Items.REDSTONE_BLOCK), Direction.DOWN)) {
                        step++;
                    }
                }
                case 1 -> {
                    mc.player.networkHandler.sendPacket(
                        new PlayerMoveC2SPacket.Full(mc.player.getX(), mc.player.getY(), mc.player.getZ(), mc.player.getYaw(), 90, mc.player.isOnGround()));
                    step++;
                }
                case 2 -> {
                    if (dirtyPlace(pos.up(), InventoryUtils.getSlot(true, i -> mc.player.getInventory().getStack(i).getItem() == Items.PISTON), Direction.DOWN))
                        step++;
                }
                case 3 -> {
                    if (dirtyPlace(pos.up(7), InventoryUtils.getSlot(true, i -> mc.player.getInventory().getStack(i).getItem() == Items.TNT), Direction.DOWN))
                        step++;
                }
                case 4 -> {
                    if (dirtyPlace(pos.up(6), InventoryUtils.getSlot(true, i -> mc.player.getInventory().getStack(i).getItem() == Items.LEVER), Direction.UP))
                        step++;
                }
                case 5 -> {
                    if (dirtyPlace(pos.up(5), InventoryUtils.getSlot(true, i -> mc.player.getInventory().getStack(i).getItem() == Items.TNT), Direction.DOWN))
                        step++;
                }
                case 6 -> {
                    Vec3d leverCenter = Vec3d.ofCenter(pos.up(6));
                    if (mc.player.getEyePos().distanceTo(leverCenter) <= 4.75) {
                        mc.interactionManager.interactBlock(mc.player, Hand.MAIN_HAND, new BlockHitResult(leverCenter, Direction.DOWN, pos.up(6), false));
                        step++;
                    }
                }
                default -> {
                    if (mc.world.getBlockState(pos).isAir()
                        || mc.world.getBlockState(pos).getBlock() instanceof PistonBlock
                        || (mc.world.getBlockState(pos.up()).getBlock() instanceof PistonBlock
                        && mc.world.getBlockState(pos.up()).get(PistonBlock.FACING) != Direction.UP)) {
                        if (isActive()) toggle();
                        return;
                    }
                    if (step >= 82) {
                        mc.player.networkHandler.sendPacket(
                            new PlayerMoveC2SPacket.Full(mc.player.getX(), mc.player.getY(), mc.player.getZ(), mc.player.getYaw(), -90, mc.player.isOnGround()));
                    }
                    if (step > 84) {
                        Hand hand = InventoryUtils.selectSlot(true, i -> mc.player.getInventory().getStack(i).getItem() == Items.PISTON);
                        if (hand != null) {
                            mc.player.networkHandler.sendPacket(new PlayerInteractBlockC2SPacket(hand,
                                new BlockHitResult(Vec3d.ofBottomCenter(pos.up()), Direction.DOWN, pos.up(), false), 0));
                        }
                    }
                    step++;
                }
            }
        }
    }

    // Render 3D Event

    @EventHandler
    private void onRender3D(Render3DEvent event) {
        BlockHitResult hit = (BlockHitResult) mc.player.raycast(5, mc.getTickDelta(), false);
        BlockPos bp = hit.getBlockPos();

        BlockState state = mc.world.getBlockState(bp);
        VoxelShape shape = state.getOutlineShape(mc.world, bp);

        if (shape.isEmpty()) shape = VoxelShapes.cuboid(0, 0, 0, 1, 1, 1);
        Box box = shape.getBoundingBox();

        event.renderer.box(bp.getX() + box.minX, bp.getY() + box.minY, bp.getZ() + box.minZ, bp.getX() + box.maxX, bp.getY() + box.maxY, bp.getZ() + box.maxZ, sideColor.get(), lineColor.get(), shapeMode.get(), 0);
    }

    // Block Interact Event

    @EventHandler
    private void onBlockInteract(InteractBlockEvent event) {
        if (pos == null && !mc.world.isAir(event.result.getBlockPos())) {
            pos = event.result.getBlockPos();
            event.setCancelled(true);
        }
    }

    // Place Function

    private boolean dirtyPlace(BlockPos pos, int slot, Direction dir) {
        Vec3d hitPos = Vec3d.ofCenter(pos).add(dir.getOffsetX() * 0.5, dir.getOffsetY() * 0.5, dir.getOffsetZ() * 0.5);
        if (mc.player.getEyePos().distanceTo(hitPos) >= 4.75 || !mc.world.getOtherEntities(null, new Box(pos)).isEmpty()) return false;

        Hand hand = InventoryUtils.selectSlot(slot);
        if (hand != null) {
            mc.interactionManager.interactBlock(mc.player, hand, new BlockHitResult(hitPos, dir, pos, false));
            return true;
        }

        return false;
    }

    // Reset Function

    private void reset() {
        pos = null;
        step = 0;
    }

    private BlockPos pos;

    private int step;
}
