package org.darkreaper.darkhack.modules;

import meteordevelopment.meteorclient.events.world.TickEvent;
import meteordevelopment.meteorclient.settings.DoubleSetting;
import meteordevelopment.meteorclient.settings.IntSetting;
import meteordevelopment.meteorclient.settings.Setting;
import meteordevelopment.meteorclient.settings.SettingGroup;
import meteordevelopment.meteorclient.systems.modules.Module;
import meteordevelopment.orbit.EventHandler;
import net.minecraft.block.BlockState;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.util.math.BlockPos;
import org.darkreaper.darkhack.DarkHack;

public class ParticleCloud extends Module {

    private final SettingGroup sgGeneral = settings.getDefaultGroup();

    // General

    private final Setting<Double> radiusSetting = sgGeneral.add(new DoubleSetting.Builder()
        .name("radius")
        .description("Radius of the cloud.")
        .defaultValue(1.5)
        .min(0)
        .max(5)
        .sliderMax(5)
        .build()
    );

    private final Setting<Integer> particleCount = sgGeneral.add(new IntSetting.Builder()
        .name("particle-count")
        .description("Number of particles in the cloud.")
        .defaultValue(15)
        .min(0)
        .max(20)
        .sliderMax(20)
        .build()
    );

    private final Setting<Integer> particleVelocity = sgGeneral.add(new IntSetting.Builder()
        .name("particle-velocity")
        .description("Velocity of particles in the cloud.")
        .defaultValue(20)
        .min(0)
        .max(50)
        .sliderMax(50)
        .build()
    );

    // Constructor

    public ParticleCloud() {
        super(DarkHack.CATEGORY, "particle-cloud", "Gives you a nice cloud when flying.");
    }

    // Pre Tick Event

    @EventHandler
    private void onPreTick(TickEvent.Pre event) {
        if (mc.player.getAbilities().flying && canRenderCloud()) {
            double x = mc.player.getX();
            double y = mc.player.getY() - 0.5;
            double z = mc.player.getZ();

            for (int i = 0; i < particleCount.get(); i++) {
                double angle = Math.random() * Math.PI * 2;
                double distance = Math.random() * radiusSetting.get() + 0.3;
                double xOffset = Math.cos(angle) * distance;
                double zOffset = Math.sin(angle) * distance;

                double xVel = xOffset * particleVelocity.get() * 0.001;
                double zVel = zOffset * particleVelocity.get() * 0.001;

                mc.world.addParticle(ParticleTypes.CLOUD, x + xOffset, y, z + zOffset, xVel, 0, zVel);
            }
        }
    }

    // Render Check

    private boolean canRenderCloud() {
        BlockPos playerPos = mc.player.getBlockPos();
        BlockState blockState = mc.world.getBlockState(playerPos.down());

        return !blockState.getMaterial().isSolid() && !blockState.getMaterial().isLiquid();
    }
}
