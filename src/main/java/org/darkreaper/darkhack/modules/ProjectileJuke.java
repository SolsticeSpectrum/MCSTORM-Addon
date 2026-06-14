package org.darkreaper.darkhack.modules;

import meteordevelopment.meteorclient.events.world.TickEvent;
import meteordevelopment.meteorclient.settings.*;
import meteordevelopment.meteorclient.systems.modules.Module;
import meteordevelopment.orbit.EventHandler;
import net.minecraft.entity.Entity;
import net.minecraft.entity.projectile.ProjectileEntity;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import org.darkreaper.darkhack.DarkHack;
import org.darkreaper.darkhack.utils.WorldUtils;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class ProjectileJuke extends Module {

    private final SettingGroup sgGeneral = settings.getDefaultGroup();

    // General

    private final Setting<Mode> moveSetting = sgGeneral.add(new EnumSetting.Builder<Mode>()
        .name("move")
        .description("How to move to avoid the projectile.")
        .defaultValue(Mode.Client)
        .build()
    );

    private final Setting<Double> speedSetting = sgGeneral.add(new DoubleSetting.Builder()
        .name("speed")
        .description("The move speed.")
        .defaultValue(1.0)
        .min(0.01)
        .max(2.0)
        .sliderMax(2.0)
        .build()
    );

    private final Setting<Integer> lookaheadSetting = sgGeneral.add(new IntSetting.Builder()
        .name("lookahead")
        .description("How many steps in the future to look ahead.")
        .defaultValue(250)
        .min(1)
        .max(500)
        .sliderMax(500)
        .build()
    );

    private final Setting<Boolean> upSetting = sgGeneral.add(new BoolSetting.Builder()
        .name("up")
        .description("Allows you to move up when dodging the projectile.")
        .defaultValue(false)
        .build()
    );

    // Constructor

    public ProjectileJuke() {
        super(DarkHack.CATEGORY, "projectile-juke", "Tries to dodge projectiles coming at you.");
    }

    // Pre Tick Event

    @EventHandler
    private void onPreTick(TickEvent.Pre event) {
        for (Entity entity : mc.world.getEntities()) {
            if (entity.age > 75 || !(entity instanceof ProjectileEntity) || ((ProjectileEntity) entity).getOwner() == mc.player)
                continue;

            int steps = lookaheadSetting.get();

            Box playerBox = mc.player.getBoundingBox().expand(0.3);
            List<Box> futureBoxes = new ArrayList<>(steps);

            Box currentBox = entity.getBoundingBox();
            Vec3d currentVel = entity.getVelocity();

            for (int i = 0; i < steps; i++) {
                currentBox = currentBox.offset(currentVel);
                currentVel = currentVel.multiply(0.99, 0.94, 0.99);
                futureBoxes.add(currentBox);

                if (!mc.world.getOtherEntities(null, currentBox).isEmpty() || WorldUtils.doesBoxCollide(currentBox)) {
                    break;
                }
            }

            for (Box box: futureBoxes) {
                if (playerBox.intersects(box)) {
                    for (Vec3d vel : getMoveVecs(entity.getVelocity())) {
                        Box newBox = mc.player.getBoundingBox().offset(vel);

                        if (!WorldUtils.doesBoxCollide(newBox) && futureBoxes.stream().noneMatch(playerBox.offset(vel)::intersects)) {
                            if (moveSetting.get() == Mode.Client && vel.y == 0) {
                                mc.player.setVelocity(vel);
                            } else {
                                mc.player.updatePosition(mc.player.getX() + vel.x, mc.player.getY() + vel.y, mc.player.getZ() + vel.z);
                                mc.player.networkHandler.sendPacket(
                                    new PlayerMoveC2SPacket.PositionAndOnGround(mc.player.getX(), mc.player.getY(), mc.player.getZ(), false));
                            }

                            return;
                        }
                    }
                }
            }
        }
    }

    // Move Vector Function

    private List<Vec3d> getMoveVecs(Vec3d projectileVec) {
        double speed = speedSetting.get();

        List<Vec3d> list = new ArrayList<>(Arrays.asList(
            projectileVec.subtract(0, projectileVec.y, 0).normalize().multiply(speed).rotateY((float) -Math.toRadians(90f)),
            projectileVec.subtract(0, projectileVec.y, 0).normalize().multiply(speed).rotateY((float) Math.toRadians(90f))));

        Collections.shuffle(list);

        if (upSetting.get()) {
            list.add(new Vec3d(0, 2, 0));
        }

        return list;
    }

    public enum Mode {
        Client,
        Packet
    }
}
