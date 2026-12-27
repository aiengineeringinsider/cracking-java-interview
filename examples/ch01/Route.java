Map<String, List<String>> streets = Map.of(
    "Home", List.of("Park", "Bank"), "Park", List.of("Office"), "Bank", List.of("Shop"),
    "Shop", List.of("School"), "School", List.of("Office"), "Office", List.of());

/** The number of steps on the way that it finds, or -1. */
int steps(String from, String to, boolean breadthFirst) {
    var open = new ArrayDeque<String>(List.of(from));
    var steps = new HashMap<String, Integer>(Map.of(from, 0));          // Also: what we saw
    while (!open.isEmpty()) {
        String place = breadthFirst ? open.pollFirst() : open.pollLast();
        if (place.equals(to)) return steps.get(place);
        for (String next : streets.get(place))
            if (steps.putIfAbsent(next, steps.get(place) + 1) == null) open.addLast(next);
    }
    return -1;
}

void main() {
    IO.println("Depth first:   " + steps("Home", "Office", false));     // => Depth first:   4
    IO.println("Breadth first: " + steps("Home", "Office", true));      // => Breadth first: 2
    IO.println("No way: " + steps("Office", "Home", true));             // => No way: -1
}
