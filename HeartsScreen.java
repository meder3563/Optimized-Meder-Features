package dev.meder.omf.gui;

import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

/** Warning shown when "Done" is pressed while the "Smart hearts" mode is selected. */
public class HeartsScreen extends Screen {

    private final Screen next;
    private final Component feature;

    public HeartsScreen(Screen next, Component feature) {
        super(Component.translatable("omf.title"));
        this.next = next;
        this.feature = feature;
    }

    @Override
    protected void init() {
        int w = 300;
        int x = this.width / 2 - w / 2;
        int y = this.height / 2 - 30;

        Button line1 = Button.builder(Component.translatable("omf.warn_1", this.feature).withStyle(ChatFormatting.RED), b -> { })
                .bounds(x, y, w, 20).build();
        line1.active = false;
        this.addRenderableWidget(line1);

        Button line2 = Button.builder(Component.translatable("omf.warn_2", this.feature).withStyle(ChatFormatting.RED), b -> { })
                .bounds(x, y + 22, w, 20).build();
        line2.active = false;
        this.addRenderableWidget(line2);

        this.addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, b -> this.onClose())
                .bounds(this.width / 2 - 50, y + 54, 100, 20).build());
    }

    @Override
    public void onClose() {
        this.minecraft.setScreen(this.next);
    }

}
