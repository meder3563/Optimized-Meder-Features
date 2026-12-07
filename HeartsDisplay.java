package dev.meder.omf.hearts;

import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.entity.player.Player;

import java.util.Locale;

/**
 * Builds the health display for a player's name tag.
 * Mode 1: "heart 18" after the name. Mode 2: a row of pixel hearts centered ABOVE the name
 * (custom font glyphs from assets/minecraft/font/default.json + invisible "space" glyphs to move the cursor).
 */
public final class HeartsDisplay {

    private static final String HEART_CHAR = "\u2764";

    // glyph code points defined in assets/minecraft/font/default.json
    private static final int FULL = 0xF0A00;
    private static final int HALF = 0xF0A01;
    private static final int EMPTY = 0xF0A02;
    private static final int SPACE_FORWARD = 0xF0A10; // + bit index = +1, +2, +4 ... +128 pixels
    private static final int SPACE_BACK = 0xF0A20;    // + bit index = -1, -2, -4 ... -128 pixels

    private HeartsDisplay() {
    }

    public static Component decorate(Component base, Player player, int mode) {
        float health = Math.max(0.0F, player.getHealth());
        float max = Math.max(1.0F, player.getMaxHealth());

        if (mode == 1) {
            String value = health == Math.floor(health)
                    ? String.valueOf((int) health)
                    : String.format(Locale.ROOT, "%.1f", health);
            return base.copy().append(Component.literal(" " + HEART_CHAR + " " + value).withStyle(ChatFormatting.RED));
        }

        // how many half-hearts are filled, out of at most 10 hearts
        int totalHearts = max <= 20.0F ? (int) Math.ceil(max / 2.0F) : 10;
        float hearts = max <= 20.0F ? health / 2.0F : health / max * 10.0F;
        int halves = Math.max(0, Math.min(totalHearts * 2, (int) Math.ceil(hearts * 2.0F)));
        int full = halves / 2;
        int half = halves % 2;
        int empty = Math.max(0, totalHearts - full - half);

        StringBuilder row = new StringBuilder();
        for (int i = 0; i < full; i++) row.appendCodePoint(FULL);
        if (half == 1) row.appendCodePoint(HALF);
        for (int i = 0; i < empty; i++) row.appendCodePoint(EMPTY);

        Component heartsRow = Component.literal(row.toString()).withStyle(style ->
                style.withColor(ChatFormatting.WHITE).withBold(false).withItalic(false).withObfuscated(false));

        var font = Minecraft.getInstance().font;
        int nameWidth = font.width(base);
        int heartsWidth = font.width(heartsRow);

        // move back to the middle of the name, draw the hearts, then move forward so the total width stays = name width
        MutableComponent out = base.copy();
        out.append(shift(-((nameWidth + heartsWidth) / 2)));
        out.append(heartsRow);
        out.append(shift((nameWidth - heartsWidth) / 2));
        return out;
    }

    /** Invisible cursor movement by the given number of pixels (negative = back). */
    private static Component shift(int pixels) {
        int amount = Math.min(255, Math.abs(pixels));
        if (amount == 0) return Component.empty();
        int base = pixels > 0 ? SPACE_FORWARD : SPACE_BACK;
        StringBuilder sb = new StringBuilder();
        for (int bit = 0; bit < 8; bit++) {
            if ((amount >> bit & 1) == 1) sb.appendCodePoint(base + bit);
        }
        return Component.literal(sb.toString());
    }

}
