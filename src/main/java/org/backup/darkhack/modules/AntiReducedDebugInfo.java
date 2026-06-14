package org.mcstorm.modules;

import meteordevelopment.meteorclient.systems.modules.Module;
import org.mcstorm.McStorm;

public class AntiReducedDebugInfo extends Module {

    // Constructor

    public AntiReducedDebugInfo() {
        super(McStorm.CATEGORY, "anti-reduced-debug-info", "Stops the \"reduced debug info\" gamerule from taking effect.");
    }
}
