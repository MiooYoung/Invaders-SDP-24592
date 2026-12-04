package screen;

import static org.junit.jupiter.api.Assertions.*;

import engine.Core;
import engine.GameSettings;
import engine.GameState;
import java.lang.reflect.Field;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import records.Achievement;
import records.RecordsService;
import records.RunSession;

class NotificationDisplayVerificationTest {
    @TempDir Path directory;

    @Test
    void infiniteModeShowsQueuedNoticesInOrder() throws Exception {
        RecordsService service = new RecordsService(directory.resolve("profile.properties"));
        Field global = field(Core.class, "recordsService");
        Object previous = global.get(null);
        global.set(null, service);
        try {
            RunSession session = new RunSession("notice-run");
            service.startRun(session.getRunId());
            service.enemyDefeated(session.getRunId(), "enemy");
            service.activeDuration(session.getRunId(), 60000);
            InfiniteGameScreen screen = new InfiniteGameScreen(new GameState(1, 0, 3, 0, 0),
                    432, 490, 60, session);
            screen.initialize();
            field(Screen.class, "inputDelay").set(screen, Core.getCooldown(0));
            screen.update();
            assertEquals(Achievement.FIRST_ENEMY, field(InfiniteGameScreen.class, "visibleAchievement").get(screen));
            assertTrue(field(InfiniteGameScreen.class, "achievementNoticeUntil").getLong(screen)
                    > System.currentTimeMillis());
            screen.update();
            assertEquals(Achievement.FIRST_ENEMY, field(InfiniteGameScreen.class, "visibleAchievement").get(screen));
            field(InfiniteGameScreen.class, "achievementNoticeUntil").setLong(screen, 0L);
            screen.update();
            assertEquals(Achievement.SIXTY_SECONDS, field(InfiniteGameScreen.class, "visibleAchievement").get(screen));
            field(InfiniteGameScreen.class, "achievementNoticeUntil").setLong(screen, 0L);
            screen.update();
            assertNull(field(InfiniteGameScreen.class, "visibleAchievement").get(screen));
            assertFalse(screen.isAbandoned());
        } finally {
            global.set(null, previous);
            service.close();
        }
    }

    @Test
    void campaignModeShowsQueuedNoticesInOrder() throws Exception {
        RecordsService service = new RecordsService(directory.resolve("campaign.properties"));
        Field global = field(Core.class, "recordsService");
        Object previous = global.get(null);
        global.set(null, service);
        try {
            RunSession session = new RunSession("campaign-notice-run");
            service.startRun(session.getRunId());
            service.enemyDefeated(session.getRunId(), "enemy");
            service.activeDuration(session.getRunId(), 60000);
            GameScreen screen = new GameScreen(new GameState(1, 0, 3, 0, 0),
                    new GameSettings(1, 1, 60, 2000), false, 432, 490, 60, session);
            screen.initialize();
            field(Screen.class, "inputDelay").set(screen, Core.getCooldown(0));
            screen.update();
            assertEquals(Achievement.FIRST_ENEMY, field(GameScreen.class, "visibleAchievement").get(screen));
            assertTrue(field(GameScreen.class, "achievementNoticeUntil").getLong(screen)
                    > System.currentTimeMillis());
            screen.update();
            assertEquals(Achievement.FIRST_ENEMY, field(GameScreen.class, "visibleAchievement").get(screen),
                    "the notice stays until it expires");
            field(GameScreen.class, "achievementNoticeUntil").setLong(screen, 0L);
            screen.update();
            assertEquals(Achievement.SIXTY_SECONDS, field(GameScreen.class, "visibleAchievement").get(screen));
            field(GameScreen.class, "achievementNoticeUntil").setLong(screen, 0L);
            screen.update();
            assertNull(field(GameScreen.class, "visibleAchievement").get(screen));
        } finally {
            global.set(null, previous);
            service.close();
        }
    }

    private static Field field(Class<?> type, String name) throws Exception {
        Field result = type.getDeclaredField(name);
        result.setAccessible(true);
        return result;
    }
}
