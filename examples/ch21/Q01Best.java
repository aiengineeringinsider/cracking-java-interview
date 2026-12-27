// java examples/ch21/Q01Best.java
record Student(String name, String department, int rank) {}

/** Rank 1 is the best one. */
Map<String, Student> best(List<Student> students) {
    return students.stream().collect(Collectors.toMap(
        Student::department, student -> student,
        BinaryOperator.minBy(Comparator.comparingInt(Student::rank)), TreeMap::new));
}

void main() {
    best(List.of(new Student("Anna", "Physics", 2), new Student("Ben", "Physics", 1),
                 new Student("Carla", "Art", 3)))
        .forEach((department, student) -> IO.println(department + ": " + student.name()));
    // => Art: Carla
    // => Physics: Ben
}
