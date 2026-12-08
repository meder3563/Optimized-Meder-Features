package dev.meder.omf.opt;

import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.ParticleStatus;

/** One-click bundle of vanilla video settings that cost the most FPS. */
public final class FpsPreset {

    private FpsPreset() {
    }

    public static void apply() {
        Options options = Minecraft.getInstance().options;
        options.renderDistance().set(8);
        options.simulationDistance().set(6);
        options.particles().set(ParticleStatus.DECREASED);
        options.entityShadows().set(false);
        options.biomeBlendRadius().set(1);
        options.save();
    }

}
