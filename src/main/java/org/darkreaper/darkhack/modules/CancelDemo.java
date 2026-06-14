package org.darkreaper.darkhack.modules;

import meteordevelopment.meteorclient.events.packets.PacketEvent;
import meteordevelopment.meteorclient.settings.BoolSetting;
import meteordevelopment.meteorclient.settings.Setting;
import meteordevelopment.meteorclient.settings.SettingGroup;
import meteordevelopment.meteorclient.systems.modules.Module;
import meteordevelopment.orbit.EventHandler;
import net.minecraft.network.packet.s2c.play.GameStateChangeS2CPacket;
import net.minecraft.network.packet.s2c.play.WorldBorderInitializeS2CPacket;
import org.darkreaper.darkhack.DarkHack;

public class CancelDemo extends Module {

    private final SettingGroup sgGeneral = settings.getDefaultGroup();

    // General

    private final Setting<Boolean> border = sgGeneral.add(new BoolSetting.Builder()
        .name("world-border")
        .description("Cancels the world border packet.")
        .defaultValue(true)
        .build()
    );

    private final Setting<Boolean> gamemode = sgGeneral.add(new BoolSetting.Builder()
        .name("gamemode")
        .description("Cancels gamemode change.")
        .defaultValue(true)
        .build()
    );

    private final Setting<Boolean> demo = sgGeneral.add(new BoolSetting.Builder()
        .name("demo")
        .description("Cancels demo screen and credits.")
        .defaultValue(true)
        .build()
    );

    // Constructor

    public CancelDemo() {
        super(DarkHack.CATEGORY, "cancel-demo", "Yet another module for monkeys being experimented on by LiveOverlord.");
        runInMainMenu = true;
    }

    // Receive Packet Event

    @EventHandler
    private void onReceivePacket(PacketEvent.Receive event) {
        final double size = 59999968;

        if (event.packet instanceof GameStateChangeS2CPacket packet) {
            if (packet.getReason().equals(GameStateChangeS2CPacket.DEMO_MESSAGE_SHOWN) && demo.get()) event.setCancelled(true);
            if (packet.getReason().equals(GameStateChangeS2CPacket.GAME_MODE_CHANGED) && gamemode.get()) event.setCancelled(true);
            if (packet.getReason().equals(GameStateChangeS2CPacket.GAME_WON) && demo.get()) event.setCancelled(true);
        }

        if (event.packet instanceof WorldBorderInitializeS2CPacket && mc.world != null && border.get()) {
            event.setCancelled(true);
            mc.world.getWorldBorder().setSize(size);
        }
    }
}
