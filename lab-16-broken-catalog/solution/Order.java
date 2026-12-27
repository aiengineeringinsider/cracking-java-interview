package lab16;

/** priceFrom says if the catalog answered: "catalog" or "last known". */
record Order(String isbn, long cents, String priceFrom) {}
