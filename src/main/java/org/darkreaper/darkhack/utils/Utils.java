package org.darkreaper.darkhack.utils;

import meteordevelopment.meteorclient.utils.render.color.Color;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.network.packet.c2s.play.VehicleMoveC2SPacket;
import net.minecraft.util.math.BlockPos;

public class Utils {

    public static Color getColorForBlock(BlockState state, BlockPos pos, int lineOpacity) {
        if (state.getBlock() == Blocks.NETHER_PORTAL) return new Color(107, 0, 209, 50);

        int color = state.getMapColor(mc.world, pos).color;
        return new Color((color & 0xff0000) >> 16, (color & 0xff00) >> 8, color & 0xff, lineOpacity);
    }

    private static void sendPackets(int packetsRequired) {
        for (int i = 0; i < packetsRequired; i++) {
            if (mc.player.hasVehicle()) {
                Entity vehicle = mc.player.getVehicle();
                vehicle.setNoGravity(true);
                mc.player.networkHandler.sendPacket(new VehicleMoveC2SPacket(vehicle));
                vehicle.setNoGravity(false);
            } else {
                mc.player.networkHandler.sendPacket(new PlayerMoveC2SPacket.Full(mc.player.getX(), mc.player.getY(), mc.player.getZ(), mc.player.getYaw(), mc.player.getPitch(), true));
            }
        }
    }

    public static void playerMove(double x, double y, double z) {
        if (mc.player.hasVehicle()) {
            Entity vehicle = mc.player.getVehicle();
            vehicle.setNoGravity(true);
            vehicle.setPosition(x, y, z);
            mc.player.networkHandler.sendPacket(new VehicleMoveC2SPacket(vehicle));
            vehicle.setNoGravity(false);
        } else {
            mc.player.networkHandler.sendPacket(new PlayerMoveC2SPacket.Full(x, y, z, mc.player.getYaw(), mc.player.getPitch(), true));
            mc.player.setPosition(x, y, z);
        }
    }

    private static final MinecraftClient mc = MinecraftClient.getInstance();
}
