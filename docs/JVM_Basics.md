# JVM Basics

- **JDK (Java Development Kit):** The tools for building Java programs, such as the compiler, plus what is needed to run them.
- **JRE (Java Runtime Environment):** The JVM and the libraries needed to run Java programs. This is the runtime portion of Java, not a compiler.
- **JVM (Java Virtual Machine):** Loads compiled classes and executes their instructions. It also manages memory and can compile frequently used code into machine code while the program runs.
- **Bytecode:** The intermediate instructions emitted by the Java compiler into `.class` files. Bytecode targets the JVM rather than a particular CPU.

“Write once, run anywhere” means the same compiled classes can run on different operating systems if each has a compatible JVM. For example, these Java 21 class files can run on Linux or Windows without recompiling. Native dependencies or operating-system-specific assumptions can still limit portability.
