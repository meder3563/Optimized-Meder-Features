package dev.meder.omf.effects;

import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;

/** One kill effect: a named list of particle bursts. Loaded from a JSON file or built in. */
public class KillEffectDef {

    /** Display name (custom effects). */
    public String name;

    public List<ParticleDef> particles = new ArrayList<>();

    /** Optional own sound of this effect (otherwise the global kill sound is used). */
    public SoundDef sound;

    public transient String id;
    public transient boolean builtin;

    public KillEffectDef() {
    }

    public KillEffectDef(String id, boolean builtin) {
        this.id = id;
        this.builtin = builtin;
    }

    public Component displayName() {
        if (this.builtin) {
            return Component.translatable("omf.effect." + this.id);
        }
        return Component.literal(this.name == null || this.name.isBlank() ? this.id : this.name);
    }

    public KillEffectDef add(String type, int count, double spread, double speed, double vx, double vy, double vz) {
        ParticleDef p = new ParticleDef();
        p.type = type;
        p.count = count;
        p.spread = spread;
        p.speed = speed;
        p.vx = vx;
        p.vy = vy;
        p.vz = vz;
        this.particles.add(p);
        return this;
    }

    public static class SoundDef {
        /** Sound id, e.g. "minecraft:entity.firework_rocket.blast". */
        public String id;
        public double volume = 1.0;
        public double pitch = 1.0;
    }

    public static class ParticleDef {
        /** Particle id, e.g. "minecraft:flame". */
        public String type;
        /** How many particles (max 200 per entry). */
        public int count = 1;
        /** Random spawn offset in blocks. */
        public double spread = 0.0;
        /** Random speed in every direction. */
        public double speed = 0.0;
        /** Fixed velocity (for some particles, like explosion, vx is the size). */
        public double vx = 0.0;
        public double vy = 0.0;
        public double vz = 0.0;
        /** Height shift from the body center. */
        public double yOffset = 0.0;
    }

}
