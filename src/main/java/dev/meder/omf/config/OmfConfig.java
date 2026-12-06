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
    }

    public void resetToDefaults() {
        OmfConfig d = new OmfConfig();
        handScaleMain = d.handScaleMain;
        handScaleOff = d.handScaleOff;
        fireOffset = d.fireOffset;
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
