package com.yourcompany.winkiller.controller;

import com.yourcompany.winkiller.model.ProcessInfo;
import com.yourcompany.winkiller.service.ProcessService;
import com.yourcompany.winkiller.viewmodel.ProcessViewModel;
import javafx.collections.ListChangeListener;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.control.SelectionMode;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

public class MainWindowController {

    @FXML
    private TextField searchField;

    @FXML
    private TableView<ProcessInfo> processTableView;

    @FXML
    private TableColumn<ProcessInfo, String> processNameColumn;

    @FXML
    private TableColumn<ProcessInfo, String> pidColumn;

    @FXML
    private TableColumn<ProcessInfo, String> memoryUsageColumn;

    @FXML
    private Button killButton;
    
    @FXML
    private ProgressIndicator progressIndicator;

    private ProcessViewModel viewModel;

    @FXML
    public void initialize() {
        ProcessService processService = new ProcessService();
        viewModel = new ProcessViewModel(processService);

        // Bind columns
        processNameColumn.setCellValueFactory(cellData -> cellData.getValue().processNameProperty());
        pidColumn.setCellValueFactory(cellData -> cellData.getValue().pidProperty());
        memoryUsageColumn.setCellValueFactory(cellData -> cellData.getValue().memoryUsageProperty());

        // Set the table's items to the ViewModel's list
        processTableView.setItems(viewModel.getProcessList());
        
        // Bind progress indicator visibility to the ViewModel's running property
        progressIndicator.visibleProperty().bind(viewModel.runningProperty());

        processTableView.getSelectionModel().setSelectionMode(SelectionMode.MULTIPLE);
        searchField.textProperty().bindBidirectional(viewModel.searchKeywordProperty());

        ObservableList<ProcessInfo> selectedItems = processTableView.getSelectionModel().getSelectedItems();
        selectedItems.addListener((ListChangeListener<ProcessInfo>) c -> updateKillButton(selectedItems.size()));
        
        updateKillButton(0);
    }

    private void updateKillButton(int selectionCount) {
        if (selectionCount == 0) {
            killButton.setDisable(true);
            killButton.setText("Kill Selected Process");
        } else if (selectionCount == 1) {
            killButton.setDisable(false);
            killButton.setText("Kill Selected Process");
        } else {
            killButton.setDisable(false);
            killButton.setText("Kill " + selectionCount + " Selected Processes");
        }
    }

    @FXML
    private void onKillProcessClicked() {
        ObservableList<ProcessInfo> selectedProcesses = processTableView.getSelectionModel().getSelectedItems();
        viewModel.killProcesses(new java.util.ArrayList<>(selectedProcesses));
    }

    public ProcessViewModel getViewModel() {
        return viewModel;
    }
}