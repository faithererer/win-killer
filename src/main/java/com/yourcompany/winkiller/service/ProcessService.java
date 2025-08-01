package com.yourcompany.winkiller.service;

import com.yourcompany.winkiller.model.ProcessInfo;
import javafx.concurrent.Task;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.Charset;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class ProcessService {

    /**
     * Returns a background task that fetches and filters running processes.
     *
     * @param keyword The keyword to filter process names.
     * @return A Task that, when run, will return a list of ProcessInfo objects.
     */
    public Task<List<ProcessInfo>> getProcessesTask(String keyword) {
        return new Task<>() {
            @Override
            protected List<ProcessInfo> call() throws Exception {
                List<ProcessInfo> processes = new ArrayList<>();
                try {
                    Process process = new ProcessBuilder("tasklist", "/fo", "csv", "/nh").start();
                    try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream(), Charset.defaultCharset()))) {
                        String line;
                        while ((line = reader.readLine()) != null) {
                            if (isCancelled()) {
                                break;
                            }
                            String[] parts = line.split("\",\"");
                            if (parts.length >= 5) {
                                String processName = parts[0].substring(1);
                                String pid = parts[1];
                                String memoryUsage = parts[4].substring(0, parts[4].length() - 1);
                                processes.add(new ProcessInfo(processName, pid, memoryUsage));
                            }
                        }
                    }
                } catch (IOException e) {
                    e.printStackTrace();
                    // In a real app, you'd want to log this error properly
                    throw e; // Rethrow to be handled by task's onFailed
                }

                if (keyword == null || keyword.trim().isEmpty()) {
                    return processes;
                }

                String lowerCaseKeyword = keyword.toLowerCase();
                return processes.stream()
                        .filter(p -> p.getProcessName().toLowerCase().contains(lowerCaseKeyword))
                        .collect(Collectors.toList());
            }
        };
    }

    /**
     * Kills a process by its PID. This is a quick operation, so it can remain synchronous.
     *
     * @param pid The Process ID to terminate.
     * @return true if the command was executed successfully, false otherwise.
     */
    public boolean killProcess(String pid) {
        try {
            Process process = new ProcessBuilder("taskkill", "/F", "/PID", pid).start();
            return process.waitFor() == 0;
        } catch (IOException | InterruptedException e) {
            e.printStackTrace();
            return false;
        }
    }
}