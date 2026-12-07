package dev.meder.omf.mixins.killeffect;

import dev.meder.omf.effects.KillEffects;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LocalPlayer.class)
public class MixinLocalPlayer {

    @Inject(method = "tick", at = @At("TAIL"))
    private void omf$tick(CallbackInfo ci) {
        KillEffects.tick();
    }

}
