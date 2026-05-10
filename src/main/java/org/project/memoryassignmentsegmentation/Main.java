package org.project.memoryassignmentsegmentation;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.util.Objects;
import java.net.URL;

public class Main extends Application {

    @Override
    public void start(Stage primaryStage) throws Exception {
        URL fxmlLocation = Objects.requireNonNull(
                Main.class.getResource("/org/project/memoryassignmentsegmentation/MainView.fxml"),
                "Cannot find MainView.fxml. Make sure it is in src/main/resources/org/project/memoryassignmentsegmentation/"
        );

        Parent root = FXMLLoader.load(fxmlLocation);
        Scene scene = new Scene(root, 1000, 1050);

        primaryStage.setTitle("Memory Allocation Project (Segmentation)");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}