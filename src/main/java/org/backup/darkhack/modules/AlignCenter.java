package org.mcstorm.modules;

import meteordevelopment.meteorclient.systems.modules.Module;
import net.minecraft.util.math.Vec3d;
import org.mcstorm.McStorm;

public class AlignCenter extends Module {

    // Constructor

    public AlignCenter() {
        super(McStorm.CATEGORY, "align-center", "Aligns you to the center of a block.");
    }

    @Override
    public void onActivate() {
        mc.player.setPosition(Vec3d.ofBottomCenter(mc.player.getBlockPos()));
        if (isActive()) toggle();
    }
}
