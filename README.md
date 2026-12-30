# Virtual Threads Demo

An experimental Java 25 project built with Gradle to explore and test **Virtual Threads** (Project Loom) and the modern **`java.lang.Thread` API**.

## Purpose

Traditional Java concurrency relies on platform threads mapped 1:1 to OS kernel threads, making thread creation and blocking I/O expensive at high concurrency levels. Virtual threads are lightweight threads managed by the Java runtime rather than the OS, enabling high-throughput concurrent applications written in a simple, readable thread-per-task style.

This repository serves as a sandbox for testing and benchmarking:

- **Quick virtual thread creation** with `Thread.startVirtualThread(Runnable)`
- **Fluent thread configuration** via the modern `Thread.Builder` API (`Thread.ofVirtual()` and `Thread.ofPlatform()`)
- **Thread-per-task execution** using `Executors.newVirtualThreadPerTaskExecutor()` with `AutoCloseable` lifecycle management
- **Thread inspection APIs** such as `Thread#isVirtual()` and custom naming patterns for virtual and platform threads
- **High-concurrency blocking workloads** comparing throughput and ergonomics against traditional thread pools

## Tech Stack

- **Java**: 25 (configured via Gradle JVM Toolchain)
- **Build Tool**: Gradle 9.9.4 (Kotlin DSL)
- **Testing**: JUnit Jupiter 6

## Project Structure

```text
VirtualThreadsDemo/
├── build.gradle.kts
├── settings.gradle.kts
└── src/
    ├── main/java/com/cerwad/virtualthreads/
    │   └── VirtualThreadsDemo.java
    └── test/java/com/cerwad/virtualthreads/
        └── VirtualThreadsDemoTest.java
```

## Getting Started

### Prerequisites

- JDK 25 installed and available on your system (`java -version`)

### Run the Demo

```bash
./gradlew run
```

### Run Tests

```bash
./gradlew test
```
