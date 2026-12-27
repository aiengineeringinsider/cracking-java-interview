// java examples/ch21/Q08HIndex.java
/** The largest h for which h papers have at least h citations each. No sorting is necessary. */
int hIndex(int[] citations) {
    int n = citations.length;
    int[] papers = new int[n + 1];                           // papers[n] is "n or more"
    for (int c : citations) papers[Math.min(c, n)]++;
    int enough = 0;
    for (int h = n; h > 0; h--) {
        enough += papers[h];
        if (enough >= h) return h;
    }
    return 0;
}

void main() {
    IO.println(hIndex(new int[] {3, 0, 6, 1, 5}) + " " + hIndex(new int[] {100}) + " " + hIndex(new int[0]));   // => 3 1 0
}
