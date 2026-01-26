# 🚀 Toy Language Interpreter (JavaFX GUI)

A complex interpreter for a custom C-like toy language, built with **Java** and **JavaFX**. This application allows users to execute programs, debug them step-by-step, and visualize the internal program state (Execution Stack, Heap Memory, Symbol Table, etc.) in real-time.

![Java](https://img.shields.io/badge/Java-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)
![JavaFX](https://img.shields.io/badge/JavaFX-4285F4?style=for-the-badge&logo=java&logoColor=white)
![IntelliJ IDEA](https://img.shields.io/badge/IntelliJIDEA-000000?style=for-the-badge&logo=intellij-idea&logoColor=white)

## 📖 Overview

The main goal of this project is to understand the low-level mechanisms of programming languages. It implements a complete **Model-View-Controller (MVC)** architecture to separate the business logic (interpreter engine) from the graphical user interface.

Key concepts implemented:
* **Memory Management:** Custom Heap implementation with **Garbage Collection** (Safe & Conservative).
* **Concurrency:** Multi-threading support using the `fork` statement and `ExecutorService`.
* **Static Type Checking:** A pre-execution pass that validates variable types and operations.
* **Visual Debugging:** A GUI that displays the state of every thread, variable, and memory address during execution.

## ✨ Key Features

* **Complex Statements:** Supports `If/Else`, `While` loops, `Switch`, `Fork` (threading), `Heap Allocation` (`new`, `rH`, `wH`), and File I/O.
* **Concurrent Execution:** Runs multiple threads in parallel, managing shared resources (Heap, FileTable) and thread-local resources (Stack, SymbolTable).
* **Garbage Collector:** Automatically cleans up heap memory that is no longer referenced by active threads.
* **GUI Dashboard:**
    * **Execution Stack:** View the current instruction pipeline.
    * **Heap Table:** Monitor allocated memory addresses and values.
    * **Symbol Table:** Watch variable states for the selected thread.
    * **File Table:** Track open file descriptors.
    * **Output Console:** View program print outputs.
    * **Thread List:** Switch context between different running threads.

## 🛠️ Tech Stack & Architecture

* **Language:** Java (JDK 17+)
* **GUI Framework:** JavaFX (FXML for layout)
* **Architecture:** MVC (Model - View - Controller)
* **Data Structures (ADTs):** Generic implementations for Dictionary, Stack, List, and Heap.

### Code Snippet Example (Toy Language)

Here is how a concurrent program looks in this language:

```java
// Example: Forking threads and Heap manipulation
int v; 
Ref int a; 
v = 10; 
new(a, 22);

fork(
    wH(a, 30); 
    v = 32; 
    print(v); 
    print(rH(a));
);

print(v); 
print(rH(a));
