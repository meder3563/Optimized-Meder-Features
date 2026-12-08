package dev.meder.omf.mixins.hearts;

import dev.meder.omf.config.OmfConfig;
import dev.meder.omf.hearts.HeartsDisplay;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EntityRenderer.class)
public class MixinEntityRenderer {

    @Inject(method = "getNameTag", at = @At("RETURN"), cancellable = true)
    private void omf$hearts(Entity entity, CallbackInfoReturnable<Component> cir) {
        OmfConfig cfg = OmfConfig.get();
        int mode = cfg.heartsMode;
        if (mode <= 0 || !(entity instanceof Player player)) return;
        Component base = cir.getReturnValue();
        if (base == null) return;
        try {
            Player viewer = Minecraft.getInstance().player;
            if (viewer != null && player != viewer && player.isInvisibleTo(viewer)) {
                // invisible player: only in smart mode and with armor on, and then ONLY hearts, never the name
                if (mode != 3 || !HeartsDisplay.hasArmor(player)) return;
                cir.setReturnValue(HeartsDisplay.decorate(Component.empty(), player, mode));
                return;
            }
            cir.setReturnValue(HeartsDisplay.decorate(base, player, mode));
        } catch (Throwable ignored) {
            // never break the name tag: keep it as it is if anything goes wrong
        }
    }

}
