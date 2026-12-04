package screen;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.Canvas;
import java.awt.event.KeyEvent;

import org.junit.jupiter.api.Test;

/** KAN-35: holding 1 or 2 in the Hangar toggles a cosmetic once per press. */
class HangarTogglePressTest {
    private static final Canvas SOURCE = new Canvas();

    private static void key(final HangarScreen screen, final int id, final int code) {
        KeyEvent event = new KeyEvent(SOURCE, id, 0, 0, code, KeyEvent.CHAR_UNDEFINED);
        if (id == KeyEvent.KEY_PRESSED)
            screen.inputManager.keyPressed(event);
        else
            screen.inputManager.keyReleased(event);
    }

    @Test
    void holdingTheKeyCountsAsOnePress() {
        HangarScreen screen = new HangarScreen(448, 520, 60);
        try {
            key(screen, KeyEvent.KEY_PRESSED, KeyEvent.VK_1);
            assertTrue(screen.freshPress(0, KeyEvent.VK_1), "first frame of the press");
            for (int frame = 0; frame < 30; frame++)
                assertFalse(screen.freshPress(0, KeyEvent.VK_1), "still held on frame " + frame);
            key(screen, KeyEvent.KEY_RELEASED, KeyEvent.VK_1);
            assertFalse(screen.freshPress(0, KeyEvent.VK_1), "released");
            key(screen, KeyEvent.KEY_PRESSED, KeyEvent.VK_1);
            assertTrue(screen.freshPress(0, KeyEvent.VK_1), "a new press toggles again");
        } finally {
            key(screen, KeyEvent.KEY_RELEASED, KeyEvent.VK_1);
        }
    }

    @Test
    void theTwoKeysAreTrackedSeparately() {
        HangarScreen screen = new HangarScreen(448, 520, 60);
        try {
            key(screen, KeyEvent.KEY_PRESSED, KeyEvent.VK_1);
            assertTrue(screen.freshPress(0, KeyEvent.VK_1));
            key(screen, KeyEvent.KEY_PRESSED, KeyEvent.VK_2);
            assertTrue(screen.freshPress(1, KeyEvent.VK_2), "holding 1 does not block 2");
        } finally {
            key(screen, KeyEvent.KEY_RELEASED, KeyEvent.VK_1);
            key(screen, KeyEvent.KEY_RELEASED, KeyEvent.VK_2);
        }
    }
}
