package com.cincuentazo.controller;

import com.cincuentazo.exception.InvalidConfigurationException;
import com.cincuentazo.view.SceneManager;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TextField;

/**
 * Controlador de la pantalla de inicio (HU-1): permite escoger contra cuantas
 * maquinas se juega y arrancar la partida.
 *
 * @author Santiago Jurado (2537685), Samuel Tutalcha (2536990), Yorman Correa (2538731)
 */
public class StartController {

    /** Campo donde el jugador escribe su nombre. */
    @FXML
    private TextField nameField;

    /** Opcion para jugar contra 1 maquina. */
    @FXML
    private RadioButton oneMachine;

    /** Opcion para jugar contra 2 maquinas. */
    @FXML
    private RadioButton twoMachines;

    /** Opcion para jugar contra 3 maquinas. */
    @FXML
    private RadioButton threeMachines;

    /** Etiqueta donde se muestran los errores de validacion. */
    @FXML
    private Label errorLabel;

    /**
     * Constructor por defecto; JavaFX lo usa al cargar {@code start-view.fxml}.
     */
    public StartController() {
    }

    /**
     * Valida los datos y abre la pantalla de juego. Se ejecuta al pulsar
     * el boton "Iniciar juego".
     */
    @FXML
    private void onStart() {
        String name = nameField.getText() == null ? "" : nameField.getText().trim();
        if (name.isEmpty()) {
            errorLabel.setText("Escribe un nombre para poder empezar.");
            return;
        }
        try {
            SceneManager.showGame(name, selectedMachines());
        } catch (InvalidConfigurationException e) {
            errorLabel.setText(e.getMessage());
        }
    }

    /**
     * Lee cual de las opciones de cantidad de maquinas esta marcada.
     *
     * @return cantidad de maquinas elegida (1, 2 o 3)
     */
    private int selectedMachines() {
        if (threeMachines.isSelected()) {
            return 3;
        }
        if (twoMachines.isSelected()) {
            return 2;
        }
        return 1;
    }
}
