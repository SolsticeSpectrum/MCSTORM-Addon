package org.darkreaper.darkhack.mixin;

import meteordevelopment.meteorclient.MeteorClient;
import meteordevelopment.meteorclient.systems.modules.Modules;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Vec3d;
import org.darkreaper.darkhack.events.JumpEvent;
import org.darkreaper.darkhack.events.TravelEvent;
import org.darkreaper.darkhack.modules.AntiReducedDebugInfo;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerEntity.class)
public class PlayerEntityMixin {

    @Shadow
    private boolean reducedDebugInfo;

    // Player Jump

    @Inject(method = "jump", at = @At("HEAD"), cancellable = true)
    private void jump(CallbackInfo info) {
        PlayerEntity player = MinecraftClient.getInstance().player;
        JumpEvent event = MeteorClient.EVENT_BUS.post(JumpEvent.get(player));

        if (event.isCancelled()) info.cancel();
    }

    // Player Travel

    @Inject(method = "travel", at = @At("HEAD"), cancellable = true)
    private void travel(Vec3d movementInput, CallbackInfo info) {
        PlayerEntity player = MinecraftClient.getInstance().player;
        TravelEvent event = MeteorClient.EVENT_BUS.post(TravelEvent.get(player, movementInput));

        if (event.isCancelled()) info.cancel();
    }

    // Reduced Debug Info

    @Inject(method="setReducedDebugInfo", at=@At("HEAD"))
    private void setReducedDebugInfo(boolean reducedDebugInfo, CallbackInfo info) {
        if (!Modules.get().isActive(AntiReducedDebugInfo.class)) {
            this.reducedDebugInfo = reducedDebugInfo;
        }
    }
}
