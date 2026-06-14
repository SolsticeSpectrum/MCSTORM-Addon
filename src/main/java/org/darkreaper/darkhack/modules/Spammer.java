package org.darkreaper.darkhack.modules;

import meteordevelopment.meteorclient.events.meteor.KeyEvent;
import meteordevelopment.meteorclient.events.world.TickEvent;
import meteordevelopment.meteorclient.settings.*;
import meteordevelopment.meteorclient.systems.modules.Module;
import meteordevelopment.meteorclient.utils.misc.Keybind;
import meteordevelopment.meteorclient.utils.misc.input.KeyAction;
import meteordevelopment.meteorclient.utils.player.ChatUtils;
import meteordevelopment.orbit.EventHandler;
import org.darkreaper.darkhack.DarkHack;
import org.darkreaper.darkhack.utils.FileMang;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class Spammer extends Module {

    private final SettingGroup sgGeneral = settings.getDefaultGroup();

    // General

    private final Setting<Mode> modeSetting = sgGeneral.add(new EnumSetting.Builder<Mode>()
        .name("mode")
        .description("How to read the spammer file.")
        .defaultValue(Mode.Random)
        .build()
    );

    private final Setting<Boolean> triggerSetting = sgGeneral.add(new BoolSetting.Builder()
        .name("trigger")
        .description("Only send next message when button is pressed.")
        .defaultValue(false)
        .build()
    );

    private final Setting<Keybind> keySetting = sgGeneral.add(new KeybindSetting.Builder()
        .name("key-binding")
        .description("Binding for the trigger button.")
        .visible(triggerSetting::get)
        .build()
    );

    private final Setting<Integer> delaySetting = sgGeneral.add(new IntSetting.Builder()
        .name("delay")
        .description("Delay between messages (in seconds)")
        .defaultValue(20)
        .min(1)
        .max(120)
        .sliderMax(120)
        .visible(() -> !triggerSetting.get())
        .build()
    );

    // Constructor

    public Spammer() {
        super(DarkHack.CATEGORY, "spammer", "Spams chat with messages you set in spammer.txt");
    }

    @Override
    public void onActivate() {
        FileMang.createFile("spammer.txt");
        lines = FileMang.readFileLines("spammer.txt");
        lineCount = 0;
    }

    // Pre Tick Event

    @EventHandler
    private void onPreTick(TickEvent.Pre event) {
        tickCount++;

        if (lines.isEmpty()) return;

        if (triggerSetting.get() ? keyWasPressed : tickCount % (delaySetting.get() * 20) == 0) {
            if (modeSetting.get() == Mode.Random) {
                ChatUtils.sendPlayerMsg(lines.get(rand.nextInt(lines.size())));
            } else if (modeSetting.get() == Mode.Order) {
                ChatUtils.sendPlayerMsg(lines.get(lineCount));
            }

            if (lineCount >= lines.size() - 1) {
                lineCount = 0;
            } else {
                lineCount++;
            }

            keyWasPressed = false;
        }
    }

    // Key Event

    @EventHandler
    private void onKeyPress(KeyEvent event) {
        if (event.action == KeyAction.Press && event.key == keySetting.get().getValue()) {
            keyWasPressed = true;
        }
    }

    public enum Mode {
        Random,
        Order
    }

    private final Random rand = new Random();

    private List<String> lines = new ArrayList<>();

    private int lineCount;

    private int tickCount;

    private boolean keyWasPressed = false;
}
