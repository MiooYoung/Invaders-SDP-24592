package records;

import static org.junit.jupiter.api.Assertions.*;

import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class NotificationQueueVerificationTest {
    @TempDir Path directory;

    @Test
    void notificationsKeepOrderAndDuplicatesDoNotRepeat() {
        RecordsService service = new RecordsService(directory.resolve("profile.properties"));
        try {
            service.startRun("first");
            assertTrue(service.enemyDefeated("first", "enemy"));
            assertFalse(service.enemyDefeated("first", "enemy"));
            service.activeDuration("first", 60000);
            service.activeDuration("first", 60000);
            assertEquals(List.of(Achievement.FIRST_ENEMY, Achievement.SIXTY_SECONDS),
                    service.getCurrentRunUnlocks());
            assertEquals(Achievement.FIRST_ENEMY, service.pollNotification());
            assertEquals(Achievement.SIXTY_SECONDS, service.pollNotification());
            assertNull(service.pollNotification());
            assertNotNull(service.getUnlockTime(Achievement.FIRST_ENEMY));
            assertNotNull(service.getUnlockTime(Achievement.SIXTY_SECONDS));
        } finally { service.close(); }
    }

    @Test
    void summaryOnlyContainsUnlocksFromCurrentRun() {
        RecordsService service = new RecordsService(directory.resolve("profile.properties"));
        try {
            service.startRun("first");
            service.enemyDefeated("first", "enemy");
            assertTrue(service.completeRun(new RunRecord("first", 100, 1, 1000, 1000)));
            assertEquals(List.of(Achievement.FIRST_ENEMY, Achievement.FIRST_RUN), service.getCurrentRunUnlocks());
            service.startRun("second");
            assertTrue(service.getCurrentRunUnlocks().isEmpty());
            service.enemyDefeated("second", "enemy");
            assertTrue(service.completeRun(new RunRecord("second", 101, 1, 1000, 2000)));
            assertEquals(List.of(Achievement.BEAT_HIGH_SCORE), service.getCurrentRunUnlocks());
            assertFalse(service.completeRun(new RunRecord("second", 101, 1, 1000, 2000)));
            assertEquals(List.of(Achievement.BEAT_HIGH_SCORE), service.getCurrentRunUnlocks());
        } finally { service.close(); }
    }
}
