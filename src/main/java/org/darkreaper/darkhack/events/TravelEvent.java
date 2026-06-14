package org.darkreaper.darkhack.events;

import meteordevelopment.meteorclient.events.Cancellable;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Vec3d;

public class TravelEvent extends Cancellable {
    private static final TravelEvent INSTANCE = new TravelEvent();

    private PlayerEntity player;
    private Vec3d movementInput;

    public static TravelEvent get(PlayerEntity player, Vec3d movementInput) {
        INSTANCE.setCancelled(false);
        INSTANCE.player = player;
        INSTANCE.movementInput = movementInput;
        return INSTANCE;
    }

    public Vec3d getMovementInput() {
        return movementInput;
    }

    public void setMovementInput(Vec3d movementInput) {
        this.movementInput = movementInput;
    }

    public PlayerEntity getPlayer() {
        return player;
    }

    public void setPlayer(PlayerEntity player) {
        this.player = player;
    }
}
