package com.yourcompany.winkiller.service;

import com.yourcompany.winkiller.model.ProcessInfo;
import javafx.concurrent.Task;
import javafx.embed.swing.JFXPanel;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;

class ProcessServiceTest {

    private ProcessService processService;

    @BeforeAll
    static void initToolkit() {
        // Initializes the JavaFX Toolkit required for Task callbacks.
        new JFXPanel();
    }

    @BeforeEach
    void setUp() {
        processService = new ProcessService();
    }

    @Test
    void testGetProcessesTask_shouldReturnNonEmptyList_whenNoKeyword() throws InterruptedException {
        // Given
        Task<List<ProcessInfo>> task = processService.getProcessesTask(null);
        CountDownLatch latch = new CountDownLatch(1);
        AtomicReference<List<ProcessInfo>> result = new AtomicReference<>();
        AtomicReference<Throwable> exception = new AtomicReference<>();

        task.setOnSucceeded(event -> {
            result.set(task.getValue());
            latch.countDown();
        });
        task.setOnFailed(event -> {
            exception.set(task.getException());
            latch.countDown();
        });

        // When
        new Thread(task).start();
        assertTrue(latch.await(15, TimeUnit.SECONDS), "Task timed out");

        // Then
        assertNull(exception.get(), "Task should not fail.");
        assertNotNull(result.get(), "The process list should not be null.");
        assertFalse(result.get().isEmpty(), "The process list should not be empty.");
        System.out.println("Found " + result.get().size() + " processes.");
    }

    @Test
    void testGetProcessesTask_shouldReturnFilteredList_whenKeywordIsPresent() throws InterruptedException {
        // Given
        String keyword = "java";
        Task<List<ProcessInfo>> task = processService.getProcessesTask(keyword);
        CountDownLatch latch = new CountDownLatch(1);
        AtomicReference<List<ProcessInfo>> result = new AtomicReference<>();

        task.setOnSucceeded(event -> {
            result.set(task.getValue());
            latch.countDown();
        });

        // When
        new Thread(task).start();
        assertTrue(latch.await(15, TimeUnit.SECONDS), "Task timed out");

        // Then
        assertNotNull(result.get(), "The filtered process list should not be null.");
        System.out.println("Found " + result.get().size() + " processes with keyword: " + keyword);
    }
}