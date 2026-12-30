package com.cerwad.virtualthreads;

import java.time.Duration;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.StructuredTaskScope;
import java.util.concurrent.StructuredTaskScope.Joiner;
import java.util.concurrent.StructuredTaskScope.Subtask;
import java.util.stream.IntStream;

public class VirtualThreadsDemo {

    private static final ScopedValue<String> REQUEST_ID = ScopedValue.newInstance();

    public static void main(String[] args) throws Exception {
        System.out.println("=== Java " + Runtime.version() + " Virtual Threads & Modern Concurrency Demo ===\n");

        demonstrateStartVirtualThread();
        demonstrateThreadBuilder();
        demonstrateVirtualThreadPerTaskExecutor();
        demonstrateStructuredConcurrencyAndScopedValues();
    }

    private static void demonstrateStartVirtualThread() throws InterruptedException {
        System.out.println("1. Thread.startVirtualThread(...)");
        Thread vt = Thread.startVirtualThread(() ->
                System.out.printf("   Running on %s (isVirtual=%s)%n",
                        Thread.currentThread(), Thread.currentThread().isVirtual())
        );
        vt.join();
        System.out.println();
    }

    private static void demonstrateThreadBuilder() throws InterruptedException {
        System.out.println("2. Thread.ofVirtual() and Thread.ofPlatform() builders");

        Thread.Builder.OfVirtual virtualBuilder = Thread.ofVirtual().name("virtual-worker-", 1);
        Thread v1 = virtualBuilder.start(() -> printCurrentThread("Virtual worker 1"));
        Thread v2 = virtualBuilder.start(() -> printCurrentThread("Virtual worker 2"));
        v1.join();
        v2.join();

        Thread p1 = Thread.ofPlatform()
                .name("platform-worker-1")
                .daemon(true)
                .unstarted(() -> printCurrentThread("Platform worker"));
        p1.start();
        p1.join();
        System.out.println();
    }

    private static void demonstrateVirtualThreadPerTaskExecutor() throws Exception {
        int taskCount = 1_000;
        System.out.printf("3. Executors.newVirtualThreadPerTaskExecutor() running %,d concurrent blocking tasks%n", taskCount);

        long startNanos = System.nanoTime();
        try (var executor = Executors.newVirtualThreadPerTaskExecutor()) {
            List<Callable<Integer>> tasks = IntStream.range(0, taskCount)
                    .<Callable<Integer>>mapToObj(id -> () -> {
                        Thread.sleep(Duration.ofMillis(50));
                        return id;
                    })
                    .toList();

            List<Future<Integer>> futures = executor.invokeAll(tasks);
            long completed = futures.stream().filter(Future::isDone).count();
            long elapsedMs = Duration.ofNanos(System.nanoTime() - startNanos).toMillis();
            System.out.printf("   Completed %,d tasks in %d ms%n%n", completed, elapsedMs);
        }
    }

    private static void demonstrateStructuredConcurrencyAndScopedValues() throws Exception {
        System.out.println("4. JDK 27 StructuredTaskScope (JEP 533 Preview) + ScopedValue");

        ScopedValue.where(REQUEST_ID, "req-2026-jdk27").call(() -> {
            try (var scope = StructuredTaskScope.open(
                    Joiner.<String>allSuccessfulOrThrow(),
                    cfg -> cfg.withName("order-aggregation").withTimeout(Duration.ofSeconds(2)))) {

                Subtask<String> userTask = scope.fork(() -> fetchService("user-service", 40));
                Subtask<String> orderTask = scope.fork(() -> fetchService("order-service", 60));

                List<String> results = scope.join();
                System.out.println("   Aggregated results: " + results);
                System.out.printf("   Subtask values: user=%s, order=%s%n", userTask.get(), orderTask.get());
            }
            return null;
        });
    }

    private static String fetchService(String serviceName, long latencyMs) throws InterruptedException {
        Thread.sleep(Duration.ofMillis(latencyMs));
        String reqId = REQUEST_ID.orElse("unbound");
        return "%s(requestId=%s, virtual=%s)".formatted(
                serviceName, reqId, Thread.currentThread().isVirtual());
    }

    private static void printCurrentThread(String label) {
        Thread current = Thread.currentThread();
        System.out.printf("   [%s] name=%s, isVirtual=%s%n",
                label, current.getName(), current.isVirtual());
    }
}
