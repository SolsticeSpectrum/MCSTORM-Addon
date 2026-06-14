package org.darkreaper.darkhack.modules;

import meteordevelopment.meteorclient.events.meteor.MouseScrollEvent;
import meteordevelopment.meteorclient.events.world.TickEvent;
import meteordevelopment.meteorclient.settings.*;
import meteordevelopment.meteorclient.systems.modules.Module;
import meteordevelopment.meteorclient.utils.misc.Keybind;
import meteordevelopment.orbit.EventHandler;
import meteordevelopment.orbit.EventPriority;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import org.darkreaper.darkhack.DarkHack;

public class BetterFly extends Module {

    private final SettingGroup sgGeneral = settings.getDefaultGroup();

    // General

    private final Setting<Boolean> rotationSnap = sgGeneral.add(new BoolSetting.Builder()
        .name("rotation-snap")
        .description("Snaps your rotation to X or Z.")
        .defaultValue(false)
        .build()
    );

    private final Setting<Double> flightSpeed = sgGeneral.add(new DoubleSetting.Builder()
        .name("flight-speed")
        .description("Flight speed.")
        .defaultValue(1.2)
        .min(0)
        .max(5)
        .sliderMax(5)
        .onChanged(aDouble -> speedValue = aDouble)
        .build()
    );

    private final Setting<Boolean> speedControl = sgGeneral.add(new BoolSetting.Builder()
        .name("speed-control")
        .description("Lets you control the speed of fly by holding bind key and scrolling.")
        .defaultValue(false)
        .build()
    );

    private final Setting<Keybind> speedKey = sgGeneral.add(new KeybindSetting.Builder()
        .name("key-binding")
        .description("Binding for the speed control.")
        .visible(speedControl::get)
        .build()
    );

    private final Setting<Double> speedScrollSensitivity = sgGeneral.add(new DoubleSetting.Builder()
        .name("speed-scroll-sensitivity")
        .description("Changes the sensitivity of the scroll wheel.")
        .defaultValue(1)
        .min(0)
        .max(2)
        .sliderMax(2)
        .visible(speedControl::get)
        .build()
    );

    // Constructor

    public BetterFly() {
        super(DarkHack.CATEGORY, "better-fly", "Allows you to fly.");
    }

    @Override
    public void onActivate() {
        speedValue = flightSpeed.get();
    }

    @Override
    public void onDeactivate() {
        mc.player.getAbilities().flying = false;
    }

    // Pre Tick Event

    @EventHandler
    private void onPreTick(TickEvent.Pre event) {
        Vec3d antiKickVel = Vec3d.ZERO;

        if (!mc.player.isOnGround()) mc.player.getAbilities().flying = true;

        if (mc.player.age % 20 == 0
            && mc.world.getBlockState(new BlockPos(BlockPos.ofFloored(mc.player.getPos().add(0, -0.069, 0)))).getMaterial().isReplaceable()
            && !mc.world.getBlockState(new BlockPos(BlockPos.ofFloored(mc.player.getPos().add(0, -0.069, 0)))).getMaterial().isLiquid()) {
            antiKickVel = antiKickVel.add(0, -0.069, 0);
        }

        mc.player.setVelocity(antiKickVel);

        Vec3d forward = rotationSnap.get() ? new Vec3d(0, 0, speedValue).rotateY(-(float) Math.toRadians(Math.round(mc.player.getYaw() / 90) * 90)) : new Vec3d(0, 0, speedValue).rotateY(-(float) Math.toRadians(mc.player.getYaw()));
        Vec3d strafe = forward.rotateY((float) Math.toRadians(90));

        if (mc.options.jumpKey.isPressed())
            mc.player.setVelocity(mc.player.getVelocity().add(0, speedValue, 0));
        if (mc.options.sneakKey.isPressed())
            mc.player.setVelocity(mc.player.getVelocity().add(0, -speedValue, 0));
        if (mc.options.backKey.isPressed())
            mc.player.setVelocity(mc.player.getVelocity().add(-forward.x, 0, -forward.z));
        if (mc.options.forwardKey.isPressed())
            mc.player.setVelocity(mc.player.getVelocity().add(forward.x, 0, forward.z));
        if (mc.options.leftKey.isPressed())
            mc.player.setVelocity(mc.player.getVelocity().add(strafe.x, 0, strafe.z));
        if (mc.options.rightKey.isPressed())
            mc.player.setVelocity(mc.player.getVelocity().add(-strafe.x, 0, -strafe.z));
    }

    // Mouse Scroll Event

    @EventHandler(priority = EventPriority.LOW)
    private void onMouseScroll(MouseScrollEvent event) {
        if (speedKey.get().isPressed() && speedControl.get()) {
            if (speedValue <= 5) {
                if (speedScrollSensitivity.get() > 0) {
                    speedValue += event.value * 0.25 * (speedScrollSensitivity.get() * speedValue);
                    if (speedValue < 0.1) speedValue = 0.1;

                    flightSpeed.set(speedValue);

                    event.setCancelled(true);
                }
            } else { speedValue = 4.9; }
        }
    }

    private double speedValue;
}
