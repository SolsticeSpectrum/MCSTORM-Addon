package org.darkreaper.darkhack.

import meteordevelopment.meteorclient.gui.tabs.Tabs;
import meteordevelopment.meteorclient.utils.PostInit;
import meteordevelopment.meteorclient.addons.MeteorAddon;
import meteordevelopment.meteorclient.commands.Commands;
import meteordevelopment.meteorclient.systems.modules.Category;
import meteordevelopment.meteorclient.systems.modules.Modules;
import org.darkreaper.darkhack.commands.*;
import org.darkreaper.darkhack.mixin.ISystems;
import org.darkreaper.darkhack.modules.*;
import org.darkreaper.darkhack.tabs.McStormTab;
import org.darkreaper.darkhack.utils.FileMang;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class McStorm extends MeteorAddon {

    public static final Logger LOG = LoggerFactory.getLogger("MCSTORM");
    public static final Category CATEGORY = new Category("MCSTORM");

    @Override
    public void onInitialize() {
        LOG.info("Initializing MCSTORM addon...");

        // File Manager

        FileMang.init();

        // Modules

        Modules.get().add(new AirStrike());
        Modules.get().add(new AlignCenter());
        Modules.get().add(new AntiEntityCrash());
        Modules.get().add(new AntiParticleCrash());
        Modules.get().add(new AntiReducedDebugInfo());
        Modules.get().add(new AutoBedrockBreak());
        Modules.get().add(new AutoCraftDupe());
        Modules.get().add(new BetterAutoFarm());
        Modules.get().add(new AutoParkour());
        Modules.get().add(new BanScreen());
        Modules.get().add(new BetterFly());
        Modules.get().add(new BetterNoFall());
        Modules.get().add(new BlockRemover());
        Modules.get().add(new CancelDemo());
        Modules.get().add(new ClickNuke());
        Modules.get().add(new Doom());
        Modules.get().add(new Dumper());
        Modules.get().add(new EggPlace());
        Modules.get().add(new EntityControl());
        Modules.get().add(new FarmEsp());
        Modules.get().add(new LiquidFiller());
        Modules.get().add(new PackSpoof());
        Modules.get().add(new ParticleCloud());
        Modules.get().add(new ProjectileJuke());
        Modules.get().add(new BungeeSpoof());
        Modules.get().add(new SculkEsp());
        Modules.get().add(new Search());
        Modules.get().add(new SignDataWriter());
        Modules.get().add(new SignRestorer());
        Modules.get().add(new SourceMovement());
        Modules.get().add(new Spammer());
        Modules.get().add(new VillagerSpawner());
        Modules.get().add(new WhisperReveal());

        // Tabs

        Tabs.add(new McStormTab());

        // Commands

        Commands.add(new BloatCommand());
        Commands.add(new ClearInventoryCommand());
        Commands.add(new CrashCommand());
        Commands.add(new EmojiCommand());
        Commands.add(new FolderCommand());
        Commands.add(new ItemListCommand());
        Commands.add(new McStormCommand());
        Commands.add(new PlayerListCommand());

        // Systems

        ISystems.invokeAdd(new org.darkreaper.darkhack.systems.McStorm());

        // Initialization Complete

        LOG.info("MCSTORM addon initialization complete!");
    }

    @PostInit
    public static void postInitialize() {

        // Initialize MCSTORM

        org.darkreaper.darkhack.systems.McStorm.getPlan(null, null, null);
    }

    @Override
    public void onRegisterCategories() {
        Modules.registerCategory(CATEGORY);
    }

    @Override
    public String getPackage() {
        return "org.darkreaper.darkhack.;
    }
}
