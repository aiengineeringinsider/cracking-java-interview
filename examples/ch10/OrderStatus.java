enum Status {
    NEW, PAID, SENT, DELIVERED, CANCELED;

    private static final Map<Status, Set<Status>> NEXT = Map.of(
        NEW, EnumSet.of(PAID, CANCELED),
        PAID, EnumSet.of(SENT, CANCELED),
        SENT, EnumSet.of(DELIVERED),
        DELIVERED, EnumSet.noneOf(Status.class),
        CANCELED, EnumSet.noneOf(Status.class));

    Status to(Status next) {
        if (!NEXT.get(this).contains(next))
            throw new IllegalStateException("cannot go from " + this + " to " + next);
        return next;
    }
}

void main() {
    IO.println(Status.NEW.to(Status.PAID).to(Status.SENT));   // => SENT
    try {
        Status.SENT.to(Status.CANCELED);
    } catch (IllegalStateException e) {
        IO.println(e.getMessage());        // => cannot go from SENT to CANCELED
    }
}
