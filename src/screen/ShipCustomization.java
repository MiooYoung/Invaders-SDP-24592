package screen;

import java.awt.Color;
import java.util.EnumSet;
import java.util.Set;

import shop.ShipCosmetic;

/** Stores the player's visual ship customization for the current session. */
public final class ShipCustomization {

    private static final Color[] COLORS = {
        Color.GREEN,
        Color.CYAN,
        Color.MAGENTA,
        Color.YELLOW,
        Color.ORANGE,
        Color.BLUE
    };

    private static final String[] COLOR_NAMES = {
        "Green",
        "Cyan",
        "Magenta",
        "Yellow",
        "Orange",
        "Blue"
    };

    private static int selectedColorIndex;
    private static final Set<ShipCosmetic> UNEQUIPPED = EnumSet.noneOf(ShipCosmetic.class);

    private ShipCustomization() {
    }

    public static Color getColor() {
        return COLORS[selectedColorIndex];
    }

    public static String getColorName() {
        return COLOR_NAMES[selectedColorIndex];
    }

    public static void changeColor(final int direction) {
        if (direction != -1 && direction != 1) {
            throw new IllegalArgumentException("Direction must be -1 or 1.");
        }

        selectedColorIndex = (selectedColorIndex + direction + COLORS.length)
                % COLORS.length;
    }

    /** Owned cosmetics start equipped; the Hangar can take them off for this session. */
    public static boolean isEquipped(final ShipCosmetic cosmetic) {
        return !UNEQUIPPED.contains(cosmetic);
    }

    public static void toggleEquipped(final ShipCosmetic cosmetic) {
        if (!UNEQUIPPED.remove(cosmetic))
            UNEQUIPPED.add(cosmetic);
    }

    /** Re-equips everything; buying a cosmetic shows it straight away. */
    public static void equip(final ShipCosmetic cosmetic) {
        UNEQUIPPED.remove(cosmetic);
    }
}
