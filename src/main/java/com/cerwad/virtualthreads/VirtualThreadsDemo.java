package com.cerwad.virtualthreads;

import java.time.Duration;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.stream.IntStream;

public class VirtualThreadsDemo {

    public static void main(String[] args) throws Exception {
        System.out.println("=== Java " + Runtime.version() + " Virtual Threads & Modern Thread API Demo ===\n");

        demonstrateStartVirtualThread();
        demonstrateThreadBuilder();
        demonstrateVirtualThreadPerTaskExecutor();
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
            System.out.printf("   Completed %,d tasks in %d ms%n", completed, elapsedMs);
        }
    }

    private static void printCurrentThread(String label) {
        Thread current = Thread.currentThread();
        System.out.printf("   [%s] name=%s, isVirtual=%s%n",
                label, current.getName(), current.isVirtual());
    }
}
