// java examples/ch18/Quorum.java
/** All ways to select some of three copies. A bit is 1 if the copy is in the group. */
List<Integer> groups(int size) {
    return IntStream.range(0, 8).filter(bits -> Integer.bitCount(bits) == size).boxed().toList();
}

/** Does each group that we read have at least one copy with the last write? */
boolean always(int write, int read) {
    return groups(write).stream().allMatch(w -> groups(read).stream().allMatch(r -> (w & r) != 0));
}

void main() {
    for (int write = 1; write <= 3; write++)
        for (int read = 1; read <= 3; read++)
            IO.println("write " + write + ", read " + read + ": "
                + (always(write, read) ? "always the last value" : "perhaps an old value"));
}
// => write 1, read 1: perhaps an old value
// => write 1, read 2: perhaps an old value
// => write 1, read 3: always the last value
// => write 2, read 1: perhaps an old value
// => write 2, read 2: always the last value
// => write 2, read 3: always the last value
// => write 3, read 1: always the last value
// => write 3, read 2: always the last value
// => write 3, read 3: always the last value
