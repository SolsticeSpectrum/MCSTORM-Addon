package org.mcstorm.modules;

import meteordevelopment.meteorclient.events.packets.PacketEvent;
import meteordevelopment.meteorclient.mixin.PlayerMoveC2SPacketAccessor;
import meteordevelopment.meteorclient.mixininterface.IPlayerMoveC2SPacket;
import meteordevelopment.meteorclient.systems.modules.Module;
import meteordevelopment.orbit.EventHandler;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import org.mcstorm.McStorm;

public class BetterNoFall extends Module {

    // Constructor

    public BetterNoFall() {
        super(McStorm.CATEGORY, "better-nofall", "Works better with BetterFly");
    }

    // Send Packet Event

    @EventHandler
    private void onSendPacket(PacketEvent.Send event) {
        if (event.packet instanceof PlayerMoveC2SPacket packet && ((IPlayerMoveC2SPacket) packet).getTag() != 1337
            && !mc.player.getAbilities().creativeMode
            && !mc.player.isFallFlying() && mc.player.getVelocity().getY() < 0.1) {
            ((PlayerMoveC2SPacketAccessor) packet).setOnGround(true);
        }
    }
}
