package cl.duoc.huellitas;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class HelloApplication extends Application {

    @Override
    public void start(Stage stage) throws IOException {

        FXMLLoader fxmlLoader = new FXMLLoader(
                HelloApplication.class.getResource(
                        "/cl/duoc/huellitas/atenciones-view.fxml"
                )
        );


        Scene scene = new Scene(fxmlLoader.load(), 1000, 650);


        stage.setTitle("Huellitas del Valle - Sistema Veterinario");
        stage.setScene(scene);


        stage.setMinWidth(800);
        stage.setMinHeight(550);


        stage.show();
    }
}