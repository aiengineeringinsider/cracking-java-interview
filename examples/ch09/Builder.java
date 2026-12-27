record Search(String text, int page, int size, boolean inStock) {
    static Builder of(String text) { return new Builder(text); }

    static class Builder {
        private final String text;                   // Necessary: in the constructor
        private int page = 1, size = 20;             // Optional: with a default
        private boolean inStock = false;
        private Builder(String text) { this.text = text; }
        Builder page(int page) { this.page = page; return this; }
        Builder size(int size) { this.size = size; return this; }
        Builder inStock() { this.inStock = true; return this; }
        Search build() {
            if (size > 100) throw new IllegalArgumentException("size is more than 100");
            return new Search(text, page, size, inStock);
        }
    }
}

void main() {
    IO.println(Search.of("java").page(2).inStock().build());
    // => Search[text=java, page=2, size=20, inStock=true]
}
