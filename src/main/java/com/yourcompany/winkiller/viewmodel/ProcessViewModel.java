package com.yourcompany.winkiller.viewmodel;

import com.yourcompany.winkiller.model.ProcessInfo;
import com.yourcompany.winkiller.service.ProcessService;
import javafx.application.Platform;
import javafx.beans.property.ReadOnlyBooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.concurrent.Task;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ProcessViewModel {

    private final ProcessService processService;
    private final StringProperty searchKeyword;
    private final ExecutorService executorService;
    private final ObservableList<ProcessInfo> processList;
    private final SimpleBooleanProperty running = new SimpleBooleanProperty(false);
    
    private Task<List<ProcessInfo>> currentTask;

    public ProcessViewModel(ProcessService processService) {
        this.processService = processService;
        this.searchKeyword = new SimpleStringProperty("");
        this.processList = FXCollections.observableArrayList();
        
        this.executorService = Executors.newSingleThreadExecutor(r -> {
            Thread t = new Thread(r);
            t.setDaemon(true);
            return t;
        });

        this.searchKeyword.addListener((obs, oldVal, newVal) -> refreshProcessList());
    }

    public void refreshProcessList() {
        if (currentTask != null && currentTask.isRunning()) {
            currentTask.cancel();
        }

        currentTask = processService.getProcessesTask(searchKeyword.get());
        
        running.bind(currentTask.runningProperty());

        currentTask.setOnSucceeded(event -> {
            Platform.runLater(() -> processList.setAll(currentTask.getValue()));
        });

        currentTask.setOnFailed(event -> {
            Platform.runLater(() -> {
                processList.clear();
                processList.add(new ProcessInfo("Error loading processes.", "", ""));
            });
            currentTask.getException().printStackTrace();
        });

        executorService.submit(currentTask);
    }

    public void killProcesses(List<ProcessInfo> processesToKill) {
        if (processesToKill == null || processesToKill.isEmpty()) {
            return;
        }
        processesToKill.forEach(p -> processService.killProcess(p.getPid()));
        refreshProcessList();
    }

    public void shutdown() {
        executorService.shutdownNow();
    }

    public ObservableList<ProcessInfo> getProcessList() {
        return processList;
    }
    
    public ReadOnlyBooleanProperty runningProperty() {
        return running;
    }

    public StringProperty searchKeywordProperty() {
        return searchKeyword;
    }
}