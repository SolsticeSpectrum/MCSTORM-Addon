package org.darkreaper.darkhack.modules;

import meteordevelopment.meteorclient.events.meteor.MouseButtonEvent;
import meteordevelopment.meteorclient.settings.IntSetting;
import meteordevelopment.meteorclient.settings.Setting;
import meteordevelopment.meteorclient.settings.SettingGroup;
import meteordevelopment.meteorclient.systems.modules.Module;
import meteordevelopment.orbit.EventHandler;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import org.darkreaper.darkhack.DarkHack;

public class BlockRemover extends Module {

    private final SettingGroup sgGeneral = this.settings.getDefaultGroup();

    // General

    private final Setting<Integer> radiusSetting = sgGeneral.add(new IntSetting.Builder()
        .name("radius")
        .description("The radius to delete blocks in.")
        .defaultValue(1)
        .min(1)
        .max(15)
        .sliderMax(15)
        .build()
    );

    // Constructor

    public BlockRemover() {
        super(DarkHack.CATEGORY, "block-remover", "Turns blocks into ghost blocks.");
    }

    // Mouse Button Event

    @EventHandler
    private void onMouseButton(MouseButtonEvent event) {
        if (mc.options.useKey.isPressed() && mc.currentScreen == null) {
            HitResult hit = mc.player.raycast(300.0, 0.0F, true);

            if (hit != null && hit.getType() == HitResult.Type.BLOCK) {
                BlockPos centerPos = ((BlockHitResult) hit).getBlockPos();

                int minX = centerPos.getX() - radiusSetting.get() + 1;
                int maxX = centerPos.getX() + radiusSetting.get() - 1;
                int minY = centerPos.getY() - radiusSetting.get() + 1;
                int maxY = centerPos.getY() + radiusSetting.get() - 1;
                int minZ = centerPos.getZ() - radiusSetting.get() + 1;
                int maxZ = centerPos.getZ() + radiusSetting.get() - 1;

                for (BlockPos pos : BlockPos.iterate(minX, minY, minZ, maxX, maxY, maxZ))
                    mc.player.world.removeBlock(pos, false);
            }
        }
    }
}
