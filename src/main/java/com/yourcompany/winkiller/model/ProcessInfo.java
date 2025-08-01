package com.yourcompany.winkiller.model;

import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

public class ProcessInfo {

    private final StringProperty processName;
    private final StringProperty pid;
    private final StringProperty memoryUsage;

    public ProcessInfo(String processName, String pid, String memoryUsage) {
        this.processName = new SimpleStringProperty(processName);
        this.pid = new SimpleStringProperty(pid);
        this.memoryUsage = new SimpleStringProperty(memoryUsage);
    }

    public String getProcessName() {
        return processName.get();
    }

    public StringProperty processNameProperty() {
        return processName;
    }

    public String getPid() {
        return pid.get();
    }

    public StringProperty pidProperty() {
        return pid;
    }

    public String getMemoryUsage() {
        return memoryUsage.get();
    }

    public StringProperty memoryUsageProperty() {
        return memoryUsage;
    }
}