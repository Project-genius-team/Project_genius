package sound;

import java.io.BufferedInputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.FloatControl;

import logic.game.GameEvent;
import logic.interfaces.GameEventListener;

/**
 * Plays sound effects and background music with Java Sound (javax.sound.sampled).
 * <p>
 * Java Sound is used instead of the JavaFX media classes because JavaFX stops
 * the music when too many sounds play at the same time (late waves have many
 * towers shooting). Here the music has its own audio line, so effects can never
 * cut it off.
 * <p>
 * It implements {@link GameEventListener}, so the game logic can announce events
 * without knowing anything about audio. If a sound file cannot be loaded the game
 * keeps running silently.
 */
public class SoundManager implements GameEventListener {

    /** How many copies of each effect can play at the same time. */
    private static final int COPIES_PER_EFFECT = 3;
    /** The same effect is not restarted within this many milliseconds. */
    private static final long MIN_REPLAY_GAP_MS = 80;

    private final Map<GameEvent, List<Clip>> effects = new EnumMap<>(GameEvent.class);
    private final Map<GameEvent, Long> lastPlayed = new EnumMap<>(GameEvent.class);
    private List<Clip> clickClips = new ArrayList<>();
    private Clip musicClip;
    private boolean muted = false;
    private boolean loaded = false;

    /** Loads every effect the first time a sound is needed. */
    private void loadIfNeeded() {
        if (loaded) {
            return;
        }
        loaded = true;
        put(GameEvent.SHOOT_ARROW, "arrow.wav", 0.35);
        put(GameEvent.SHOOT_CANNON, "cannon.wav", 0.5);
        put(GameEvent.SHOOT_ICE, "ice.wav", 0.35);
        put(GameEvent.ENEMY_KILLED, "kill.wav", 0.45);
        put(GameEvent.BASE_HIT, "base_hit.wav", 0.7);
        put(GameEvent.TOWER_PLACED, "place.wav", 0.6);
        put(GameEvent.TOWER_UPGRADED, "upgrade.wav", 0.6);
        put(GameEvent.TOWER_SOLD, "sell.wav", 0.6);
        put(GameEvent.WAVE_START, "wave_start.wav", 0.6);
        put(GameEvent.WAVE_CLEARED, "wave_clear.wav", 0.6);
        put(GameEvent.VICTORY, "victory.wav", 0.8);
        put(GameEvent.GAME_OVER, "game_over.wav", 0.8);
        clickClips = loadCopies("click.wav", 0.5, 2);
    }

    private void put(GameEvent event, String file, double volume) {
        List<Clip> copies = loadCopies(file, volume, COPIES_PER_EFFECT);
        if (!copies.isEmpty()) {
            effects.put(event, copies);
        }
    }

    private List<Clip> loadCopies(String file, double volume, int count) {
        List<Clip> copies = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            Clip clip = loadClip(file, volume);
            if (clip != null) {
                copies.add(clip);
            }
        }
        return copies;
    }

    /**
     * Loads a .wav file from the resources folder into memory.
     *
     * @param file   file name inside /sound/
     * @param volume 0.0 (silent) to 1.0 (full)
     * @return the clip, or {@code null} if it could not be loaded
     */
    private Clip loadClip(String file, double volume) {
        try {
            InputStream raw = getClass().getResourceAsStream("/sound/" + file);
            if (raw == null) {
                return null;
            }
            try (AudioInputStream audio = AudioSystem.getAudioInputStream(new BufferedInputStream(raw))) {
                Clip clip = AudioSystem.getClip();
                clip.open(audio);
                setVolume(clip, volume);
                return clip;
            }
        } catch (Exception e) {
            System.err.println("Could not load sound " + file + ": " + e.getMessage());
            return null;
        }
    }

    /** Converts a 0..1 volume to decibels, if the sound card supports it. */
    private void setVolume(Clip clip, double volume) {
        if (!clip.isControlSupported(FloatControl.Type.MASTER_GAIN)) {
            return;
        }
        FloatControl gain = (FloatControl) clip.getControl(FloatControl.Type.MASTER_GAIN);
        float db = (float) (20.0 * Math.log10(Math.max(0.0001, volume)));
        gain.setValue(Math.max(gain.getMinimum(), Math.min(gain.getMaximum(), db)));
    }

    /** Plays a free copy of an effect from the start. If all copies are busy, skips it. */
    private void playFrom(List<Clip> copies) {
        for (Clip clip : copies) {
            if (!clip.isRunning()) {
                clip.setFramePosition(0);
                clip.start();
                return;
            }
        }
    }

    @Override
    public void onGameEvent(GameEvent event) {
        loadIfNeeded();
        if (muted) {
            return;
        }
        List<Clip> copies = effects.get(event);
        if (copies == null) {
            return;
        }
        long now = System.currentTimeMillis();
        Long last = lastPlayed.get(event);
        if (last != null && now - last < MIN_REPLAY_GAP_MS) {
            return;
        }
        lastPlayed.put(event, now);
        playFrom(copies);
    }

    /** Plays the button click sound. */
    public void playClick() {
        loadIfNeeded();
        if (!muted) {
            playFrom(clickClips);
        }
    }

    /** Starts the looping background music. */
    public void playBackgroundMusic() {
        if (musicClip == null) {
            musicClip = loadClip("bgm.wav", 0.3);
            if (musicClip == null) {
                return;
            }
        }
        if (!muted && !musicClip.isRunning()) {
            musicClip.loop(Clip.LOOP_CONTINUOUSLY);
        }
    }

    /**
     * Restarts the music if it stopped by itself. Called regularly by the game loop
     * as a safety net, so the music never stays silent.
     */
    public void keepMusicPlaying() {
        if (musicClip != null && !muted && !musicClip.isRunning()) {
            musicClip.loop(Clip.LOOP_CONTINUOUSLY);
        }
    }

    /** Stops the background music. */
    public void stopBackgroundMusic() {
        if (musicClip != null) {
            musicClip.stop();
        }
    }

    /**
     * Stops and closes every sound so the program can exit cleanly.
     * Open audio lines can otherwise keep the program running.
     */
    public void shutdown() {
        if (musicClip != null) {
            musicClip.stop();
            musicClip.close();
            musicClip = null;
        }
        for (List<Clip> copies : effects.values()) {
            for (Clip clip : copies) {
                clip.stop();
                clip.close();
            }
        }
        effects.clear();
        for (Clip clip : clickClips) {
            clip.close();
        }
        clickClips.clear();
    }

    /** Turns all sound on or off. */
    public void toggleMute() {
        muted = !muted;
        if (muted) {
            stopBackgroundMusic();
        } else {
            playBackgroundMusic();
        }
    }

    public boolean isMuted() {
        return muted;
    }
}
