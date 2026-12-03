package com.serviciotecnico;

import javafx.application.Application;
import javafx.application.HostServices;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class App extends Application {

    private static HostServices hostServices;

    /** Permite abrir el PDF generado con el visor predeterminado del sistema. */
    public static HostServices hostServices() {
        return hostServices;
    }

    @Override
    public void start(Stage stage) throws IOException {
        hostServices = getHostServices();
        FXMLLoader loader = new FXMLLoader(
                App.class.getResource("/com/serviciotecnico/views/reportes-servicio.fxml"));
        Scene scene = new Scene(loader.load());
        stage.setTitle("Reportes de servicio técnico");
        stage.setScene(scene);
        stage.setResizable(false);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
