package com.cerwad.virtualthreads;

import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.StructuredTaskScope;
import java.util.concurrent.StructuredTaskScope.Joiner;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class VirtualThreadsDemoTest {

    private static final ScopedValue<String> TRACE_ID = ScopedValue.newInstance();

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

    @Test
    void structuredTaskScopeInheritsScopedValueOnVirtualThreads() throws Exception {
        List<String> results = ScopedValue.where(TRACE_ID, "trace-42").call(() -> {
            try (var scope = StructuredTaskScope.open(
                    Joiner.<String>allSuccessfulOrThrow(),
                    cfg -> cfg.withTimeout(Duration.ofSeconds(2)))) {

                scope.fork(() -> TRACE_ID.get() + ":A:" + Thread.currentThread().isVirtual());
                scope.fork(() -> TRACE_ID.get() + ":B:" + Thread.currentThread().isVirtual());
                return scope.join();
            }
        });

        assertEquals(List.of("trace-42:A:true", "trace-42:B:true"), results);
    }

    @Test
    void structuredTaskScopePropagatesFailureViaExecutionException() {
        assertThrows(ExecutionException.class, () -> {
            try (var scope = StructuredTaskScope.open(Joiner.<String>allSuccessfulOrThrow())) {
                scope.fork(() -> {
                    Thread.sleep(Duration.ofSeconds(5));
                    return "slow-sibling";
                });
                scope.fork(() -> {
                    throw new IllegalStateException("boom");
                });
                scope.join();
            }
        });
    }
}
