package com.cincuentazo.exception;

/**
 * Excepcion marcada (checked) propia del juego. Se lanza cuando un jugador
 * intenta jugar una carta que no esta en su mano o que haria que la suma de
 * la mesa supere el limite permitido.
 *
 * @author Santiago Jurado (2537685), Samuel Tutalcha (2536990), Yorman Correa (2538731)
 */
public class InvalidMoveException extends Exception {

    /**
     * Crea la excepcion con un mensaje descriptivo.
     *
     * @param message explicacion del movimiento invalido
     */
    public InvalidMoveException(String message) {
        super(message);
    }
}
