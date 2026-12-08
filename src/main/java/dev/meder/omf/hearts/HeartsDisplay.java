package dev.meder.omf.hearts;

import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;

import java.util.Locale;

/**
 * Builds the health display for a player's name tag.
 * Mode 1: "heart 18 +4" after the name. Mode 2: a row of pixel hearts centered ABOVE the name,
 * with golden (absorption) hearts in a second row above it.
 * The hearts are custom font glyphs (assets/minecraft/font/default.json); invisible "space" glyphs move the cursor.
 */
public final class HeartsDisplay {

    private static final String HEART_CHAR = "\u2764";

    // glyph code points defined in assets/minecraft/font/default.json
    private static final int FULL = 0xF0A00;
    private static final int HALF = 0xF0A01;
    private static final int EMPTY = 0xF0A02;
    private static final int GOLD_FULL = 0xF0A03;
    private static final int GOLD_HALF = 0xF0A04;
    private static final int SPACE_FORWARD = 0xF0A10; // + bit index = +1, +2, +4 ... +128 pixels
    private static final int SPACE_BACK = 0xF0A20;    // + bit index = -1, -2, -4 ... -128 pixels

    private HeartsDisplay() {
    }

    public static Component decorate(Component base, Player player, int mode) {
        float health = finite(player.getHealth());
        float max = Math.max(1.0F, finite(player.getMaxHealth()));
        float absorption = finite(player.getAbsorptionAmount());

        if (mode == 1) {
            String value = health == Math.floor(health)
                    ? String.valueOf((int) health)
                    : String.format(Locale.ROOT, "%.1f", health);
            MutableComponent out = base.copy()
                    .append(Component.literal(" " + HEART_CHAR + " " + value).withStyle(ChatFormatting.RED));
            if (absorption > 0.0F) {
                String gold = absorption == Math.floor(absorption)
                        ? String.valueOf((int) absorption)
                        : String.format(Locale.ROOT, "%.1f", absorption);
                out.append(Component.literal(" +" + gold).withStyle(ChatFormatting.GOLD));
            }
            return out;
        }

        // red row: at most 10 hearts. Players with a bigger max health are scaled down to 10 hearts.
        int totalHearts = max <= 20.0F ? (int) Math.ceil(max / 2.0F) : 10;
        totalHearts = Math.max(1, Math.min(10, totalHearts));
        float hearts = max <= 20.0F ? health / 2.0F : health / max * 10.0F;
        int halves = Math.max(0, Math.min(totalHearts * 2, (int) Math.ceil(hearts * 2.0F)));
        int full = halves / 2;
        int half = halves % 2;
        int empty = Math.max(0, totalHearts - full - half);

        StringBuilder redRow = new StringBuilder();
        for (int i = 0; i < full; i++) redRow.appendCodePoint(FULL);
        if (half == 1) redRow.appendCodePoint(HALF);
        for (int i = 0; i < empty; i++) redRow.appendCodePoint(EMPTY);

        // golden row (absorption): 1 point = half a heart, at most 10 hearts
        int goldHalves = Math.max(0, Math.min(20, (int) Math.ceil(absorption)));
        StringBuilder goldRow = new StringBuilder();
        for (int i = 0; i < goldHalves / 2; i++) goldRow.appendCodePoint(GOLD_FULL);
        if (goldHalves % 2 == 1) goldRow.appendCodePoint(GOLD_HALF);

        var font = Minecraft.getInstance().font;
        int nameWidth = font.width(base);
        Component redComponent = glyphs(redRow);
        int redWidth = font.width(redComponent);

        // move back to the middle of the name, draw the red hearts
        MutableComponent out = base.copy();
        out.append(shift(-((nameWidth + redWidth) / 2)));
        out.append(redComponent);
        int cursorRight = (nameWidth + redWidth) / 2; // where the cursor is now, relative to the name start

        if (goldRow.length() > 0) {
            Component goldComponent = glyphs(goldRow);
            int goldWidth = font.width(goldComponent);
            // move to the start of the golden row so that it is centered above the name too
            out.append(shift(-((redWidth + goldWidth) / 2)));
            out.append(goldComponent);
            cursorRight = (nameWidth + goldWidth) / 2;
        }

        // return the cursor to the end of the name so the name tag width (and centering) stays unchanged
        out.append(shift(nameWidth - cursorRight));
        return out;
    }

    /** True if the player wears at least one armor piece (then an invisible player is still visible). */
    public static boolean hasArmor(Player player) {
        return !player.getItemBySlot(EquipmentSlot.HEAD).isEmpty()
                || !player.getItemBySlot(EquipmentSlot.CHEST).isEmpty()
                || !player.getItemBySlot(EquipmentSlot.LEGS).isEmpty()
                || !player.getItemBySlot(EquipmentSlot.FEET).isEmpty();
    }

    private static float finite(float value) {
        return Float.isNaN(value) || Float.isInfinite(value) ? 0.0F : Math.max(0.0F, value);
    }

    private static Component glyphs(CharSequence text) {
        return Component.literal(text.toString()).withStyle(style ->
                style.withColor(ChatFormatting.WHITE).withBold(false).withItalic(false).withObfuscated(false));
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
