package shop;

import currency.ShopCatalog.Category;

/** Non-stat shop unlocks. Ownership also equips the cosmetic. */
public enum ShipCosmetic {
    USED_EXHAUST("cosmetic.used-exhaust", "Used Exhaust", "90% new, visual only", 30),
    NOSE_DECAL("cosmetic.nose-decal", "Nose Decal", "Cuts drag, in theory", 20);

    private final String id;
    private final String label;
    private final String description;
    private final int price;

    ShipCosmetic(String id, String label, String description, int price) {
        this.id = id;
        this.label = label;
        this.description = description;
        this.price = price;
    }

    public String getId() { return id; }
    public String getLabel() { return label; }

    ShopProduct toProduct() {
        return new ShopProduct(id, label, Category.UNLOCKABLE, price, description);
    }

    public static ShipCosmetic fromProductId(String id) {
        for (ShipCosmetic cosmetic : values()) {
            if (cosmetic.id.equals(id)) return cosmetic;
        }
        return null;
    }
}
