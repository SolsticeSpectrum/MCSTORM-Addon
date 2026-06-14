package org.darkreaper.darkhack.tabs;

import meteordevelopment.meteorclient.gui.GuiTheme;
import meteordevelopment.meteorclient.gui.tabs.Tab;
import meteordevelopment.meteorclient.gui.tabs.TabScreen;
import meteordevelopment.meteorclient.gui.tabs.WindowTabScreen;
import meteordevelopment.meteorclient.utils.misc.NbtUtils;
import net.minecraft.client.gui.screen.Screen;
import org.darkreaper.darkhack.systems.McStorm;

public class McStormTab extends Tab {

    public McStormTab() {
        super("MCSTORM");
    }

    @Override
    public TabScreen createScreen(GuiTheme theme) {

        return new McStormScreen(theme, this);
    }

    @Override
    public boolean isScreen(Screen screen) {
        return screen instanceof McStormScreen;
    }

    public static class McStormScreen extends WindowTabScreen {

        public McStormScreen(GuiTheme theme, Tab tab) {
            super(theme, tab);

            McStorm.get();
            McStorm.settings.onActivated();
        }

        @Override
        public void initWidgets() {
            add(McStorm.getWidget(theme)).expandX();
        }

        @Override
        public void tick() {
            super.tick();

            McStorm.settings.tick(window, theme);
        }

        @Override
        public boolean toClipboard() {
            return NbtUtils.toClipboard(McStorm.get());
        }

        @Override
        public boolean fromClipboard() {
            return NbtUtils.fromClipboard(McStorm.get());
        }
    }
}
