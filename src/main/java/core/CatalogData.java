package core;

public final class CatalogData {

    // Values seen on the public site during exploration (2026-11-22 to 2026-11-25).
    public static final int BLUE_TOP_ID = 1;

    // group, sub-category, id in /category_products/<id>, number of products
    public static final Object[][] CATEGORIES = {
            {"Women", "Dress", 1, 3},
            {"Women", "Tops", 2, 6},
            {"Women", "Saree", 7, 3},
            {"Men", "Tshirts", 3, 6},
            {"Men", "Jeans", 6, 3},
            {"Kids", "Dress", 4, 6},
            {"Kids", "Tops & Shirts", 5, 7}
    };

    public static final String[] BRANDS = {
            "Polo", "H&M", "Madame", "Mast & Harbour", "Babyhug",
            "Allen Solly Junior", "Kookie Kids", "Biba"
    };

    private CatalogData() {
    }
}