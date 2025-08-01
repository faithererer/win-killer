package com.yourcompany.winkiller;

import com.yourcompany.winkiller.controller.MainWindowController;
import com.yourcompany.winkiller.viewmodel.ProcessViewModel;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.Objects;

public class Main extends Application {

    private ProcessViewModel viewModel;

    @Override
    public void start(Stage primaryStage) throws IOException {
        FXMLLoader loader = new FXMLLoader(Objects.requireNonNull(getClass().getResource("/fxml/MainWindow.fxml")));
        Parent root = loader.load();
        
        MainWindowController controller = loader.getController();
        this.viewModel = controller.getViewModel();

        Scene scene = new Scene(root, 800, 600);
        // scene.getStylesheets().add(Objects.requireNonNull(getClass().getResource("/styles/style.css")).toExternalForm());

        primaryStage.setTitle("Win Killer");
        primaryStage.setScene(scene);
        primaryStage.show();

        // Trigger the initial data load after the UI is visible.
        viewModel.refreshProcessList();
    }

    @Override
    public void stop() {
        if (viewModel != null) {
            viewModel.shutdown();
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}