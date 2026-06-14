package org.darkreaper.darkhack.modules;

import meteordevelopment.meteorclient.events.world.TickEvent;
import meteordevelopment.orbit.EventHandler;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.slot.Slot;
import net.minecraft.screen.slot.SlotActionType;
import org.darkreaper.darkhack.DarkHack;
import meteordevelopment.meteorclient.systems.modules.Module;

public class AutoCraftDupe extends Module {

    // Constructor

    public AutoCraftDupe() {
        super(DarkHack.CATEGORY, "auto-craft-dupe", "Only works on 1.17.");
    }

    @Override
    public void onActivate() {
        syncedCount = -1;
    }

    // Pre Tick Event

    @EventHandler
    private void onPreTick(TickEvent.Pre event) {
        if (mc.currentScreen instanceof InventoryScreen) {
            ScreenHandler handler = mc.player.currentScreenHandler;

            if (!handler.getSlot(0).hasStack()) {
                for (int i = 1; i < 5; i++) {
                    Slot slot = handler.getSlot(i);
                    if (slot.hasStack() && slot.getStack().getCount() > 2) {
                        for (int j = 0; j < 5; j++) {
                            if (syncedCount == -1) syncedCount = slot.getStack().getCount();

                            if (syncedCount > 64) {
                                mc.interactionManager.clickSlot(handler.syncId, slot.id, 1, SlotActionType.PICKUP, mc.player);
                                mc.interactionManager.clickSlot(handler.syncId, ScreenHandler.EMPTY_SPACE_SLOT_INDEX, 0, SlotActionType.PICKUP, mc.player);
                                syncedCount /= 2;
                            } else {
                                mc.interactionManager.clickSlot(handler.syncId, handler.getSlot(0).id, 0, SlotActionType.THROW, mc.player);
                                syncedCount = syncedCount * 2 - 2;
                            }
                        }

                        return;
                    }
                }
            }

            syncedCount = -1;
        }

        syncedCount = -1;
    }

    private int syncedCount = -1;
}
