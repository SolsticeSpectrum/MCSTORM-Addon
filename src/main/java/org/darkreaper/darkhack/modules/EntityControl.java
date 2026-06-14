package org.darkreaper.darkhack.modules;

import meteordevelopment.meteorclient.events.meteor.MouseScrollEvent;
import meteordevelopment.meteorclient.events.packets.PacketEvent;
import meteordevelopment.meteorclient.events.world.TickEvent;
import meteordevelopment.meteorclient.settings.*;
import meteordevelopment.meteorclient.systems.modules.Module;
import meteordevelopment.meteorclient.utils.misc.Keybind;
import meteordevelopment.orbit.EventHandler;
import meteordevelopment.orbit.EventPriority;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemSteerable;
import net.minecraft.entity.passive.LlamaEntity;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.network.packet.c2s.play.VehicleMoveC2SPacket;
import net.minecraft.network.packet.s2c.play.EntityPassengersSetS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerPositionLookS2CPacket;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import org.darkreaper.darkhack.DarkHack;
import org.darkreaper.darkhack.events.EntityControlEvent;
import org.darkreaper.darkhack.utils.WorldUtils;

public class EntityControl extends Module {

    private final SettingGroup sgGeneral = settings.getDefaultGroup();
    private final SettingGroup sgRotation = settings.createGroup("Rotation");
    private final SettingGroup sgSpeed = settings.createGroup("Speed");
    private final SettingGroup sgFly = settings.createGroup("Fly");

    // Rotation

    private final Setting<Boolean> rotationLock = sgRotation.add(new BoolSetting.Builder()
        .name("rotation-lock")
        .description("Locks the rotation of the entity to a certain angle serverside.")
        .defaultValue(false)
        .build()
    );

    private final Setting<Integer> yawSetting = sgRotation.add(new IntSetting.Builder()
        .name("yaw")
        .description("Yaw of the entity.")
        .defaultValue(0)
        .min(-180)
        .sliderMin(-180)
        .max(180)
        .sliderMax(180)
        .visible(rotationLock::get)
        .build()
    );

    private final Setting<Integer> pitchSetting = sgRotation.add(new IntSetting.Builder()
        .name("pitch")
        .description("Pitch of the entity.")
        .defaultValue(0)
        .min(-90)
        .sliderMin(-90)
        .max(90)
        .sliderMax(90)
        .visible(rotationLock::get)
        .build()
    );

    // Speed

    private final Setting<Boolean> entitySpeed = sgSpeed.add(new BoolSetting.Builder()
        .name("entity-speed")
        .description("Lets you control the speed of riding entities.")
        .defaultValue(true)
        .build()
    );

    private final Setting<Double> entitySpeedSetting = sgSpeed.add(new DoubleSetting.Builder()
        .name("speed")
        .description("The speed of the entity.")
        .defaultValue(1.2)
        .min(0)
        .max(5)
        .sliderMax(5)
        .visible(entitySpeed::get)
        .build()
    );

    private final Setting<Boolean> speedControl = sgSpeed.add(new BoolSetting.Builder()
        .name("speed-control")
        .description("Lets you control the speed of entity by holding bind key and scrolling.")
        .defaultValue(false)
        .visible(entitySpeed::get)
        .build()
    );

    private final Setting<Keybind> speedKey = sgSpeed.add(new KeybindSetting.Builder()
        .name("key-binding")
        .description("Binding for the speed control.")
        .visible(speedControl::get)
        .build()
    );

    private final Setting<Double> speedScrollSensitivity = sgSpeed.add(new DoubleSetting.Builder()
        .name("speed-scroll-sensitivity")
        .description("Changes the sensitivity of the scroll wheel.")
        .defaultValue(1)
        .min(0)
        .max(2)
        .sliderMax(2)
        .visible(speedControl::get)
        .build()
    );

    // Fly

    private final Setting<Boolean> entityFly = sgFly.add(new BoolSetting.Builder()
        .name("entity-fly")
        .description("Lets you fly with entities.")
        .defaultValue(false)
        .build()
    );

    private final Setting<Double> entityFlyAscend = sgFly.add(new DoubleSetting.Builder()
        .name("ascend")
        .description("Ascend speed.")
        .defaultValue(0.3)
        .min(0)
        .max(2)
        .sliderMax(2)
        .visible(entityFly::get)
        .build()
    );

    private final Setting<Double> entityFlyDescend = sgFly.add(new DoubleSetting.Builder()
        .name("descend")
        .description("Descend speed.")
        .defaultValue(0.5)
        .min(0)
        .max(2)
        .sliderMax(2)
        .visible(entityFly::get)
        .build()
    );

    private final Setting<Boolean> descendControl = sgFly.add(new BoolSetting.Builder()
        .name("descend-control")
        .description("Lets you control the descend speed of entity by holding bind key and scrolling.")
        .defaultValue(false)
        .visible(entityFly::get)
        .build()
    );

    private final Setting<Keybind> descendKey = sgFly.add(new KeybindSetting.Builder()
        .name("key-binding")
        .description("Binding for the descend speed control.")
        .visible(descendControl::get)
        .build()
    );

    private final Setting<Double> descendScrollSensitivity = sgFly.add(new DoubleSetting.Builder()
        .name("speed-scroll-sensitivity")
        .description("Changes the sensitivity of the scroll wheel.")
        .defaultValue(1)
        .min(0)
        .max(2)
        .sliderMax(2)
        .visible(descendControl::get)
        .build()
    );

    // General

    private final Setting<Boolean> horseJump = sgGeneral.add(new BoolSetting.Builder()
        .name("horse-jump")
        .description("Makes your horse always do the highest jump it can.")
        .defaultValue(true)
        .build()
    );

    private final Setting<Boolean> groundSnap = sgGeneral.add(new BoolSetting.Builder()
        .name("ground-snap")
        .description("Snaps the entity to the ground when going down blocks.")
        .defaultValue(false)
        .build()
    );

    private final Setting<Boolean> antiStuck = sgGeneral.add(new BoolSetting.Builder()
        .name("anti-stuck")
        .description("Tries to prevent rubber-banding when going up blocks.")
        .defaultValue(false)
        .build()
    );

    private final Setting<Boolean> noAi = sgGeneral.add(new BoolSetting.Builder()
        .name("no-ai")
        .description("Disables the entities AI.")
        .defaultValue(true)
        .build()
    );

    private final Setting<Boolean> playerSetting = sgGeneral.add(new BoolSetting.Builder()
        .name("player")
        .description("Also locks rotation for player packets.")
        .defaultValue(true)
        .visible(rotationLock::get)
        .build()
    );

    private final Setting<Boolean> antiDismount = sgGeneral.add(new BoolSetting.Builder()
        .name("anti-dismount")
        .description("Prevents you from getting dismounted by the server.")
        .defaultValue(false)
        .build()
    );

    // Constructor

    public EntityControl() {
        super(DarkHack.CATEGORY, "entity-control", "Manipulates Entities.");
    }

    @Override
    public void onActivate() {
        speedValue = entitySpeedSetting.get();
        descendValue = entityFlyDescend.get();
    }

    // Pre Tick Event

    @EventHandler
    private void onPreTick(TickEvent.Pre event) {
        if (mc.player.getVehicle() == null) return;

        Entity entity = mc.player.getVehicle();

        double forward = mc.player.forwardSpeed;
        double strafe = mc.player.sidewaysSpeed;
        float yaw = mc.player.getYaw();

        entity.setYaw(yaw);

        if (entity instanceof LlamaEntity) ((LlamaEntity) entity).headYaw = mc.player.headYaw;
        if (noAi.get() && forward == 0 && strafe == 0) entity.setVelocity(new Vec3d(0, entity.getVelocity().y, 0));

        if (entitySpeed.get()) {
            if (forward != 0.0D) {
                if (strafe > 0.0D) {
                    yaw += (forward > 0.0D ? -45 : 45);
                } else if (strafe < 0.0D) {
                    yaw += (forward > 0.0D ? 45 : -45);
                }

                if (forward > 0.0D) {
                    forward = 1.0D;
                } else if (forward < 0.0D) {
                    forward = -1.0D;
                }

                strafe = 0.0D;
            }

            double cos = Math.cos(Math.toRadians(yaw + 90.0F));
            double sin = Math.sin(Math.toRadians(yaw + 90.0F));

            entity.setVelocity(forward * speedValue * cos + strafe * speedValue * sin,
                entity.getVelocity().y,
                forward * speedValue * sin - strafe * speedValue * cos);
        }

        if (entityFly.get()) {
            if (mc.options.jumpKey.isPressed()) {
                entity.setVelocity(entity.getVelocity().x, entityFlyAscend.get(), entity.getVelocity().z);
            } else {
                entity.setVelocity(entity.getVelocity().x, -descendValue + 0.04, entity.getVelocity().z);
            }
        }

        if (groundSnap.get()) {
            BlockPos p = BlockPos.ofFloored(entity.getPos());
            if (!mc.world.getBlockState(p.down()).getMaterial().isReplaceable() && entity.fallDistance > 0.01) {
                entity.setVelocity(entity.getVelocity().x, -1, entity.getVelocity().z);
            }
        }

        if (antiStuck.get()) {
            Vec3d vel = entity.getVelocity().multiply(2);
            if (WorldUtils.doesBoxCollide(entity.getBoundingBox().offset(vel.x, 0, vel.z))) {
                for (int i = 2; i < 10; i++) {
                    if (!WorldUtils.doesBoxCollide(entity.getBoundingBox().offset(vel.x / i, 0, vel.z / i))) {
                        entity.setVelocity(vel.x / i / 2, vel.y, vel.z / i / 2);
                        break;
                    }
                }
            }
        }
    }

    // Send Packet Event

    @EventHandler
    private void onSendPacket(PacketEvent.Send event) {
        if (rotationLock.get()) {
            if (event.packet instanceof VehicleMoveC2SPacket packet) {
                packet.yaw = yawSetting.get();
                packet.pitch = pitchSetting.get();
            } else if (event.packet instanceof PlayerMoveC2SPacket packet
                && mc.player.hasVehicle()
                && playerSetting.get()) {
                packet.yaw = yawSetting.get();
                packet.pitch = pitchSetting.get();
            }
        }

        if (antiDismount.get() && event.packet instanceof VehicleMoveC2SPacket && mc.player.hasVehicle()) {
            mc.interactionManager.interactEntity(mc.player, mc.player.getVehicle(), Hand.MAIN_HAND);
        }
    }

    // Receive Packet Event

    @EventHandler
    private void onReceivePacket(PacketEvent.Receive event) {
        if (antiDismount.get() && mc.player != null && mc.player.hasVehicle() && !mc.player.input.sneaking
            && (event.packet instanceof PlayerPositionLookS2CPacket || event.packet instanceof EntityPassengersSetS2CPacket)) {
            event.setCancelled(true);
        }
    }

    // Entity Control Event

    @EventHandler
    private void onEntityControl(EntityControlEvent event) {
        if (mc.player.getVehicle() instanceof ItemSteerable && mc.player.forwardSpeed == 0 && mc.player.sidewaysSpeed == 0) return;

        event.setControllable(true);
    }

    // Mouse Scroll Event

    @EventHandler(priority = EventPriority.LOW)
    private void onMouseScroll(MouseScrollEvent event) {
        if (speedKey.get().isPressed() && speedControl.get()) {
            if (speedValue <= 5) {
                if (speedScrollSensitivity.get() > 0) {
                    speedValue += event.value * 0.25 * (speedScrollSensitivity.get() * speedValue);
                    if (speedValue < 0.1) speedValue = 0.1;

                    entitySpeedSetting.set(speedValue);

                    event.setCancelled(true);
                }
            } else { speedValue = 4.9; }
        }

        if (descendKey.get().isPressed() && descendControl.get()) {
            if (descendValue <= 5) {
                if (descendScrollSensitivity.get() > 0) {
                    descendValue += event.value * 0.25 * (descendScrollSensitivity.get() * descendValue);
                    if (descendValue < 0.1) descendValue = 0.1;

                    entityFlyDescend.set(descendValue);

                    event.setCancelled(true);
                }
            } else { descendValue = 4.9; }
        }
    }

    // Horse

    public boolean alwaysMax() {
        return isActive() && horseJump.get();
    }

    private double speedValue;

    private double descendValue;
}
