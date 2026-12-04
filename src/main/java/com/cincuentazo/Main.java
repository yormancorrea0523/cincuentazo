package com.cincuentazo;

import com.cincuentazo.view.SceneManager;
import javafx.application.Application;
import javafx.stage.Stage;

/**
 * Clase principal de la aplicacion JavaFX Cincuentazo.
 *
 * @author Santiago Jurado (2537685), Samuel Tutalcha (2536990), Yorman Correa (2538731)
 */
public class Main extends Application {

    /**
     * Configura la ventana principal y muestra la pantalla de inicio.
     * JavaFX llama este metodo automaticamente despues de {@link #launch(String...)}.
     *
     * @param stage ventana principal que entrega JavaFX
     * @throws Exception si falla la carga de la primera pantalla
     */
    @Override
    public void start(Stage stage) throws Exception {
        stage.setTitle("Cincuentazo");
        stage.setMinWidth(960);
        stage.setMinHeight(700);
        SceneManager.init(stage);
        SceneManager.showStart();
        stage.show();
    }

    /**
     * Arranca la aplicacion JavaFX.
     *
     * @param args argumentos de la linea de comandos (no se usan)
     */
    public static void main(String[] args) {
        launch(args);
    }
}
