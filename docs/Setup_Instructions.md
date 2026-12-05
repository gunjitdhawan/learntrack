# Setup Instructions

LearnTrack targets Java 21 and was compiled and tested with OpenJDK 21.0.13.1. Install a JDK (not just a standalone runtime), put its `bin` directory on your PATH, and check your installation:

```sh
java -version
javac -version
```

## Hello World

Create `HelloWorld.java`:

```java
public class HelloWorld {
    public static void main(String[] args) {
        System.out.println("Hello, World!");
    }
}
```

Run `javac HelloWorld.java` to compile the source into `HelloWorld.class`. Run `java -cp . HelloWorld` to start the JVM, load the class from the current directory, and print `Hello, World!`. The `java` command takes the class name, not the filename.

See the [README](../README.md#run-it) to compile and run LearnTrack.
