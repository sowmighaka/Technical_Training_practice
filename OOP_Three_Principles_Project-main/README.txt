OOP IN JAVA - THREE PRINCIPLES
================================

This is a simple Java console project demonstrating:

1. ENCAPSULATION
   In Animal.java, the name variable is private.
   It is accessed through the public getName() method.

2. INHERITANCE
   Dog and Cat extend the Animal class.
   They inherit the common name property and getName() method.

3. POLYMORPHISM
   In Main.java, Animal references store Dog and Cat objects.
   Calling makeSound() runs the overridden method of each object.

FILES
-----
Animal.java  - Parent class; demonstrates encapsulation.
Dog.java     - Child class.
Cat.java     - Child class.
Main.java    - Main program; demonstrates polymorphism.

HOW TO RUN
----------
1. Install the Java JDK.
2. Extract this ZIP file.
3. Open a terminal or command prompt in the extracted folder.
4. Compile:
       javac *.java
5. Run:
       java Main

EXPECTED OUTPUT
---------------
Buddy says: Woof!
Kitty says: Meow!

Note: This project demonstrates the three principles requested.
Abstraction is another commonly taught OOP principle.
