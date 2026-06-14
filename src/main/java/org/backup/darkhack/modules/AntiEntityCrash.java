package org.mcstorm.modules;

import meteordevelopment.meteorclient.events.packets.PacketEvent;
import meteordevelopment.meteorclient.systems.modules.Module;
import meteordevelopment.orbit.EventHandler;
import net.minecraft.network.packet.s2c.play.EntitySpawnS2CPacket;
import org.mcstorm.McStorm;

public class AntiEntityCrash extends Module {

    // Constructor

    public AntiEntityCrash() {
        super(McStorm.CATEGORY, "anti-entity-crash", "Prevents from game crash due to too many entities.");
    }

    // Receive Packet Event

    @EventHandler
    private void onReceivePacket(PacketEvent.Receive event) {
        if (event.packet instanceof EntitySpawnS2CPacket)  event.setCancelled(true);
    }
}
