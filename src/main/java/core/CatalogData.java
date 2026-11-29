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

    // Seen 2026-11-26; the category of id 38 was checked again on 2026-11-29.
    // id, name, price, category, brand. Advertising can add words to names and categories,
    // so tests compare with "contains".
    public static final Object[][] PRODUCTS = {
            {1, "Blue Top", "Rs. 500", "Women > Tops", "Polo"},
            {21, "Blue Cotton Indie Mickey", "Rs. 1530", "Kids > Dress", "Biba"},
            {38, "Rose Pink Embroidered Maxi", "Rs. 2300", "Women > Dress", "Madame"}
    };

    public static final String REVIEW_NAME = "Test User";
    public static final String REVIEW_EMAIL = "test@example.com";
    public static final String REVIEW_TEXT = "Test review";
    public static final String INVALID_EMAIL = "abc";

    private CatalogData() {
    }
}