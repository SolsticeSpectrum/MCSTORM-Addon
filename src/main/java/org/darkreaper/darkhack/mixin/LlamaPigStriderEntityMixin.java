package org.darkreaper.darkhack.mixin;

import meteordevelopment.meteorclient.MeteorClient;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.passive.AbstractHorseEntity;
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.entity.passive.PigEntity;
import net.minecraft.entity.passive.StriderEntity;
import net.minecraft.world.World;
import org.darkreaper.darkhack.events.EntityControlEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({AbstractHorseEntity.class, PigEntity.class, StriderEntity.class})
public abstract class LlamaPigStriderEntityMixin extends AnimalEntity {

    private LlamaPigStriderEntityMixin(EntityType<? extends AnimalEntity> entityType, World world) {
        super(entityType, world);
    }

    // Boolean

    @Inject(method = "isSaddled", at = @At("TAIL"), cancellable = true)
    private void isSaddled(CallbackInfoReturnable<Boolean> returnable) {
        EntityControlEvent event = MeteorClient.EVENT_BUS.post(EntityControlEvent.get(returnable.getReturnValue()));
        returnable.setReturnValue(event.canBeControlled);
    }
}
