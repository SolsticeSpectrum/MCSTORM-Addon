package org.darkreaper.darkhack.mixin;

import meteordevelopment.meteorclient.gui.GuiThemes;
import meteordevelopment.meteorclient.gui.widgets.containers.WTable;
import meteordevelopment.meteorclient.gui.widgets.pressable.WButton;
import meteordevelopment.meteorclient.systems.modules.misc.Notebot;
import org.darkreaper.darkhack.utils.DownloadUtils;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(value = Notebot.class, remap = false)
public class NotebotMixin {

    // Get Download Button

    @ModifyVariable(method = "Lmeteordevelopment/meteorclient/systems/modules/misc/Notebot;getWidget", at = @At("STORE"), ordinal = 0)
    private WTable wTable(WTable table) {
        WButton downloadSongs = table.add(GuiThemes.get().button("Download Songs")).expandX().minWidth(100).widget();
        downloadSongs.action = () -> DownloadUtils.downloadSongs(true);

        table.row();

        return table;
    }
}
