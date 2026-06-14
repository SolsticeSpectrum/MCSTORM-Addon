package org.darkreaper.darkhack.modules;

import meteordevelopment.meteorclient.events.game.GameLeftEvent;
import meteordevelopment.meteorclient.events.packets.PacketEvent;
import meteordevelopment.meteorclient.systems.modules.Module;
import meteordevelopment.orbit.EventHandler;
import net.minecraft.network.packet.c2s.play.ResourcePackStatusC2SPacket;
import net.minecraft.network.packet.s2c.play.ResourcePackSendS2CPacket;
import org.darkreaper.darkhack.DarkHack;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class PackSpoof extends Module {

    // Constructor

    public PackSpoof() {
        super(DarkHack.CATEGORY, "pack-spoof", "Prevents you from loading resource packs.");
        runInMainMenu = true;
    }

    // Game Left Event

    @EventHandler
    private void onGameLeft(GameLeftEvent event) {
        accepted = false;
    }

    // Receive Packet Event

    @EventHandler
    private void onReceivePacket(PacketEvent.Receive event) {
        if (event.packet instanceof ResourcePackSendS2CPacket) {
            event.setCancelled(true);

            if (!accepted) {
                mc.player.networkHandler.sendPacket(new ResourcePackStatusC2SPacket(ResourcePackStatusC2SPacket.Status.ACCEPTED));

                executor.schedule(() -> {
                    mc.player.networkHandler.sendPacket(new ResourcePackStatusC2SPacket(ResourcePackStatusC2SPacket.Status.SUCCESSFULLY_LOADED));
                    accepted = true;
                }, 2000, TimeUnit.MILLISECONDS);
            }
        }
    }

    private boolean accepted = false;

    private static final ScheduledExecutorService executor = Executors.newSingleThreadScheduledExecutor();
}
