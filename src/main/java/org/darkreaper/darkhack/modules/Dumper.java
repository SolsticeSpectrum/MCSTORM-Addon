package org.darkreaper.darkhack.modules;

import meteordevelopment.meteorclient.events.packets.PacketEvent;
import meteordevelopment.meteorclient.settings.BoolSetting;
import meteordevelopment.meteorclient.settings.Setting;
import meteordevelopment.meteorclient.settings.SettingGroup;
import meteordevelopment.meteorclient.systems.modules.Module;
import meteordevelopment.meteorclient.utils.player.ChatUtils;
import meteordevelopment.orbit.EventHandler;
import meteordevelopment.orbit.EventPriority;
import net.minecraft.network.packet.s2c.play.*;
import net.minecraft.text.ClickEvent;
import net.minecraft.text.HoverEvent;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import org.darkreaper.darkhack.DarkHack;

import java.util.HashSet;
import java.util.Set;

public class Dumper extends Module {

    private final SettingGroup sgGeneral = this.settings.getDefaultGroup();
    private final SettingGroup sgTab = this.settings.createGroup("Tab");
    private final SettingGroup sgMisc = this.settings.createGroup("Misc");

    // General

    private final Setting<Boolean> guiTitle = sgGeneral.add(new BoolSetting.Builder()
        .name("gui-title")
        .description("Dump the gui title text.")
        .defaultValue(true)
        .onChanged(guiTitle -> {
            if (!guiTitle) previousGuiTitle.clear();
        })
        .build()
    );

    private final Setting<Boolean> bossBar = sgGeneral.add(new BoolSetting.Builder()
        .name("boss-bar")
        .description("Dump the boss bar text.")
        .defaultValue(true)
        .onChanged(bossBar -> {
            if (!bossBar) previousBossBar.clear();
        })
        .build()
    );

    private final Setting<Boolean> scoreBoard = sgGeneral.add(new BoolSetting.Builder()
        .name("scoreboard")
        .description("Dump the scoreboard text.")
        .defaultValue(true)
        .onChanged(scoreBoard -> {
            if (!scoreBoard) previousScoreboard.clear();
        })
        .build()
    );

    private final Setting<Boolean> titleBar = sgGeneral.add(new BoolSetting.Builder()
        .name("title")
        .description("Dump the title text.")
        .defaultValue(true)
        .onChanged(titleBar -> {
            if (!titleBar) previousTitle.clear();
        })
        .build()
    );

    private final Setting<Boolean> subtitleBar = sgGeneral.add(new BoolSetting.Builder()
        .name("subtitle")
        .description("Dump the subtitle text.")
        .defaultValue(true)
        .onChanged(subtitleBar -> {
            if (!subtitleBar) previousSubtitle.clear();
        })
        .build()
    );

    private final Setting<Boolean> actionBar = sgGeneral.add(new BoolSetting.Builder()
        .name("action-bar")
        .description("Dump the action bar text.")
        .defaultValue(true)
        .onChanged(actionBar -> {
            if (!actionBar) previousOverlayMessage.clear();
        })
        .build()
    );

    // Tab

    private final Setting<Boolean> tabList = sgTab.add(new BoolSetting.Builder()
        .name("tab-list")
        .description("Dump the tab text.")
        .defaultValue(true)
        .onChanged(tabList -> {
            if (!tabList) { previousTabHeader.clear(); previousTabFooter.clear(); }
        })
        .build()
    );

    private final Setting<Boolean> tabHeader = sgTab.add(new BoolSetting.Builder()
        .name("tab-header")
        .description("Dump the tab header text.")
        .defaultValue(true)
        .onChanged(tabHeader -> {
            if (!tabHeader) previousTabHeader.clear();
        })
        .visible(tabList::get)
        .build()
    );

    private final Setting<Boolean> tabFooter = sgTab.add(new BoolSetting.Builder()
        .name("tab-footer")
        .description("Dump the tab footer text.")
        .defaultValue(true)
        .onChanged(tabFooter -> {
            if (!tabFooter) previousTabFooter.clear();
        })
        .visible(tabList::get)
        .build()
    );

    // Misc

    private final Setting<Boolean> literalSetting = sgMisc.add(new BoolSetting.Builder()
        .name("literal")
        .description("Dump the string as literal text.")
        .defaultValue(true)
        .build()
    );

    // Constructor

    public Dumper() {
        super(DarkHack.CATEGORY, "dumper", "Dumps action bar, boss bar, tab, scoreboard and titles.");
        runInMainMenu = true;
    }

    @Override
    public void onDeactivate() {
        previousGuiTitle.clear();
        previousBossBar.clear();
        previousScoreboard.clear();
        previousTabHeader.clear();
        previousTabFooter.clear();
        previousTitle.clear();
        previousSubtitle.clear();
        previousOverlayMessage.clear();
    }

    // Receive Packet Event

    @EventHandler
    private void onPacketReceive(PacketEvent.Receive event) {
        if (event.packet instanceof PlayerListHeaderS2CPacket packet) {
            message("TAB_HEADER", tabList.get() && tabHeader.get(), previousTabHeader, packet.getHeader());
            message("TAB_FOOTER", tabList.get() && tabFooter.get(), previousTabFooter, packet.getFooter());
        }

        if (event.packet instanceof ScoreboardObjectiveUpdateS2CPacket packet)
            message("SCOREBOARD", scoreBoard.get(), previousScoreboard, packet.getDisplayName());

        if (event.packet instanceof TeamS2CPacket packet) {
            if (packet.getTeam().isEmpty()) return;
            message("SCOREBOARD", scoreBoard.get(), previousScoreboard, packet.getTeam().get().getPrefix());
        }

        if (event.packet instanceof BossBarS2CPacket packet) {
            BossBarS2CPacket.Action action = packet.action;

            if (action instanceof BossBarS2CPacket.AddAction)
                message("BOSS_BAR", bossBar.get(), previousBossBar, ((BossBarS2CPacket.AddAction) action).name);
            if (action instanceof BossBarS2CPacket.UpdateNameAction)
                message("BOSS_BAR", bossBar.get(), previousBossBar, ((BossBarS2CPacket.UpdateNameAction) action).name);
        }

        if (event.packet instanceof OpenScreenS2CPacket packet)
            message("GUI_TITLE", guiTitle.get(), previousGuiTitle, packet.getName());
        if (event.packet instanceof TitleS2CPacket packet)
            message("TITLE", titleBar.get(), previousTitle, packet.getTitle());
        if (event.packet instanceof SubtitleS2CPacket packet)
            message("SUB_TITLE", subtitleBar.get(), previousSubtitle, packet.getSubtitle());
        if (event.packet instanceof OverlayMessageS2CPacket packet)
            message("ACTION_BAR", actionBar.get(), previousOverlayMessage, packet.getMessage());
    }

    // Message Function

    @EventHandler(priority = EventPriority.HIGHEST)
    private void message(String buttonName, Boolean enabled, Set<Text> previousText, Text currentText) {
        if (!enabled) return;

        if (previousText.contains(currentText)) return;

        switch (buttonName) {
            case "GUI_TITLE" -> previousGuiTitle.add(currentText);
            case "TAB_HEADER" -> previousTabHeader.add(currentText);
            case "TAB_FOOTER" -> previousTabFooter.add(currentText);
            case "SCOREBOARD" -> previousScoreboard.add(currentText);
            case "BOSS_BAR" -> previousBossBar.add(currentText);
            case "TITLE" -> previousTitle.add(currentText);
            case "SUB_TITLE" -> previousSubtitle.add(currentText);
            case "ACTION_BAR" -> previousOverlayMessage.add(currentText);
        }

        MutableText copyButton = Text.literal(buttonName);
        copyButton.setStyle(copyButton.getStyle()
            .withFormatting(Formatting.UNDERLINE)
            .withClickEvent(new ClickEvent(
                ClickEvent.Action.COPY_TO_CLIPBOARD,
                literalSetting.get() ? currentText.getString() : currentText.toString()
            ))
            .withHoverEvent(new HoverEvent(
                HoverEvent.Action.SHOW_TEXT,
                Text.literal("Copy the text to your clipboard.")
            )));

        MutableText text = Text.literal("");
        text.append(copyButton);
        text.append(" ").append(currentText);

        ChatUtils.sendMsg(text);
    }

    private static final Set<Text> previousGuiTitle = new HashSet<>();

    private static final Set<Text> previousTabHeader = new HashSet<>();

    private static final Set<Text> previousTabFooter = new HashSet<>();

    private static final Set<Text> previousScoreboard = new HashSet<>();

    private static final Set<Text> previousBossBar = new HashSet<>();

    private static final Set<Text> previousTitle = new HashSet<>();

    private static final Set<Text> previousSubtitle = new HashSet<>();

    private static final Set<Text> previousOverlayMessage = new HashSet<>();
}
