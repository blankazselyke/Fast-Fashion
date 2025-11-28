package hu.bme.fastfashion.data.entity.enums;

public enum SubCategory {

    // TOP
    TSHIRT(MainCategory.TOP),
    SHIRT_BLOUSE(MainCategory.TOP),
    SWEATER(MainCategory.TOP),
    CROP_TOP(MainCategory.TOP),

    // BOTTOM
    PANTS(MainCategory.BOTTOM),
    SKIRT(MainCategory.BOTTOM),
    SHORTS(MainCategory.BOTTOM),

    // SHOES
    SNEAKERS(MainCategory.SHOES),
    BOOTS(MainCategory.SHOES),
    SANDALS(MainCategory.SHOES),
    SLIPPERS(MainCategory.SHOES),
    HEELS(MainCategory.SHOES),
    FORMAL_SHOES(MainCategory.SHOES),

    // OUTERWEAR
    JACKET(MainCategory.OUTERWEAR),
    COAT(MainCategory.OUTERWEAR),
    SUIT(MainCategory.OUTERWEAR),
    BLAZER(MainCategory.OUTERWEAR),
    VEST(MainCategory.OUTERWEAR),

    // ACCESSORY
    BAG(MainCategory.ACCESSORY),
    HAT(MainCategory.ACCESSORY),
    SCARF(MainCategory.ACCESSORY),
    WATCH(MainCategory.ACCESSORY),
    SUNGLASSES(MainCategory.ACCESSORY),
    BELT(MainCategory.ACCESSORY),
    RING(MainCategory.ACCESSORY),
    NECKLACE(MainCategory.ACCESSORY),
    BRACELET(MainCategory.ACCESSORY),
    EARRINGS(MainCategory.ACCESSORY);

    private final MainCategory mainCategory;

    SubCategory(MainCategory mainCategory) {
        this.mainCategory = mainCategory;
    }

    public MainCategory getMainCategory() {
        return mainCategory;
    }
}
