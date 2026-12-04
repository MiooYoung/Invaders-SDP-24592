package audio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.BufferedInputStream;
import java.io.InputStream;
import java.util.Optional;
import java.util.OptionalInt;

import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;

import org.junit.jupiter.api.Test;

import records.PersonalBestComparison;

/** Track choice, celebration rule and bundled asset of the team theme (KAN-38). */
class TeamThemeTest {

    @Test
    void usesBundledLoopWhenNoLocalTrackIsInstalled() {
        assertEquals(TeamTheme.BUNDLED_PATH, TeamTheme.resolvePath(path -> false));
    }

    @Test
    void prefersLocalTrackWhenInstalled() {
        assertEquals(TeamTheme.LOCAL_PATH,
                TeamTheme.resolvePath(TeamTheme.LOCAL_PATH::equals));
    }

    @Test
    void labelsTellLocalAndBundledTracksApart() {
        String bundled = TeamTheme.nowPlayingLabel(TeamTheme.BUNDLED_PATH);
        String local = TeamTheme.nowPlayingLabel(TeamTheme.LOCAL_PATH);
        assertTrue(bundled.contains("Chinese Can Fly"));
        assertTrue(local.contains("local"));
        assertNotEquals(bundled, local);
    }

    @Test
    void celebratesOnlyAStrictlyHigherPersonalBest() {
        assertTrue(TeamTheme.celebratesNewBest(
                Optional.of(new PersonalBestComparison(1200, OptionalInt.of(1000)))));
        assertFalse(TeamTheme.celebratesNewBest(
                Optional.of(new PersonalBestComparison(1000, OptionalInt.of(1000)))), "tie");
        assertFalse(TeamTheme.celebratesNewBest(
                Optional.of(new PersonalBestComparison(800, OptionalInt.of(1000)))), "lower");
        assertFalse(TeamTheme.celebratesNewBest(
                Optional.of(new PersonalBestComparison(500, OptionalInt.empty()))), "first run");
        assertFalse(TeamTheme.celebratesNewBest(Optional.empty()), "no comparison");
        assertFalse(TeamTheme.celebratesNewBest(null), "null");
    }

    @Test
    void bundledLoopIsAMixerCompatibleWav() throws Exception {
        InputStream raw = TeamTheme.class.getClassLoader()
                .getResourceAsStream(TeamTheme.BUNDLED_PATH);
        assertNotNull(raw, "bundled theme missing from the classpath");
        try (AudioInputStream stream = AudioSystem.getAudioInputStream(
                new BufferedInputStream(raw))) {
            AudioFormat format = stream.getFormat();
            assertTrue(AudioMixer.FORMAT.matches(format),
                    "bundled theme should already match the mixer format: " + format);
            double seconds = stream.getFrameLength() / format.getFrameRate();
            assertTrue(seconds > 20 && seconds < 40, "unexpected loop length " + seconds);
        }
    }
}
