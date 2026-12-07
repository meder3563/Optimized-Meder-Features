package dev.meder.omf.effects;

import dev.meder.omf.config.OmfConfig;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

import java.util.ArrayList;
import java.util.List;

/** Client-side kill effects: remembers the last entity you hit and plays the enabled effects when it dies. */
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
        if (!cfg.killEffectEnabled) return;
        if (!(entity instanceof Player) && !cfg.killEffectMobs) return;

        List<KillEffectDef> active = new ArrayList<>();
        for (KillEffectDef def : KillEffectManager.all()) {
            if (cfg.enabledKillEffects.contains(def.id)) active.add(def);
        }
        if (active.isEmpty()) return;

        Level level = entity.level();
        double x = entity.getX();
        double y = entity.getY() + entity.getBbHeight() * 0.5;
        double z = entity.getZ();

        if (cfg.killEffectRandom) {
            KillEffectDef pick = active.get(level.getRandom().nextInt(active.size()));
            KillEffectManager.play(pick, level, x, y, z);
        } else {
            for (KillEffectDef def : active) {
                KillEffectManager.play(def, level, x, y, z);
            }
        }
    }

}
