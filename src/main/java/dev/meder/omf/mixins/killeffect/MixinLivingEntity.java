package dev.meder.omf.mixins.killeffect;

import dev.meder.omf.effects.KillEffects;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEntity.class)
public class MixinLivingEntity {

    /** Event id 3 = "entity died". The server sends it for every death, so this also works on servers. */
    @Inject(method = "handleEntityEvent", at = @At("HEAD"))
    private void omf$deathEvent(byte id, CallbackInfo ci) {
        if (id == 3) {
            KillEffects.onDeathEvent((LivingEntity) (Object) this);
        }
    }

}
