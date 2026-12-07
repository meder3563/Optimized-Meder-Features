package dev.meder.omf.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import dev.meder.omf.OptimizedMederFeatures;
import net.minecraftforge.fml.loading.FMLPaths;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;

public class OmfConfig {

    // Item size in hands, percent (100 = vanilla)
    public int handScaleMain = 100;
    public int handScaleOff = 100;

    // Screen fire offset (vanilla = 0, lower = fire sits lower on screen)
    public int fireOffset = -30;

    // Kill effects (client-side only, particles)
    public boolean killEffectEnabled = true;
    // ids of enabled effects (built-in ids: tnt, fire, totem, hearts; custom = file name without .json)
    public java.util.Set<String> enabledKillEffects = new java.util.LinkedHashSet<>(java.util.List.of("tnt"));
    // play only one random effect out of the enabled ones
    public boolean killEffectRandom = false;

    // Particle amount multiplier for kill effects, percent (100 = as in the effect)
    public int particleMultiplier = 100;

    // Kill sound
    public boolean killSoundEnabled = true;
    public String killSoundId = "minecraft:entity.generic.explode";
    // any registered sound id; if not empty it is used instead of killSoundId
    public String killSoundCustomId = "";
    public int killSoundVolume = 100;
    public int killSoundPitch = 100;
    // also for mobs, not only players
    public boolean killEffectMobs = true;

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path PATH = FMLPaths.CONFIGDIR.get().resolve("optimizedmederfeatures.json");
    private static OmfConfig instance;

    public static synchronized OmfConfig get() {
        if (instance == null) {
            instance = read();
        }
        return instance;
    }

    private static OmfConfig read() {
        try {
            if (Files.exists(PATH)) {
                try (Reader reader = Files.newBufferedReader(PATH)) {
                    OmfConfig loaded = GSON.fromJson(reader, OmfConfig.class);
                    if (loaded != null) {
                        loaded.clamp();
                        return loaded;
                    }
                }
            }
        } catch (Exception e) {
            OptimizedMederFeatures.LOGGER.warn("Could not read config, using defaults.", e);
        }
        OmfConfig fresh = new OmfConfig();
        fresh.saveTo();
        return fresh;
    }

    public void clamp() {
        handScaleMain = Math.max(25, Math.min(200, handScaleMain));
        handScaleOff = Math.max(25, Math.min(200, handScaleOff));
        fireOffset = Math.max(-60, Math.min(20, fireOffset));
        if (enabledKillEffects == null) enabledKillEffects = new java.util.LinkedHashSet<>();
        particleMultiplier = Math.max(25, Math.min(500, particleMultiplier));
        killSoundVolume = Math.max(0, Math.min(200, killSoundVolume));
        killSoundPitch = Math.max(50, Math.min(200, killSoundPitch));
        if (killSoundId == null || killSoundId.isBlank()) killSoundId = "minecraft:entity.generic.explode";
        if (killSoundCustomId == null) killSoundCustomId = "";
    }

    public void resetToDefaults() {
        OmfConfig d = new OmfConfig();
        handScaleMain = d.handScaleMain;
        handScaleOff = d.handScaleOff;
        fireOffset = d.fireOffset;
        killEffectEnabled = d.killEffectEnabled;
        enabledKillEffects = new java.util.LinkedHashSet<>(d.enabledKillEffects);
        killEffectRandom = d.killEffectRandom;
        particleMultiplier = d.particleMultiplier;
        killSoundEnabled = d.killSoundEnabled;
        killSoundId = d.killSoundId;
        killSoundCustomId = d.killSoundCustomId;
        killSoundVolume = d.killSoundVolume;
        killSoundPitch = d.killSoundPitch;
        killEffectMobs = d.killEffectMobs;
    }

    public static void save() {
        get().saveTo();
    }

    private void saveTo() {
        try {
            Files.createDirectories(PATH.getParent());
            try (Writer writer = Files.newBufferedWriter(PATH)) {
                GSON.toJson(this, writer);
            }
        } catch (IOException e) {
            OptimizedMederFeatures.LOGGER.error("Could not save config.", e);
        }
    }

}
