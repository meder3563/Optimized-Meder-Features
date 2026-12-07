package dev.meder.omf.gui;

import dev.meder.omf.config.OmfConfig;
import dev.meder.omf.effects.KillSounds;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

import java.util.List;

public class KillSoundScreen extends Screen {

    private static final int TILE = 56;
    private static final int GAP = 10;
    private static final int MARGIN = 20;

    private final Screen parent;
    private int page = 0;

    public KillSoundScreen(Screen parent) {
        super(Component.translatable("omf.sound_title"));
        this.parent = parent;
    }

    private static Component onOff(String key, boolean value) {
        return Component.translatable(key, Component.translatable(value ? "omf.on" : "omf.off"));
    }

    @Override
    protected void init() {
        OmfConfig cfg = OmfConfig.get();
        int w = 260;
        int x = this.width / 2 - w / 2;
        int y = 34;
        int half = w / 2 - 2;
        int right = x + w / 2 + 2;

        Button titleLabel = Button.builder(this.title, b -> { }).bounds(x, 6, w, 20).build();
        titleLabel.active = false;
        this.addRenderableWidget(titleLabel);

        this.addRenderableWidget(Button.builder(onOff("omf.sound_enabled", cfg.killSoundEnabled), b -> {
            cfg.killSoundEnabled = !cfg.killSoundEnabled;
            b.setMessage(onOff("omf.sound_enabled", cfg.killSoundEnabled));
        }).bounds(x, y, half, 20).build());

        this.addRenderableWidget(Button.builder(onOff("omf.sound_random", cfg.killSoundRandom), b -> {
            cfg.killSoundRandom = !cfg.killSoundRandom;
            b.setMessage(onOff("omf.sound_random", cfg.killSoundRandom));
        }).bounds(right, y, half, 20).build());

        this.addRenderableWidget(new OmfSlider(x, y + 22, w, 20, "omf.sound_volume", 0, 200, cfg.killSoundVolume,
                v -> cfg.killSoundVolume = v));
        this.addRenderableWidget(new OmfSlider(x, y + 44, w, 20, "omf.sound_pitch", 50, 200, cfg.killSoundPitch,
                v -> cfg.killSoundPitch = v));

        // Sound tiles: click = turn on/off (up to 3 at once) + preview. Paged if they do not fit.
        List<String> ids = KillSounds.PRESETS;
        int perPage = Math.max(1, (this.width - 2 * MARGIN + GAP) / (TILE + GAP));
        int pages = Math.max(1, (ids.size() + perPage - 1) / perPage);
        if (this.page >= pages) this.page = pages - 1;
        if (this.page < 0) this.page = 0;

        int shown = Math.min(perPage, ids.size() - this.page * perPage);
        int rowWidth = shown * (TILE + GAP) - GAP;
        int startX = this.width / 2 - rowWidth / 2;
        int ty = y + 76;

        for (int i = 0; i < shown; i++) {
            String id = ids.get(this.page * perPage + i);
            Button tile = Button.builder(Component.empty(), b -> {
                        if (cfg.killSounds.contains(id)) {
                            cfg.killSounds.remove(id);
                        } else {
                            cfg.killSounds.add(id);
                            while (cfg.killSounds.size() > KillSounds.MAX_SELECTED) {
                                cfg.killSounds.remove(0);
                            }
                            KillSounds.preview(id, cfg.killSoundVolume / 100.0F, cfg.killSoundPitch / 100.0F);
                        }
                    })
                    .bounds(startX + i * (TILE + GAP), ty, TILE, TILE)
                    .tooltip(Tooltip.create(KillSounds.displayName(id)))
                    .build();
            this.addRenderableWidget(tile);
            this.addRenderableOnly(new TileRenderable(tile, this.font, TileRenderable.Kind.EFFECT,
                    KillSounds.displayName(id), () -> cfg.killSounds.contains(id)));
        }

        int ay = ty + TILE + 8;
        Button prev = Button.builder(Component.literal("<"), b -> {
            this.page = Math.max(0, this.page - 1);
            this.rebuildWidgets();
        }).bounds(this.width / 2 - 24, ay, 20, 20).build();
        prev.active = this.page > 0;
        this.addRenderableWidget(prev);
        Button next = Button.builder(Component.literal(">"), b -> {
            this.page = this.page + 1;
            this.rebuildWidgets();
        }).bounds(this.width / 2 + 4, ay, 20, 20).build();
        next.active = this.page < pages - 1;
        this.addRenderableWidget(next);

        this.addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, b -> this.onClose())
                .bounds(this.width / 2 - 50, this.height - 28, 100, 20).build());
    }

    @Override
    public void onClose() {
        this.minecraft.setScreen(this.parent);
    }

    @Override
    public void removed() {
        OmfConfig.get().clamp();
        OmfConfig.save();
    }

}
