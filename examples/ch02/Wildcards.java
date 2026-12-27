double total(Collection<? extends Number> source) {   // Producer: extends
    double sum = 0;
    for (Number n : source) sum += n.doubleValue();
    return sum;
}

void fill(Collection<? super Integer> target) {       // Consumer: super
    for (int i = 1; i <= 3; i++) target.add(i);
}

void main() {
    var numbers = new ArrayList<Number>(List.of(0.5));
    fill(numbers);
    IO.println(numbers + " " + total(numbers));       // => [0.5, 1, 2, 3] 6.5
    var words = new ArrayList<String>();
    IO.println(words.getClass() == numbers.getClass());   // => true
}
