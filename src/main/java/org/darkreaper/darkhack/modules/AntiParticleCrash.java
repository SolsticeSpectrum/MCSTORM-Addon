package org.darkreaper.darkhack.modules;

import meteordevelopment.meteorclient.events.packets.PacketEvent;
import meteordevelopment.meteorclient.systems.modules.Module;
import meteordevelopment.orbit.EventHandler;
import net.minecraft.network.packet.s2c.play.ParticleS2CPacket;
import org.darkreaper.darkhack.DarkHack;

public class AntiParticleCrash extends Module {

    // Constructor

    public AntiParticleCrash() {
        super(DarkHack.CATEGORY, "anti-particle-crash", "Prevents from game crash due to too many particles.");
    }

    // Receive Packet Event

    @EventHandler
    private void onReceivePacket(PacketEvent.Receive event) {
        if (event.packet instanceof ParticleS2CPacket)  event.setCancelled(true);
    }
}
