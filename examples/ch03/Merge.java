void main() {
    var words = "to be or not to be".split(" ");
    var count = new TreeMap<String, Integer>();
    for (var w : words) count.merge(w, 1, Integer::sum);
    IO.println(count);                          // => {be=2, not=1, or=1, to=2}

    var byLength = new TreeMap<Integer, List<String>>();
    for (var w : words)
        byLength.computeIfAbsent(w.length(), _ -> new ArrayList<>()).add(w);
    IO.println(byLength);                       // => {2=[to, be, or, to, be], 3=[not]}
}
