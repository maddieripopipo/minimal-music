package com.minimalmusic.mixin;

import com.minimalmusic.MinimalConfig;
import com.minimalmusic.SongTimer;
import com.minimalmusic.client.MinimalMusicClient;
import com.minimalmusic.client.MusicControl;
import net.minecraft.client.Minecraft;
import net.minecraft.client.OptionInstance;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.sounds.MusicManager;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.Music;
import net.minecraft.sounds.Musics;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MusicManager.class)
public abstract class MusicManagerMixin implements MusicControl {
    @Shadow @Final private Minecraft minecraft;
    @Shadow private SoundInstance currentMusic;
    @Shadow private int nextSongDelay;

    @Unique private final SongTimer minimalmusic$timer = new SongTimer();

    @Inject(method = "tick", at = @At("HEAD"), cancellable = true)
    private void minimalmusic$tick(CallbackInfo ci) {
        MinimalConfig config = MinimalMusicClient.config();
        minimalmusic$applyDefaultVolume(config);
        if (!config.enabled) {
            return;
        }

        Music music = minecraft.getSituationalMusic();
        // Leave the dragon fight and the credits to Minecraft, and the title screen unless asked.
        if (music == Musics.END_BOSS || music == Musics.CREDITS
                || (minecraft.level == null && !config.limitTitleMusic)) {
            return;
        }
        ci.cancel();

        if (currentMusic != null && !minecraft.getSoundManager().isActive(currentMusic)) {
            currentMusic = null;
        }
        if (minecraft.isPaused()) {
            return;
        }
        minimalmusic$timer.tick();
        if (currentMusic == null && minimalmusic$timer.isDue(config)) {
            minimalmusic$play(config, music);
        }
    }

    @Unique
    private void minimalmusic$play(MinimalConfig config, Music music) {
        SoundEvent event = music.getEvent().value();
        if (config.legacyOnly) {
            String name = config.legacyCreative ? "legacy_with_creative" : "legacy";
            event = SoundEvent.createVariableRangeEvent(new ResourceLocation("minimalmusic", name));
        }
        currentMusic = SimpleSoundInstance.forMusic(event);
        minecraft.getSoundManager().play(currentMusic);
        // Matches vanilla, so its own timer stays quiet while this song plays.
        nextSongDelay = Integer.MAX_VALUE;
        minimalmusic$timer.songStarted(Math.random());
    }

    @Unique
    private void minimalmusic$applyDefaultVolume(MinimalConfig config) {
        if (config.defaultVolumeApplied) {
            return;
        }
        OptionInstance<Double> volume = minecraft.options.getSoundSourceOptionInstance(SoundSource.MUSIC);
        if (volume.get() > MinimalConfig.DEFAULT_VOLUME) {
            volume.set(MinimalConfig.DEFAULT_VOLUME);
            minecraft.options.save();
        }
        config.defaultVolumeApplied = true;
        MinimalMusicClient.saveConfig();
    }

    @Override
    public void minimalmusic$playNow() {
        minimalmusic$stop();
        minimalmusic$play(MinimalMusicClient.config(), minecraft.getSituationalMusic());
    }

    @Override
    public void minimalmusic$stop() {
        if (currentMusic != null) {
            minecraft.getSoundManager().stop(currentMusic);
            currentMusic = null;
        }
    }
}
