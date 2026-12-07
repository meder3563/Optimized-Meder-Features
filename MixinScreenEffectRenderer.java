package dev.meder.omf.mixins.fire;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.meder.omf.config.OmfConfig;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.ScreenEffectRenderer;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ScreenEffectRenderer.class)
public class MixinScreenEffectRenderer {

    @Inject(method = "renderFire", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/PoseStack;pushPose()V", shift = At.Shift.AFTER))
    private static void omf$fireHeight(PoseStack poseStack, MultiBufferSource buffer, TextureAtlasSprite sprite, CallbackInfo ci) {
        poseStack.translate(0.0F, OmfConfig.get().fireOffset / 100F, 0.0F);
    }

}
