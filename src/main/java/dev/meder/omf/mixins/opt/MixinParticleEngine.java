package dev.meder.omf.mixins.opt;

import dev.meder.omf.config.OmfConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.particles.ParticleOptions;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ParticleEngine.class)
public class MixinParticleEngine {

    /** Do not even create particles that are too far away from the player. */
    @Inject(method = "createParticle", at = @At("HEAD"), cancellable = true)
    private void omf$cullFarParticles(ParticleOptions options, double x, double y, double z,
                                      double vx, double vy, double vz, CallbackInfoReturnable<Particle> cir) {
        int limit = OmfConfig.get().particleDistance;
        if (limit <= 0) return;
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null) return;
        double dx = player.getX() - x;
        double dy = player.getY() - y;
        double dz = player.getZ() - z;
        if (dx * dx + dy * dy + dz * dz > (double) limit * (double) limit) {
            cir.setReturnValue(null);
        }
    }

}
