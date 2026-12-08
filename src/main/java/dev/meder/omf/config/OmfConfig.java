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

    // Health above player names: 0 = off, 1 = number ("heart 18"), 2 = heart icons,
    // 3 = smart (icons, and also above invisible players that wear armor - hearts only, never the name)
    public int heartsMode = 2;

    // Writes what the kill effect detection sees into logs/latest.log (search for "killfx")
    public boolean debugLog = true;

    // Optimization
    // Particles farther than this (blocks) are not created, 0 = off
    public int particleDistance = 24;
    // Non-player entities farther than this (blocks) are not rendered, 0 = off (minimum effective value 16)
    public int entityDistance = 48;
    // FPS limit while the game window is not focused, 0 = off
    public int backgroundFps = 15;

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
    // up to 3 selected sounds: all of them play, or one random if killSoundRandom is on
    public java.util.List<String> killSounds = new java.util.ArrayList<>(java.util.List.of("minecraft:entity.generic.explode"));
    public boolean killSoundRandom = false;
    // any registered sound id; if not empty it plays in addition to the selected sounds
    public String killSoundCustomId = "";
    public int killSoundVolume = 100;
    public int killSoundPitch = 100;
    // also for mobs, not only players
    public boolean killEffectMobs = true;

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path PATH = FMLPaths.CONFIGDIR.get().resolve("optimizedmederfeatures.json");
    private static volatile OmfConfig instance;

    public static OmfConfig get() {
        OmfConfig current = instance;
        if (current != null) return current;
        synchronized (OmfConfig.class) {
            if (instance == null) {
                instance = read();
            }
            return instance;
        }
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
        heartsMode = Math.max(0, Math.min(3, heartsMode));
        particleDistance = Math.max(0, Math.min(64, particleDistance));
        entityDistance = Math.max(0, Math.min(128, entityDistance));
        backgroundFps = Math.max(0, Math.min(60, backgroundFps));
        particleMultiplier = Math.max(25, Math.min(500, particleMultiplier));
        killSoundVolume = Math.max(0, Math.min(200, killSoundVolume));
        killSoundPitch = Math.max(50, Math.min(200, killSoundPitch));
        if (killSounds == null) killSounds = new java.util.ArrayList<>();
        killSounds.removeIf(id -> id == null || id.isBlank());
        while (killSounds.size() > 3) killSounds.remove(0);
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
        heartsMode = d.heartsMode;
        particleDistance = d.particleDistance;
        entityDistance = d.entityDistance;
        backgroundFps = d.backgroundFps;
        particleMultiplier = d.particleMultiplier;
        killSoundEnabled = d.killSoundEnabled;
        killSounds = new java.util.ArrayList<>(d.killSounds);
        killSoundRandom = d.killSoundRandom;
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
