package com.cerwad.virtualthreads;

import org.junit.jupiter.api.Test;

import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class VirtualThreadsDemoTest {

    @Test
    void virtualThreadBuilderCreatesNamedVirtualThread() throws InterruptedException {
        var isVirtualHolder = new boolean[1];
        var nameHolder = new String[1];

        Thread thread = Thread.ofVirtual()
                .name("test-vt")
                .start(() -> {
                    Thread current = Thread.currentThread();
                    isVirtualHolder[0] = current.isVirtual();
                    nameHolder[0] = current.getName();
                });

        thread.join();
        assertTrue(isVirtualHolder[0]);
        assertEquals("test-vt", nameHolder[0]);
    }

    @Test
    void virtualThreadExecutorRunsTasksOnVirtualThreads() throws Exception {
        try (var executor = Executors.newVirtualThreadPerTaskExecutor()) {
            Future<Boolean> future = executor.submit(() -> Thread.currentThread().isVirtual());
            assertTrue(future.get());
        }
    }
}
