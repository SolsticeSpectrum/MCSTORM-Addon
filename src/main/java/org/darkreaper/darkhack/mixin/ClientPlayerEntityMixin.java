package org.darkreaper.darkhack.mixin;

import meteordevelopment.meteorclient.MeteorClient;
import meteordevelopment.meteorclient.systems.modules.Modules;
import net.minecraft.entity.MovementType;
import net.minecraft.util.math.Vec3d;
import org.darkreaper.darkhack.events.ClientMoveEvent;
import org.darkreaper.darkhack.modules.EntityControl;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

import com.mojang.authlib.GameProfile;

import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.world.ClientWorld;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ClientPlayerEntity.class)
public class ClientPlayerEntityMixin extends AbstractClientPlayerEntity {

    @Shadow
    private float mountJumpStrength;

    @Shadow
    protected void autoJump(float dx, float dz) {}

    private ClientPlayerEntityMixin(ClientWorld world, GameProfile profile) {
        super(world, profile);
    }

    // Move

    @Inject(method = "move", at = @At("HEAD"), cancellable = true)
    private void move(MovementType type, Vec3d movement, CallbackInfo info) {
        ClientMoveEvent event = MeteorClient.EVENT_BUS.post(ClientMoveEvent.get(type, movement));

        if (event.isCancelled()) {
            info.cancel();
        } else if (!type.equals(event.getType()) || !movement.equals(event.getVec())) {
            double double_1 = this.getX();
            double double_2 = this.getZ();
            super.move(event.getType(), event.getVec());
            this.autoJump((float) (this.getX() - double_1), (float) (this.getZ() - double_2));
            info.cancel();
        }
    }

    // Get Jump Strength

    @Inject(method="getMountJumpStrength", at=@At("HEAD"), cancellable = true)
    private void getMountJumpStrength(CallbackInfoReturnable<Float> returnable) {
        returnable.setReturnValue(Modules.get().isActive(EntityControl.class)
            && Modules.get().get(EntityControl.class).alwaysMax() ? 1F : mountJumpStrength);
    }
}
