// java examples/ch21/Q17Overload.java
void show(Object o) { IO.println("Object"); }
void show(String s) { IO.println("String"); }

static class Animal {
    String name = "animal";
    String sound() { return "?"; }
}
static class Dog extends Animal {
    String name = "dog";
    @Override String sound() { return "woof"; }
}

void main() {
    show(null);                                              // => String
    Object text = "hello";
    show(text);                                              // => Object
    Animal animal = new Dog();
    IO.println(animal.sound() + " " + animal.name);          // => woof animal
}
