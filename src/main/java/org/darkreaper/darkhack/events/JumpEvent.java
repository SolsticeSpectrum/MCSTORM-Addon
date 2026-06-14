package org.darkreaper.darkhack.events;

import meteordevelopment.meteorclient.events.Cancellable;
import net.minecraft.entity.player.PlayerEntity;

public class JumpEvent extends Cancellable {
    private static final JumpEvent INSTANCE = new JumpEvent();

    private PlayerEntity player;

    public static JumpEvent get(PlayerEntity player) {
        INSTANCE.setCancelled(false);
        INSTANCE.player = player;
        return INSTANCE;
    }

    public PlayerEntity getPlayer() {
        return player;
    }

    public void setPlayer(PlayerEntity player) {
        this.player = player;
    }
}
