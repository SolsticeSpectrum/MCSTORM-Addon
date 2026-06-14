package org.darkreaper.darkhack.modules;

import meteordevelopment.meteorclient.events.meteor.MouseButtonEvent;
import meteordevelopment.meteorclient.settings.*;
import meteordevelopment.meteorclient.systems.modules.Module;
import meteordevelopment.meteorclient.utils.player.ChatUtils;
import meteordevelopment.orbit.EventHandler;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import org.darkreaper.darkhack.DarkHack;

public class ClickNuke extends Module {

    private final SettingGroup sgGeneral = this.settings.getDefaultGroup();

    // General

    private final Setting<Integer> radiusSetting = sgGeneral.add(new IntSetting.Builder()
        .name("radius")
        .description("The radius of the fill.")
        .defaultValue(15)
        .min(1)
        .max(15)
        .sliderMax(15)
        .build()
    );

    private final Setting<String> blockSetting = sgGeneral.add(new StringSetting.Builder()
        .name("block")
        .description("What block to fill.")
        .defaultValue("air")
        .build()
    );

    // Constructor

    public ClickNuke() {
        super(DarkHack.CATEGORY, "click-nuke", "Uses /fill to nuke area.");
    }

    // Mouse Button Event

    @EventHandler
    private void onMouseButton(MouseButtonEvent event) {
        if (mc.options.useKey.isPressed() && mc.currentScreen == null) {
            HitResult hit = mc.player.raycast(300.0, 0.0F, true);
            Vec3d hitPos = hit.getPos();
            BlockPos pos = BlockPos.ofFloored(hitPos);

            int minX = Math.round(pos.getX()) + radiusSetting.get();
            int minY = Math.round(pos.getY()) + radiusSetting.get();
            int minZ = Math.round(pos.getZ()) + radiusSetting.get();
            int maxX = Math.round(pos.getX()) - radiusSetting.get();
            int maxY = Math.round(pos.getY()) - radiusSetting.get();
            int maxZ = Math.round(pos.getZ()) - radiusSetting.get();

            ChatUtils.sendPlayerMsg("/fill " + minX + " " + minY + " " + minZ + " " + maxX + " " + maxY + " " + maxZ + " " + blockSetting);
        }
    }
}
