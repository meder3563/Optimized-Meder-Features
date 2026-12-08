package dev.meder.omf.mixins.opt;

import dev.meder.omf.config.OmfConfig;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EntityRenderer.class)
public class MixinEntityRendererCulling {

    /** Skip rendering of far non-player entities (mobs, items, projectiles...). Players and huge entities are never skipped. */
    @Inject(method = "shouldRender", at = @At("HEAD"), cancellable = true)
    private void omf$cullFarEntities(Entity entity, Frustum frustum, double camX, double camY, double camZ,
                                     CallbackInfoReturnable<Boolean> cir) {
        int limit = OmfConfig.get().entityDistance;
        if (limit <= 0 || entity instanceof Player || entity.getBbWidth() >= 3.0F) return;
        double max = Math.max(16, limit);
        double dx = entity.getX() - camX;
        double dy = entity.getY() - camY;
        double dz = entity.getZ() - camZ;
        if (dx * dx + dy * dy + dz * dz > max * max) {
            cir.setReturnValue(false);
        }
    }

}
