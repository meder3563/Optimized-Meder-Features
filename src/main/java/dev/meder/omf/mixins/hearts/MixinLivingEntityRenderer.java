package dev.meder.omf.mixins.hearts;

import dev.meder.omf.config.OmfConfig;
import dev.meder.omf.hearts.HeartsDisplay;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntityRenderer.class)
public class MixinLivingEntityRenderer {

    /**
     * The game hides name tags of invisible players. For invisible players that wear armor (so they are visible anyway)
     * the tag may be drawn in smart mode; MixinEntityRenderer then replaces its text with hearts only.
     */
    @Inject(method = "shouldShowName", at = @At("RETURN"), cancellable = true)
    private void omf$showHeartsForArmoredInvisible(LivingEntity entity, double distanceSq, CallbackInfoReturnable<Boolean> cir) {
        if (Boolean.TRUE.equals(cir.getReturnValue())) return;
        OmfConfig cfg = OmfConfig.get();
        if (cfg.heartsMode != 3) return;
        if (!(entity instanceof Player player)) return;
        Player viewer = Minecraft.getInstance().player;
        if (viewer == null || player == viewer || distanceSq > 4096.0D) return;
        if (!player.isInvisibleTo(viewer) || !HeartsDisplay.hasArmor(player)) return;
        cir.setReturnValue(true);
    }

}
