package com.minimalmusic.client;

import com.minimalmusic.MinimalConfig;
import net.minecraft.client.OptionInstance;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundSource;

import java.util.Locale;
import java.util.function.IntConsumer;
import java.util.function.IntFunction;

public class MinimalMusicScreen extends Screen {
    private final Screen parent;

    public MinimalMusicScreen(Screen parent) {
        super(Component.translatable("minimalmusic.title"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        MinimalConfig config = MinimalMusicClient.config();
        OptionInstance<Double> volume = minecraft.options.getSoundSourceOptionInstance(SoundSource.MUSIC);
        int left = width / 2 - 155;
        int right = width / 2 + 5;

        addRenderableWidget(toggle(left, 36, 150, "enabled", config.enabled, value -> {
            config.enabled = value;
            rebuildWidgets();
        }, true));
        addRenderableWidget(new IntSlider(right, 36, 150, 0, 100, (int) Math.round(volume.get() * 100),
                value -> Component.translatable("minimalmusic.volume", value),
                value -> volume.set(value / 100.0)));

        addRenderableWidget(new IntSlider(left, 60, 310, 1, 120, config.intervalMinutes,
                value -> Component.translatable("minimalmusic.interval", value,
                        String.format(Locale.ROOT, "%.2f", value / 20.0)),
                value -> config.intervalMinutes = value));

        addRenderableWidget(new IntSlider(left, 84, 150, 0, 50, config.variationPercent,
                value -> Component.translatable("minimalmusic.variation", value),
                value -> config.variationPercent = value));
        addRenderableWidget(new IntSlider(right, 84, 150, 0, 60, config.firstSongMinutes,
                value -> Component.translatable("minimalmusic.first_delay", value),
                value -> config.firstSongMinutes = value));

        addRenderableWidget(toggle(left, 108, 150, "legacy", config.legacyOnly, value -> {
            config.legacyOnly = value;
            rebuildWidgets();
        }, true));
        CycleButton<Boolean> creative = addRenderableWidget(toggle(right, 108, 150, "creative",
                config.legacyCreative, value -> config.legacyCreative = value, true));
        creative.active = config.legacyOnly;

        addRenderableWidget(toggle(left, 132, 310, "title_music", config.limitTitleMusic,
                value -> config.limitTitleMusic = value, false));

        MusicControl music = (MusicControl) minecraft.getMusicManager();
        Button play = addRenderableWidget(Button.builder(Component.translatable("minimalmusic.play"),
                button -> music.minimalmusic$playNow()).bounds(left, 156, 150, 20).build());
        // On the title screen Minecraft would cut the song off unless the mod controls that music.
        play.active = config.enabled && (minecraft.level != null || config.limitTitleMusic);
        addRenderableWidget(Button.builder(Component.translatable("minimalmusic.stop"),
                button -> music.minimalmusic$stop()).bounds(right, 156, 150, 20).build());

        addRenderableWidget(Button.builder(Component.translatable("minimalmusic.reset"), button -> {
            config.resetSettings();
            volume.set(MinimalConfig.DEFAULT_VOLUME);
            rebuildWidgets();
        }).bounds(left, 184, 150, 20).build());
        addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, button -> onClose())
                .bounds(right, 184, 150, 20).build());
    }

    private CycleButton<Boolean> toggle(int x, int y, int w, String key, boolean current,
                                        java.util.function.Consumer<Boolean> setter, boolean hasTooltip) {
        CycleButton.Builder<Boolean> builder = CycleButton.onOffBuilder(current);
        if (hasTooltip) {
            Tooltip tooltip = Tooltip.create(Component.translatable("minimalmusic." + key + ".tooltip"));
            builder.withTooltip(value -> tooltip);
        }
        return builder.create(x, y, w, 20, Component.translatable("minimalmusic." + key),
                (button, value) -> setter.accept(value));
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        renderBackground(graphics);
        graphics.drawCenteredString(font, title, width / 2, 15, 0xFFFFFF);
        super.render(graphics, mouseX, mouseY, delta);
    }

    @Override
    public void onClose() {
        minecraft.setScreen(parent);
    }

    @Override
    public void removed() {
        MinimalMusicClient.saveConfig();
        minecraft.options.save();
    }

    private static class IntSlider extends AbstractSliderButton {
        private final int min;
        private final int max;
        private final IntFunction<Component> label;
        private final IntConsumer setter;

        IntSlider(int x, int y, int width, int min, int max, int current,
                  IntFunction<Component> label, IntConsumer setter) {
            super(x, y, width, 20, CommonComponents.EMPTY, (double) (current - min) / (max - min));
            this.min = min;
            this.max = max;
            this.label = label;
            this.setter = setter;
            updateMessage();
        }

        private int current() {
            return min + (int) Math.round(value * (max - min));
        }

        @Override
        protected void updateMessage() {
            setMessage(label.apply(current()));
        }

        @Override
        protected void applyValue() {
            setter.accept(current());
        }
    }
}
