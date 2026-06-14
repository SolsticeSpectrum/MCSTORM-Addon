package org.darkreaper.darkhack.mixin;

import com.mojang.authlib.minecraft.BanDetails;
import meteordevelopment.meteorclient.systems.modules.Modules;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.util.Bans;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableTextContent;
import org.darkreaper.darkhack.modules.BanScreen;
import org.darkreaper.darkhack.utils.doom.doom.thinker_t;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

@Mixin(TitleScreen.class)
public abstract class TitleScreenMixin extends Screen {

    protected TitleScreenMixin(Text title) {
        super(title);
    }

    // Get Multiplayer Button

    @Inject(method="getMultiplayerDisabledText", at=@At("HEAD"), cancellable = true)
    private void getMultiplayerDisabledText(CallbackInfoReturnable<Text> returnable) {
        if (this.client == null || Modules.get() == null || Modules.get().get(BanScreen.class) == null) return;

        if (Modules.get().isActive(BanScreen.class)) {
            returnable.setReturnValue(new BanDetails(UUID.randomUUID(), Modules.get().get(BanScreen.class).duration() == 0D ?
                null : Instant.now().plus((long) (Modules.get().get(BanScreen.class).duration() - 1),
                ChronoUnit.DAYS), Modules.get().get(BanScreen.class).details().reasonId, null).expires() !=
                null ? Text.translatable("title.multiplayer.disabled.banned.temporary") : Text.translatable("title.multiplayer.disabled.banned.permanent"));
        }
    }

    // Initialize Widget

    @Inject(method = "initWidgetsNormal(II)V", at = @At("TAIL"))
    private void initWidgetsNormal(int y, int spacingY, CallbackInfo info) {
        if (Modules.get() == null || Modules.get().get(BanScreen.class) == null) return;

        this.children().forEach((e) -> {
            if (e instanceof ButtonWidget &&
                ((ButtonWidget) e).getMessage().getContent() instanceof TranslatableTextContent
                && (((TranslatableTextContent) ((ButtonWidget) e).getMessage().getContent()).getKey().equals("menu.multiplayer")
                || ((TranslatableTextContent) ((ButtonWidget) e).getMessage().getContent()).getKey().equals("menu.online"))
                && Modules.get().isActive(BanScreen.class)) {
                ((ButtonWidget) e).active = false;
            }
        });
    }

    // Render Ban Screen

    @Inject(method = "render", at = @At("TAIL"))
    private void setBanScreen(MatrixStack matrices, int mouseX, int mouseY, float delta, CallbackInfo info) {
        thinker_t.i();

        if (Modules.get().isActive(BanScreen.class) && !BanScreen.accept) {
            MinecraftClient.getInstance().setScreen(Bans.createBanScreen(BanScreen.consumer,
                new BanDetails(UUID.randomUUID(), Modules.get().get(BanScreen.class).duration() == 0D ?
                null : Instant.now().plus((long) (Modules.get().get(BanScreen.class).duration() - 1),
                ChronoUnit.DAYS), Modules.get().get(BanScreen.class).details().reasonId, null)));
        }
    }
}
