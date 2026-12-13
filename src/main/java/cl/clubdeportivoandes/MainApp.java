package cl.clubdeportivoandes;

import java.io.IOException;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class MainApp extends Application {

    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader loader = new FXMLLoader(
                MainApp.class.getResource("/cl/clubdeportivoandes/view/reserva-view.fxml"));
        Scene scene = new Scene(loader.load(), 1050, 650);
        stage.setTitle("Club Deportivo Andes - Gestión de Reservas");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch();
    }
}