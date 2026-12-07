public class Main {
    public static void main(String[] args) {
        // Polymorphism: one Animal reference can refer to different child objects.
        Animal animal1 = new Dog("Buddy");
        Animal animal2 = new Cat("Kitty");

        animal1.makeSound();
        animal2.makeSound();
    }
}
