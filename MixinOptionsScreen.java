package dev.meder.omf.mixins.gui;

import dev.meder.omf.gui.IconRenderable;
import dev.meder.omf.gui.OmfConfigScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(OptionsScreen.class)
public abstract class MixinOptionsScreen extends Screen {

    protected MixinOptionsScreen(Component title) {
        super(title);
    }

    @Inject(method = "init", at = @At("TAIL"))
    private void omf$addSettingsButton(CallbackInfo ci) {
        Screen self = this;
        int size = 24;
        int bx = this.width - size - 4;
        int by = 4;
        Button button = Button.builder(Component.empty(), b -> Minecraft.getInstance().setScreen(new OmfConfigScreen(self)))
                .bounds(bx, by, size, size)
                .tooltip(Tooltip.create(Component.translatable("omf.open")))
                .build();
        this.addRenderableWidget(button);
        this.addRenderableOnly(new IconRenderable(button, bx + 2, by + 2));
    }

}
