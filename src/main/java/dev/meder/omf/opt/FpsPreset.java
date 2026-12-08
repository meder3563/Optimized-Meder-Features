package dev.meder.omf.opt;

import net.minecraft.client.Minecraft;
import net.minecraft.client.OptionInstance;
import net.minecraft.client.Options;

/** One-click bundle of vanilla video settings that cost the most FPS. */
public final class FpsPreset {

    private FpsPreset() {
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    public static void apply() {
        Options options = Minecraft.getInstance().options;
        options.renderDistance().set(8);
        options.simulationDistance().set(6);
        options.entityShadows().set(false);
        options.biomeBlendRadius().set(1);

        // Particles "decreased": found by name from the option's own enum, so no class import is needed
        var particles = options.particles();
        Enum<?> current = particles.get();
        for (Object constant : current.getDeclaringClass().getEnumConstants()) {
            if ("DECREASED".equals(((Enum<?>) constant).name())) {
                ((OptionInstance) particles).set(constant);
                break;
            }
        }

        options.save();
    }

}
