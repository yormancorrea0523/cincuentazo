package com.cincuentazo.exception;

/**
 * Excepcion marcada (checked) propia del juego. Indica que se intento tomar
 * una carta de un mazo que no tiene cartas disponibles.
 *
 * @author Santiago Jurado (2537685), Samuel Tutalcha (2536990), Yorman Correa (2538731)
 */
public class EmptyDeckException extends Exception {

    /**
     * Crea la excepcion con un mensaje descriptivo.
     *
     * @param message detalle del error
     */
    public EmptyDeckException(String message) {
        super(message);
    }
}
