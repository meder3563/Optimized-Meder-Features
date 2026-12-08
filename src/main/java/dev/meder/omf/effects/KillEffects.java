package dev.meder.omf.effects;

import dev.meder.omf.OptimizedMederFeatures;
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

    private static void debug(String message, Object... args) {
        if (OmfConfig.get().debugLog) {
            OptimizedMederFeatures.LOGGER.info("[killfx] " + message, args);
        }
    }

    public static void onAttack(Entity attacked) {
        target = attacked;
        hitTime = System.currentTimeMillis();
        debug("attack registered: '{}' id={} type={}", attacked.getName().getString(), attacked.getId(), attacked.getClass().getSimpleName());
    }

    /** Called when the client receives the "entity died" event (works on servers where health is hidden). */
    public static void onDeathEvent(LivingEntity dead) {
        if (target == null) return;
        if (dead.getId() != target.getId()) {
            debug("death event for id={} but tracked target is id={}", dead.getId(), target.getId());
            return;
        }
        if (System.currentTimeMillis() - hitTime > 8000L) {
            debug("death event for the target came too late (>8s after the hit), ignored");
            target = null;
            return;
        }
        debug("death event received for the target -> trigger");
        target = null;
        trigger(dead);
    }

    public static void tick() {
        if (target == null) return;
        if (System.currentTimeMillis() - hitTime > 8000L) {
            debug("no death seen within 8s after the hit, target forgotten (target removed={}, health={})",
                    target.isRemoved(), target instanceof LivingEntity l ? l.getHealth() : -1.0F);
            target = null;
            return;
        }
        if (target instanceof LivingEntity living && living.isDeadOrDying()) {
            debug("health-based death detected -> trigger");
            target = null;
            trigger(living);
        }
    }

    private static void trigger(LivingEntity entity) {
        OmfConfig cfg = OmfConfig.get();
        debug("trigger: effects={}, sound={}, mobs={}, enabledEffects={}",
                cfg.killEffectEnabled, cfg.killSoundEnabled, cfg.killEffectMobs, cfg.enabledKillEffects);
        if (!(entity instanceof Player) && !cfg.killEffectMobs) {
            debug("skipped: target is not a player and 'on mobs' is off");
            return;
        }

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
