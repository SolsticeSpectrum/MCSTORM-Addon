package org.darkreaper.darkhack.mixin;

import meteordevelopment.meteorclient.systems.modules.Modules;
import net.minecraft.block.entity.SignBlockEntity;
import net.minecraft.client.gui.screen.ingame.AbstractSignEditScreen;
import net.minecraft.util.math.BlockPos;
import org.darkreaper.darkhack.modules.SignRestorer;
import org.darkreaper.darkhack.utils.SignData;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractSignEditScreen.class)
public abstract class AbstractSignEditScreenMixin {

    @Shadow
    @Final
    protected String[] text;

    @Shadow
    @Final
    protected SignBlockEntity blockEntity;

    // Init

    @Inject(method = "init()V", at = @At("HEAD"))
    private void onInit(CallbackInfo info) {
        if (Modules.get().isActive(SignRestorer.class)) {
            BlockPos pos = blockEntity.getPos();
            SignData data = SignRestorer.signData.get(pos.getX() + " " + pos.getY() + " " + pos.getZ());
            if (data == null) return;

            for (int i = 0; i < 4; i++) text[i] = data.text[i];

            finishEditing();
        }
    }

    // Finish Function

    @Shadow
    private void finishEditing() {}
}
