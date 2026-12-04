package engine;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.image.BufferedImage;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

import campaign.CampaignStageData;
import records.RunMode;
import records.RunRecord;
import records.StageRecord;
import screen.Screen;

/** KAN-30: a full Campaign run's stage report stays inside both window sizes. */
class StageReportLayoutTest {
    private static final int BAR = 0x00FFFF;
    private static final int TRACK = 0x404040;

    @Test
    void everyCampaignStageFitsOnScreen() throws Exception {
        List<StageRecord> stages = new ArrayList<StageRecord>();
        int total = CampaignStageData.getTotalStages();
        for (int i = 1; i <= total; i++)
            stages.add(new StageRecord(i, 30000L + i * 1000L, 40, 30, 20 + i));
        RunRecord run = new RunRecord("layout", 9000, 150, 250000L, 1000L,
                RunMode.CAMPAIGN, stages);
        DrawManager draw = Core.getDrawManager();
        for (int[] size : new int[][] { { 432, 490 }, { 448, 520 } }) {
            Screen screen = new Screen(size[0], size[1], 60);
            draw.initDrawing(screen);
            draw.drawRunStageReport(screen, run);
            BufferedImage image = backBuffer();
            int barRows = 0;
            int lastBarRow = -1;
            boolean previous = false;
            for (int y = 0; y < size[1]; y++) {
                int rgb = image.getRGB(size[0] / 2, y) & 0xFFFFFF;
                boolean bar = rgb == BAR || rgb == TRACK;
                if (bar && !previous)
                    barRows++;
                if (bar)
                    lastBarRow = y;
                previous = bar;
            }
            assertTrue(barRows == total, size[0] + "x" + size[1] + ": expected " + total
                    + " bar rows, saw " + barRows);
            assertTrue(lastBarRow < size[1] - 20, "last stage is cut off at y=" + lastBarRow);
            draw.completeDrawing(screen);
        }
    }

    private static BufferedImage backBuffer() throws Exception {
        Field field = DrawManager.class.getDeclaredField("backBuffer");
        field.setAccessible(true);
        return (BufferedImage) field.get(null);
    }
}
