package shop;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import currency.PurchaseResult;
import engine.Core;
import java.lang.reflect.Field;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import screen.ShipCustomization;

/** Cosmetics are tested here, separately from the upgrade and ship rows. */
class ShipCosmeticsTest {
    @TempDir Path temp;
    private Object previousController;
    private boolean replacedController;

    @AfterEach
    void restore() throws Exception {
        for (ShipCosmetic cosmetic : ShipCosmetic.values())
            ShipCustomization.equip(cosmetic);
        if (replacedController)
            shopControllerField().set(null, previousController);
    }

    @Test
    void cosmeticsFollowTheUpgradeAndShipCatalog() {
        List<ShopProduct> base = ShopProducts.upgradesAndShips();
        List<ShopProduct> full = ShopProducts.availableProducts();
        assertEquals(base.size() + ShipCosmetic.values().length, full.size());
        for (int i = 0; i < base.size(); i++)
            assertEquals(base.get(i).getId(), full.get(i).getId());
        for (ShopProduct product : base)
            assertNull(ShipCosmetic.fromProductId(product.getId()));
        for (int i = 0; i < ShipCosmetic.values().length; i++) {
            ShopProduct product = full.get(base.size() + i);
            assertEquals(ShipCosmetic.values()[i], ShipCosmetic.fromProductId(product.getId()));
            assertTrue(product.getName().matches("[ -~]+"), "Cosmetic names are plain English");
        }
    }

    @Test
    void ownedCosmeticsCanBeTakenOffAndPutBackOn() throws Exception {
        ShopTestFixtures.SaveFile save = new ShopTestFixtures.SaveFile(Core.getFileManager(),
                temp.resolve("assets.properties"));
        List<ShopProduct> cosmetics = ShopProducts.availableProducts().subList(
                ShopProducts.upgradesAndShips().size(), ShopProducts.availableProducts().size());
        ShopController controller = ShopTestFixtures.controller(ShopTestFixtures.fundedAssets(),
                save, cosmetics);
        Field field = shopControllerField();
        previousController = field.get(null);
        replacedController = true;
        field.set(null, controller);

        assertFalse(Core.showsShipCosmetic(ShipCosmetic.NOSE_DECAL), "Not owned yet");
        assertEquals(PurchaseResult.SUCCESS, controller.purchase(ShipCosmetic.NOSE_DECAL.getId()));
        assertTrue(Core.showsShipCosmetic(ShipCosmetic.NOSE_DECAL), "Buying equips it");

        ShipCustomization.toggleEquipped(ShipCosmetic.NOSE_DECAL);
        assertTrue(Core.ownsShipCosmetic(ShipCosmetic.NOSE_DECAL));
        assertFalse(Core.showsShipCosmetic(ShipCosmetic.NOSE_DECAL), "Taken off in the Hangar");
        assertFalse(Core.showsShipCosmetic(ShipCosmetic.USED_EXHAUST));

        ShipCustomization.toggleEquipped(ShipCosmetic.NOSE_DECAL);
        assertTrue(Core.showsShipCosmetic(ShipCosmetic.NOSE_DECAL), "Put back on");
    }

    private static Field shopControllerField() throws ReflectiveOperationException {
        Field field = Core.class.getDeclaredField("shopController");
        field.setAccessible(true);
        return field;
    }
}
