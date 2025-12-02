package sommacal.mauro.robots;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class RobotsApp extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        Parent root = FXMLLoader.load(getClass().getResource("/views/main.fxml")); 
        Scene scene = new Scene(root);
        stage.setScene(scene);
        stage.setTitle("Sistema de Robots");
        stage.show();
    }

    public static void main(String[] args) {
        //launch(args);
        Application.launch();
    }
}