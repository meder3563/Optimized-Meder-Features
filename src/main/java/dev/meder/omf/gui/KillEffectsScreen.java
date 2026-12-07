package dev.meder.omf.gui;

import dev.meder.omf.config.OmfConfig;
import dev.meder.omf.effects.KillEffectDef;
import dev.meder.omf.effects.KillEffectManager;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

import java.util.List;

public class KillEffectsScreen extends Screen {

    private static final int TILE = 56;
    private static final int GAP = 10;
    private static final int MARGIN = 20;

    private final Screen parent;
    private int page = 0;

    public KillEffectsScreen(Screen parent) {
        super(Component.translatable("omf.effects_list"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        OmfConfig cfg = OmfConfig.get();
        List<KillEffectDef> list = KillEffectManager.all();

        int y = MARGIN;

        // First tile: "none" - turns every effect off
        Button none = Button.builder(Component.empty(), b -> cfg.enabledKillEffects.clear())
                .bounds(MARGIN, y, TILE, TILE)
                .tooltip(Tooltip.create(Component.translatable("omf.tip_none")))
                .build();
        this.addRenderableWidget(none);
        this.addRenderableOnly(new TileRenderable(none, this.font, TileRenderable.Kind.NONE, Component.empty(),
                () -> cfg.enabledKillEffects.isEmpty()));

        // Effect tiles in a row, paged if they do not fit
        int startX = MARGIN + TILE + GAP * 2;
        int perPage = Math.max(1, (this.width - MARGIN - startX + GAP) / (TILE + GAP));
        int pages = Math.max(1, (list.size() + perPage - 1) / perPage);
        if (this.page >= pages) this.page = pages - 1;
        if (this.page < 0) this.page = 0;

        for (int i = 0; i < perPage; i++) {
            int index = this.page * perPage + i;
            if (index >= list.size()) break;
            KillEffectDef def = list.get(index);
            Button tile = Button.builder(Component.empty(), b -> {
                        if (!cfg.enabledKillEffects.remove(def.id)) {
                            cfg.enabledKillEffects.add(def.id);
                        }
                    })
                    .bounds(startX + i * (TILE + GAP), y, TILE, TILE)
                    .tooltip(Tooltip.create(def.displayName()))
                    .build();
            this.addRenderableWidget(tile);
            this.addRenderableOnly(new TileRenderable(tile, this.font, TileRenderable.Kind.EFFECT, def.displayName(),
                    () -> cfg.enabledKillEffects.contains(def.id)));
        }

        // Paging arrows (only matter when there are many effects)
        int ay = y + TILE + 8;
        Button prev = Button.builder(Component.literal("<"), b -> {
            this.page = Math.max(0, this.page - 1);
            this.rebuildWidgets();
        }).bounds(startX, ay, 20, 20).build();
        prev.active = this.page > 0;
        this.addRenderableWidget(prev);
        Button next = Button.builder(Component.literal(">"), b -> {
            this.page = this.page + 1;
            this.rebuildWidgets();
        }).bounds(startX + 24, ay, 20, 20).build();
        next.active = this.page < pages - 1;
        this.addRenderableWidget(next);

        // Bottom-right tile: "+" creates a template file and opens the folder
        int plusSize = 40;
        Button plus = Button.builder(Component.empty(), b -> {
                    KillEffectManager.createTemplate();
                    KillEffectManager.reload();
                    this.page = Integer.MAX_VALUE;
                    KillEffectManager.openFolder();
                    this.rebuildWidgets();
                })
                .bounds(this.width - plusSize - MARGIN, this.height - plusSize - MARGIN, plusSize, plusSize)
                .tooltip(Tooltip.create(Component.translatable("omf.tip_add")))
                .build();
        this.addRenderableWidget(plus);
        this.addRenderableOnly(new TileRenderable(plus, this.font, TileRenderable.Kind.PLUS, Component.empty(), null));

        // Reload files + back
        this.addRenderableWidget(Button.builder(Component.translatable("omf.reload"), b -> {
            KillEffectManager.reload();
            this.rebuildWidgets();
        }).bounds(this.width / 2 - 104, this.height - 28, 100, 20).build());
        this.addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, b -> this.onClose())
                .bounds(this.width / 2 + 4, this.height - 28, 100, 20).build());
    }

    @Override
    public void onClose() {
        this.minecraft.setScreen(this.parent);
    }

    @Override
    public void removed() {
        OmfConfig.save();
    }

}
