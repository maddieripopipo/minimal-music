package com.minimalmusic.mixin;

import com.minimalmusic.client.MinimalMusicScreen;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.SoundOptionsScreen;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Adds the "Minimal Music" button to the top right of Music & Sounds. */
@Mixin(SoundOptionsScreen.class)
public abstract class SoundOptionsScreenMixin extends Screen {
    protected SoundOptionsScreenMixin(Component title) {
        super(title);
    }

    @Inject(method = "init", at = @At("TAIL"))
    private void minimalmusic$addButton(CallbackInfo ci) {
        addRenderableWidget(Button.builder(Component.translatable("minimalmusic.button"),
                        button -> minecraft.setScreen(new MinimalMusicScreen((Screen) (Object) this)))
                .bounds(width - 95, 6, 90, 20)
                .build());
    }
}
