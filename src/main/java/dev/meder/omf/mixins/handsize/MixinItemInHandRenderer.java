package dev.meder.omf.mixins.handsize;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.meder.omf.config.OmfConfig;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemInHandRenderer.class)
public class MixinItemInHandRenderer {

    @Inject(method = "renderItem", at = @At("HEAD"))
    private void omf$handSize(LivingEntity entity, ItemStack stack, ItemDisplayContext context, PoseStack poseStack, SubmitNodeCollector collector, int light, CallbackInfo ci) {
        boolean right = context == ItemDisplayContext.FIRST_PERSON_RIGHT_HAND;
        boolean left = context == ItemDisplayContext.FIRST_PERSON_LEFT_HAND;
        if (!right && !left) return;

        HumanoidArm arm = right ? HumanoidArm.RIGHT : HumanoidArm.LEFT;
        boolean mainHand = arm == entity.getMainArm();
        OmfConfig cfg = OmfConfig.get();
        int percent = mainHand ? cfg.handScaleMain : cfg.handScaleOff;
        if (percent != 100) {
            float s = percent / 100F;
            poseStack.scale(s, s, s);
        }
    }

}
