// java examples/ch20/Feed.java
record Post(int author, int number, long time) {}

int looked;

/** The newest posts of all these authors. Each list is sorted, with the newest post first. */
List<Post> feed(List<List<Post>> authors, int size) {
    var next = new PriorityQueue<Post>(Comparator.comparingLong(Post::time).reversed());
    for (var posts : authors) take(posts, 0, next);
    var feed = new ArrayList<Post>();
    while (feed.size() < size && !next.isEmpty()) {
        var post = next.poll();
        feed.add(post);
        take(authors.get(post.author()), post.number() + 1, next);    // His next one
    }
    return feed;
}

void take(List<Post> posts, int number, Queue<Post> next) {
    if (number < posts.size()) { next.add(posts.get(number)); looked++; }
}

void main() {
    var random = new Random(42);
    var authors = IntStream.range(0, 500).mapToObj(author -> {
        long[] times = random.longs(1_000, 0, 1_000_000_000).sorted().toArray();
        return IntStream.range(0, 1_000).mapToObj(n -> new Post(author, n, times[999 - n])).toList();
    }).toList();
    var feed = feed(authors, 20);
    var expected = authors.stream().flatMap(List::stream)
        .sorted(Comparator.comparingLong(Post::time).reversed()).limit(20).toList();
    IO.println("correct: " + feed.equals(expected));                      // => correct: true
    IO.println(looked + " of 500000 posts");                             // => 520 of 500000 posts
}
