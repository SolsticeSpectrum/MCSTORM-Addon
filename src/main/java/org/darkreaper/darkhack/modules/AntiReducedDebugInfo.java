package org.darkreaper.darkhack.modules;

import meteordevelopment.meteorclient.systems.modules.Module;
import org.darkreaper.darkhack.DarkHack;

public class AntiReducedDebugInfo extends Module {

    // Constructor

    public AntiReducedDebugInfo() {
        super(DarkHack.CATEGORY, "anti-reduced-debug-info", "Stops the \"reduced debug info\" gamerule from taking effect.");
    }
}
