package org.darkreaper.darkhack.modules;

import meteordevelopment.meteorclient.settings.BoolSetting;
import meteordevelopment.meteorclient.settings.Setting;
import meteordevelopment.meteorclient.settings.SettingGroup;
import meteordevelopment.meteorclient.settings.StringSetting;
import meteordevelopment.meteorclient.systems.modules.Module;
import org.darkreaper.darkhack.DarkHack;

public class BungeeSpoof extends Module {

    private final SettingGroup sgGeneral = settings.getDefaultGroup();

    // General

    private final Setting<Boolean> uuidSetting = sgGeneral.add(new BoolSetting.Builder()
        .name("spoof-uuid")
        .description("Use custom UUID.")
        .defaultValue(false)
        .build()
    );

    private final Setting<String> uuidString = sgGeneral.add(new StringSetting.Builder()
        .name("uuid")
        .description("The UUID to spoof.")
        .defaultValue("d69238f2-b7ce-30b0-8262-17cd9490f29d")
        .visible(uuidSetting::get)
        .build()
    );

    private final Setting<Boolean> bungeeGuard = sgGeneral.add(new BoolSetting.Builder()
        .name("bungee-guard")
        .description("Use BungeeGuard token if you have it and the server requires it.")
        .defaultValue(false)
        .build()
    );

    private final Setting<String> tokenString = sgGeneral.add(new StringSetting.Builder()
        .name("token")
        .description("Enter the BungeeGuard token.")
        .defaultValue("lg8NHfRpToL7dEF6IbWUBpdZyDwQpKMemhxeoiBrVULLrVhiTAoblZkEJwPxMyPI")
        .visible(bungeeGuard::get)
        .build()
    );

    private final Setting<String> spoofedIp = sgGeneral.add(new StringSetting.Builder()
        .name("spoofed-address")
        .description("The IP you want to display to the backend server.")
        .defaultValue("133.713.371.337")
        .build()
    );

    public BungeeSpoof() {
        super(DarkHack.CATEGORY, "bungee-spoof", "Lets you connect proxies such as BungeeCord without running local instance.");
        runInMainMenu = true;
    }

    // Spoof UUID

    public boolean uuidSpoof() {
        return isActive() && uuidSetting.get();
    }

    // UUID String

    public String uuidString() {
        return uuidString.get();
    }

    // Spoofed IP

    public String ipSpoof() {
        return spoofedIp.get();
    }

    // Use BungeeGuard

    public boolean bungeeGuardEnabled() {
        return isActive() && bungeeGuard.get();
    }

    // BungeeGuard Token

    public String token() {
        return tokenString.get();
    }
}
