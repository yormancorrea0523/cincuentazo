package com.cincuentazo.view;

import com.cincuentazo.controller.GameController;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;
import java.io.UncheckedIOException;

/**
 * Se encarga de cargar los archivos FXML y cambiar entre pantallas.
 *
 * @author Santiago Jurado (2537685), Samuel Tutalcha (2536990), Yorman Correa (2538731)
 */
public final class SceneManager {

    /** Ruta de la hoja de estilos comun a todas las pantallas. */
    private static final String CSS = "/com/cincuentazo/view/style.css";

    /** Ventana principal de la aplicacion. */
    private static Stage stage;

    /** Controlador de la partida en curso, o {@code null} si no hay partida. */
    private static GameController activeGame;

    /**
     * Constructor privado: es una clase de utilidad con solo metodos estaticos.
     */
    private SceneManager() {
    }

    /**
     * Guarda la ventana principal donde se mostraran las pantallas.
     *
     * @param primaryStage ventana principal de la aplicacion
     */
    public static void init(Stage primaryStage) {
        stage = primaryStage;
    }

    /**
     * Muestra la pantalla de inicio donde se elige el numero de maquinas.
     * Si habia una partida en curso, primero detiene sus hilos.
     */
    public static void showStart() {
        stopActiveGame();
        show("/com/cincuentazo/view/start-view.fxml", 960, 700);
    }

    /**
     * Muestra la pantalla de juego y arranca la partida.
     *
     * @param humanName    nombre del jugador
     * @param machineCount cantidad de maquinas
     * @throws UncheckedIOException si no se puede cargar el archivo FXML
     */
    public static void showGame(String humanName, int machineCount) {
        stopActiveGame();
        FXMLLoader loader = new FXMLLoader(SceneManager.class.getResource(
                "/com/cincuentazo/view/game-view.fxml"));
        try {
            Parent root = loader.load();
            activeGame = loader.getController();
            apply(root, 1100, 760);
            activeGame.startGame(humanName, machineCount);
        } catch (IOException e) {
            throw new UncheckedIOException("No se pudo cargar la pantalla de juego", e);
        }
    }

    /**
     * Detiene los hilos de la partida activa, si existe, y la olvida.
     */
    private static void stopActiveGame() {
        if (activeGame != null) {
            activeGame.shutdown();
            activeGame = null;
        }
    }

    /**
     * Carga un archivo FXML y lo muestra en la ventana.
     *
     * @param fxml ruta del archivo FXML dentro de los recursos
     * @param w    ancho de la escena
     * @param h    alto de la escena
     * @throws UncheckedIOException si no se puede cargar el archivo
     */
    private static void show(String fxml, double w, double h) {
        try {
            Parent root = FXMLLoader.load(SceneManager.class.getResource(fxml));
            apply(root, w, h);
        } catch (IOException e) {
            throw new UncheckedIOException("No se pudo cargar " + fxml, e);
        }
    }

    /**
     * Crea una escena con la hoja de estilos y la pone en la ventana.
     *
     * @param root nodo raiz de la pantalla
     * @param w    ancho de la escena
     * @param h    alto de la escena
     */
    private static void apply(Parent root, double w, double h) {
        Scene scene = new Scene(root, w, h);
        scene.getStylesheets().add(SceneManager.class.getResource(CSS).toExternalForm());
        stage.setScene(scene);
    }
}
