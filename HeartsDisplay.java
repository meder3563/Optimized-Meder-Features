package dev.meder.omf.hearts;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.entity.player.Player;

import java.util.Locale;

/** Builds the "health" part that is added after a player's name above their head. */
public final class HeartsDisplay {

    private static final String HEART = "\u2764";

    private HeartsDisplay() {
    }

    public static Component decorate(Component base, Player player, int mode) {
        float health = Math.max(0.0F, player.getHealth());
        float max = Math.max(1.0F, player.getMaxHealth());

        MutableComponent out = base.copy();
        out.append(Component.literal(" "));

        if (mode == 1) {
            String value = health == Math.floor(health)
                    ? String.valueOf((int) health)
                    : String.format(Locale.ROOT, "%.1f", health);
            out.append(Component.literal(HEART + " " + value).withStyle(ChatFormatting.RED));
        } else {
            int total = Math.min(20, (int) Math.ceil(max / 2.0F));
            int full = Math.min(total, (int) Math.ceil(health / 2.0F));
            if (full > 0) {
                out.append(Component.literal(HEART.repeat(full)).withStyle(ChatFormatting.RED));
            }
            if (total - full > 0) {
                out.append(Component.literal(HEART.repeat(total - full)).withStyle(ChatFormatting.DARK_GRAY));
            }
        }
        return out;
    }

}
