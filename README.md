# Virtual Threads Demo

An experimental **Java 27** project built with Gradle to explore and test **Virtual Threads**, **`ScopedValue`**, **Structured Concurrency (`StructuredTaskScope` — JEP 533 Preview)**, and the modern **`java.lang.Thread` API**.

## Purpose

Traditional Java concurrency relies on platform threads mapped 1:1 to OS kernel threads, making thread creation and blocking I/O expensive at high concurrency levels. Virtual threads are lightweight threads managed by the Java runtime rather than the OS, enabling high-throughput concurrent applications written in a simple, readable thread-per-task style.

This repository serves as a sandbox for testing and benchmarking:

- **Quick virtual thread creation** with `Thread.startVirtualThread(Runnable)`
- **Fluent thread configuration** via the modern `Thread.Builder` API (`Thread.ofVirtual()` and `Thread.ofPlatform()`)
- **Thread-per-task execution** using `Executors.newVirtualThreadPerTaskExecutor()` with `AutoCloseable` lifecycle management
- **Structured Concurrency (JDK 27 JEP 533 Preview)** via `StructuredTaskScope.open(Joiner.allSuccessfulOrThrow(), ...)` for automatic cancellation, timeout configuration, and parent-child virtual thread hierarchies
- **Scoped Values (`ScopedValue`)** for safely sharing immutable request/trace context across forked virtual threads without `ThreadLocal` pitfalls

## Tech Stack

- **Java**: 27 (configured via Gradle JVM Toolchain with `--enable-preview`)
- **Build Tool**: Gradle 9.9.4 (Kotlin DSL)
- **Testing**: JUnit Jupiter 6

## Project Structure

```text
VirtualThreadsDemo/
├── build.gradle.kts
├── gradle.properties
├── settings.gradle.kts
└── src/
    ├── main/java/com/cerwad/virtualthreads/
    │   └── VirtualThreadsDemo.java
    └── test/java/com/cerwad/virtualthreads/
        └── VirtualThreadsDemoTest.java
```

## Getting Started

### Prerequisites

- **JDK 27** installed (configured by default to look in `/home/cedric/.jdks/openjdk-27` or `JAVA_HOME` via `gradle.properties`, while Gradle itself can run on JDK 25+).

### Run the Demo

```bash
./gradlew run
```

### Run Tests

```bash
./gradlew test
```
