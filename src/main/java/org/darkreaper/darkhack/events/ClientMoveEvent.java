package org.darkreaper.darkhack.events;

import meteordevelopment.meteorclient.events.Cancellable;
import net.minecraft.entity.MovementType;
import net.minecraft.util.math.Vec3d;

public class ClientMoveEvent extends Cancellable {

    private static final ClientMoveEvent INSTANCE = new ClientMoveEvent();

    private MovementType type;
    private Vec3d vec;

    public static ClientMoveEvent get(MovementType type, Vec3d vec) {
        INSTANCE.type = type;
        INSTANCE.vec = vec;
        return INSTANCE;
    }

    public MovementType getType() {
        return type;
    }

    public void setType(MovementType type) {
        this.type = type;
    }

    public Vec3d getVec() {
        return vec;
    }

    public void setVec(Vec3d vec) {
        this.vec = vec;
    }


}
