/** The numbers of a that are not in b. Each number of b removes only one from a. */
List<Integer> minus(int[] a, int[] b) {
    var left = new HashMap<Integer, Integer>();         // Number -> how many we can still remove
    for (int n : b) left.merge(n, 1, Integer::sum);
    var result = new ArrayList<Integer>();
    for (int n : a) {
        if (left.getOrDefault(n, 0) > 0) left.merge(n, -1, Integer::sum);
        else result.add(n);
    }
    return result;
}

void main() {
    int[] a = {4, 1, 4, 6}, b = {4, 9};
    IO.println(minus(a, b));                               // => [1, 4, 6]
    IO.println(minus(b, a));                               // => [9]
    IO.println(minus(a, a));                               // => []
    IO.println(minus(new int[0], b));                      // => []
}
