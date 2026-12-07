package dev.meder.omf.effects;

import dev.meder.omf.config.OmfConfig;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

import java.util.ArrayList;
import java.util.List;

/** Client-side kill effects: remembers the last entity you hit and plays particles and sound when it dies. */
public final class KillEffects {

    private static Entity target;
    private static long hitTime;

    private KillEffects() {
    }

    public static void onAttack(Entity attacked) {
        target = attacked;
        hitTime = System.currentTimeMillis();
    }

    public static void tick() {
        if (target == null) return;
        if (System.currentTimeMillis() - hitTime > 8000L) {
            target = null;
            return;
        }
        if (target instanceof LivingEntity living && living.isDeadOrDying()) {
            target = null;
            trigger(living);
        }
    }

    private static void trigger(LivingEntity entity) {
        OmfConfig cfg = OmfConfig.get();
        if (!(entity instanceof Player) && !cfg.killEffectMobs) return;

        Level level = entity.level();
        double x = entity.getX();
        double y = entity.getY() + entity.getBbHeight() * 0.5;
        double z = entity.getZ();

        List<KillEffectDef> played = new ArrayList<>();
        if (cfg.killEffectEnabled) {
            List<KillEffectDef> active = new ArrayList<>();
            for (KillEffectDef def : KillEffectManager.all()) {
                if (cfg.enabledKillEffects.contains(def.id)) active.add(def);
            }
            if (!active.isEmpty()) {
                if (cfg.killEffectRandom) {
                    played.add(active.get(level.getRandom().nextInt(active.size())));
                } else {
                    played.addAll(active);
                }
                for (KillEffectDef def : played) {
                    KillEffectManager.play(def, level, x, y, z);
                }
            }
        }

        if (cfg.killSoundEnabled) {
            playSounds(cfg, level, x, y, z, played);
        }
    }

    private static void playSounds(OmfConfig cfg, Level level, double x, double y, double z, List<KillEffectDef> played) {
        float volume = cfg.killSoundVolume / 100.0F;
        boolean needGlobal = played.isEmpty();
        for (KillEffectDef def : played) {
            if (def.sound != null && def.sound.id != null && !def.sound.id.isBlank()) {
                KillSounds.play(level, x, y, z, def.sound.id, (float) def.sound.volume * volume, (float) def.sound.pitch);
            } else {
                needGlobal = true;
            }
        }
        if (needGlobal) {
            List<String> ids = new ArrayList<>(cfg.killSounds);
            if (cfg.killSoundCustomId != null && !cfg.killSoundCustomId.isBlank()) {
                ids.add(cfg.killSoundCustomId);
            }
            if (ids.isEmpty()) return;
            float pitch = cfg.killSoundPitch / 100.0F;
            if (cfg.killSoundRandom) {
                String id = ids.get(level.getRandom().nextInt(ids.size()));
                KillSounds.play(level, x, y, z, id, volume, pitch);
            } else {
                for (String id : ids) {
                    KillSounds.play(level, x, y, z, id, volume, pitch);
                }
            }
        }
    }

}
