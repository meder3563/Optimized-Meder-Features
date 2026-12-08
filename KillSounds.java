package dev.meder.omf.effects;

import dev.meder.omf.OptimizedMederFeatures;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

public final class KillSounds {

    /** Sounds offered in the settings screen. */
    public static final List<String> PRESETS = List.of(
            "minecraft:entity.generic.explode",
            "minecraft:item.totem.use",
            "minecraft:entity.lightning_bolt.thunder",
            "minecraft:entity.experience_orb.pickup",
            "minecraft:entity.player.levelup",
            "minecraft:block.anvil.land",
            "minecraft:entity.firework_rocket.blast",
            "minecraft:entity.ender_dragon.growl"
    );

    /** How many sounds can be selected at once. */
    public static final int MAX_SELECTED = 3;

    private static final Set<String> WARNED = new HashSet<>();
    private static Map<String, SoundEvent> cache;

    private KillSounds() {
    }

    public static Component displayName(String id) {
        if (PRESETS.contains(id)) {
            return Component.translatable("omf.snd." + id.substring("minecraft:".length()));
        }
        return Component.literal(id);
    }

    public static SoundEvent find(String id) {
        if (id == null) return null;
        if (cache == null) {
            Map<String, SoundEvent> map = new HashMap<>();
            for (SoundEvent sound : BuiltInRegistries.SOUND_EVENT) {
                map.put(String.valueOf(BuiltInRegistries.SOUND_EVENT.getKey(sound)), sound);
            }
            cache = map;
        }
        String key = (id.contains(":") ? id : "minecraft:" + id).toLowerCase(Locale.ROOT);
        SoundEvent found = cache.get(key);
        if (found == null && WARNED.add(key)) {
            OptimizedMederFeatures.LOGGER.warn("Kill sound: unknown sound id '{}'.", id);
        }
        return found;
    }

    /** Plays the sound in the world at the given position (client side). */
    public static void play(Level level, double x, double y, double z, String id, float volume, float pitch) {
        if (volume <= 0.0F) return;
        SoundEvent sound = find(id);
        if (sound == null) return;
        level.playLocalSound(x, y, z, sound, SoundSource.PLAYERS, volume, pitch, false);
    }

    /** Plays the sound as a menu sound (used for preview in the settings screen). */
    public static void preview(String id, float volume, float pitch) {
        SoundEvent sound = find(id);
        if (sound == null) return;
        Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(sound, pitch, volume));
    }

}
