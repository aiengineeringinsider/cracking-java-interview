// java examples/ch18/Ring.java
import java.security.*;

/** The first 8 bytes of MD5. We need a good distribution, not a secret. */
long hash(String text) {
    try {
        return ByteBuffer.wrap(MessageDigest.getInstance("MD5").digest(text.getBytes())).getLong();
    } catch (NoSuchAlgorithmException e) {
        throw new IllegalStateException(e);
    }
}

/** Each server has 200 places on the ring. A key belongs to the next place behind it. */
TreeMap<Long, Integer> ring(int servers) {
    var ring = new TreeMap<Long, Integer>();
    for (int server = 0; server < servers; server++)
        for (int place = 0; place < 200; place++)
            ring.put(hash("server-" + server + "-" + place), server);
    return ring;
}

int serverOf(String key, TreeMap<Long, Integer> ring) {
    var next = ring.ceilingEntry(hash(key));
    return (next != null ? next : ring.firstEntry()).getValue();  // After the end, the start
}

void main() {
    var four = ring(4);
    var five = ring(5);
    int modulo = 0, moved = 0;
    for (int i = 0; i < 100_000; i++) {
        String key = "book-" + i;
        if (Math.floorMod(hash(key), 4) != Math.floorMod(hash(key), 5)) modulo++;
        if (serverOf(key, four) != serverOf(key, five)) moved++;
    }
    IO.println("modulo: " + modulo / 1_000 + " percent move");  // => modulo: 79 percent move
    IO.println("ring: " + moved / 1_000 + " percent move");    // => ring: 19 percent move
}
