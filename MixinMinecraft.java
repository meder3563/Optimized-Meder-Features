package dev.meder.omf.mixins.opt;

import dev.meder.omf.config.OmfConfig;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Minecraft.class)
public class MixinMinecraft {

    /** Lower FPS limit while the window is not focused. */
    @Inject(method = "getFramerateLimit", at = @At("RETURN"), cancellable = true)
    private void omf$backgroundFps(CallbackInfoReturnable<Integer> cir) {
        int limit = OmfConfig.get().backgroundFps;
        if (limit <= 0) return;
        if (!Minecraft.getInstance().isWindowActive()) {
            cir.setReturnValue(Math.min(cir.getReturnValue(), Math.max(5, limit)));
        }
    }

}
