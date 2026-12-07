package dev.meder.omf.effects;

import com.google.gson.Gson;
import dev.meder.omf.OptimizedMederFeatures;
import dev.meder.omf.config.OmfConfig;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraftforge.fml.loading.FMLPaths;

import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.stream.Stream;

public final class KillEffectManager {

    private static final Gson GSON = new Gson();
    private static final Path DIR = FMLPaths.CONFIGDIR.get().resolve("optimizedmederfeatures").resolve("killeffects");
    private static final Map<String, KillEffectDef> EFFECTS = new LinkedHashMap<>();
    private static final Set<String> WARNED = new HashSet<>();
    private static Map<String, ParticleOptions> particleCache;

    private KillEffectManager() {
    }

    public static synchronized List<KillEffectDef> all() {
        if (EFFECTS.isEmpty()) reload();
        return new ArrayList<>(EFFECTS.values());
    }

    public static synchronized void reload() {
        EFFECTS.clear();
        WARNED.clear();

        put(new KillEffectDef("tnt", true)
                .add("minecraft:explosion_emitter", 1, 0.0, 0.0, 1.0, 0.0, 0.0)
                .add("minecraft:explosion", 4, 1.0, 0.0, 1.0, 0.0, 0.0));
        put(new KillEffectDef("fire", true)
                .add("minecraft:flame", 40, 0.0, 0.35, 0.0, 0.1, 0.0)
                .add("minecraft:lava", 10, 0.0, 0.2, 0.0, 0.1, 0.0));
        put(new KillEffectDef("totem", true)
                .add("minecraft:totem_of_undying", 50, 0.0, 0.6, 0.0, 0.1, 0.0));
        put(new KillEffectDef("hearts", true)
                .add("minecraft:heart", 12, 0.4, 0.2, 0.0, 0.05, 0.0));

        loadFiles();
    }

    /** Creates a new template effect file, returns its file name (or null on failure). */
    public static synchronized String createTemplate() {
        try {
            Files.createDirectories(DIR);
            int n = 1;
            Path file;
            do {
                file = DIR.resolve("custom_effect_" + n + ".json");
                n++;
            } while (Files.exists(file));
            String template = """
                    {
                      "name": "Новый эффект %d",
                      "particles": [
                        { "type": "minecraft:flame", "count": 30, "spread": 0.3, "speed": 0.3, "vy": 0.05 }
                      ]
                    }
                    """.formatted(n - 1);
            Files.writeString(file, template, StandardCharsets.UTF_8);
            return file.getFileName().toString();
        } catch (IOException e) {
            OptimizedMederFeatures.LOGGER.warn("Could not create effect template.", e);
            return null;
        }
    }

    /** Opens the kill effects folder in the system file manager. */
    public static void openFolder() {
        try {
            Files.createDirectories(DIR);
            String os = System.getProperty("os.name", "").toLowerCase(Locale.ROOT);
            ProcessBuilder pb;
            if (os.contains("win")) {
                pb = new ProcessBuilder("explorer.exe", DIR.toString());
            } else if (os.contains("mac")) {
                pb = new ProcessBuilder("open", DIR.toString());
            } else {
                pb = new ProcessBuilder("xdg-open", DIR.toString());
            }
            pb.start();
        } catch (Exception e) {
            OptimizedMederFeatures.LOGGER.warn("Could not open kill effects folder: {}", e.toString());
        }
    }

    private static void put(KillEffectDef def) {
        EFFECTS.put(def.id, def);
    }

    private static void loadFiles() {
        try {
            if (!Files.exists(DIR)) {
                Files.createDirectories(DIR);
                writeExamples();
            }
            List<Path> files;
            try (Stream<Path> stream = Files.list(DIR)) {
                files = stream.filter(p -> p.getFileName().toString().toLowerCase(Locale.ROOT).endsWith(".json"))
                        .sorted().toList();
            }
            for (Path file : files) {
                String fileName = file.getFileName().toString();
                String id = fileName.substring(0, fileName.length() - 5);
                if (EFFECTS.containsKey(id)) {
                    id = "file_" + id;
                }
                try (Reader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
                    KillEffectDef def = GSON.fromJson(reader, KillEffectDef.class);
                    if (def == null || def.particles == null || def.particles.isEmpty()) {
                        OptimizedMederFeatures.LOGGER.warn("Kill effect file {} has no particles, skipped.", fileName);
                        continue;
                    }
                    def.id = id;
                    def.builtin = false;
                    put(def);
                } catch (Exception e) {
                    OptimizedMederFeatures.LOGGER.warn("Could not read kill effect file {}: {}", fileName, e.toString());
                }
            }
        } catch (IOException e) {
            OptimizedMederFeatures.LOGGER.warn("Could not access kill effects folder.", e);
        }
    }

    private static void writeExamples() throws IOException {
        String example = """
                {
                  "_help": "Это пример. Скопируй файл, измени и перезагрузи список кнопкой в настройках.",
                  "name": "Пример: искры",
                  "particles": [
                    { "type": "minecraft:end_rod", "count": 40, "spread": 0.3, "speed": 0.3 },
                    { "type": "minecraft:flame", "count": 15, "speed": 0.2, "vy": 0.05 }
                  ],
                  "sound": { "id": "minecraft:entity.firework_rocket.blast", "volume": 1.0, "pitch": 1.2 }
                }
                """;
        Files.writeString(DIR.resolve("example_sparkles.json"), example, StandardCharsets.UTF_8);

        String readme = """
                Свои килл-эффекты: каждый файл .json в этой папке = один эффект.
                Имя файла (без .json) становится id эффекта. Название в списке берётся из поля "name".
                После правки файлов открой настройки мода -> Список эффектов -> "Перезагрузить файлы".

                Поля эффекта:
                  name       - название в списке
                  particles  - список частиц, у каждой:
                    type     - id частицы, например "minecraft:flame" или "minecraft:heart"
                               (все названия показывает автодополнение команды /particle в игре)
                    count    - сколько частиц (до 1000 на одну запись, умножается на множитель из настроек)
                    spread   - случайный разброс места появления, в блоках
                    speed    - случайная скорость во все стороны
                    vx,vy,vz - фиксированная скорость (у части частиц vx = размер, например у explosion)
                    yOffset  - сдвиг по высоте от центра тела
                  sound    - необязательно, свой звук эффекта: { "id": "minecraft:...", "volume": 1.0, "pitch": 1.0 }
                             (если не указан, играет общий звук килла из настроек)
                Работают только частицы без параметров (flame, heart, end_rod, totem_of_undying и подобные).
                Если файл с ошибкой, он пропускается, причину смотри в logs/latest.log.
                """;
        Files.writeString(DIR.resolve("README.txt"), readme, StandardCharsets.UTF_8);
    }

    private static ParticleOptions resolve(String type) {
        if (type == null) return null;
        if (particleCache == null) {
            Map<String, ParticleOptions> map = new HashMap<>();
            for (ParticleType<?> pt : BuiltInRegistries.PARTICLE_TYPE) {
                if (pt instanceof SimpleParticleType simple) {
                    map.put(String.valueOf(BuiltInRegistries.PARTICLE_TYPE.getKey(pt)), simple);
                }
            }
            particleCache = map;
        }
        String key = (type.contains(":") ? type : "minecraft:" + type).toLowerCase(Locale.ROOT);
        return particleCache.get(key);
    }

    public static void play(KillEffectDef def, Level level, double x, double y, double z) {
        RandomSource r = level.getRandom();
        double multiplier = OmfConfig.get().particleMultiplier / 100.0;
        int budget = 3000;
        for (KillEffectDef.ParticleDef p : def.particles) {
            ParticleOptions options = resolve(p.type);
            if (options == null) {
                if (WARNED.add(def.id + "/" + p.type)) {
                    OptimizedMederFeatures.LOGGER.warn("Kill effect '{}': unknown or unsupported particle '{}'.", def.id, p.type);
                }
                continue;
            }
            int count = Math.max(0, Math.min(1000, (int) Math.round(p.count * multiplier)));
            for (int i = 0; i < count; i++) {
                if (budget-- <= 0) return;
                double px = x + (r.nextDouble() - 0.5) * 2.0 * p.spread;
                double py = y + p.yOffset + (r.nextDouble() - 0.5) * 2.0 * p.spread;
                double pz = z + (r.nextDouble() - 0.5) * 2.0 * p.spread;
                level.addParticle(options, px, py, pz,
                        p.vx + (r.nextDouble() - 0.5) * p.speed,
                        p.vy + (r.nextDouble() - 0.5) * p.speed,
                        p.vz + (r.nextDouble() - 0.5) * p.speed);
            }
        }
    }

}
