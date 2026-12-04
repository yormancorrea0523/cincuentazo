package com.cincuentazo.exception;

/**
 * Excepcion no marcada (unchecked) propia del juego. Se lanza cuando se
 * intenta crear una partida con una configuracion que las reglas no permiten,
 * por ejemplo una cantidad de jugadores maquina distinta de 1, 2 o 3.
 *
 * @author Santiago Jurado (2537685), Samuel Tutalcha (2536990), Yorman Correa (2538731)
 */
public class InvalidConfigurationException extends RuntimeException {

    /**
     * Crea la excepcion con un mensaje descriptivo.
     *
     * @param message detalle de la configuracion invalida
     */
    public InvalidConfigurationException(String message) {
        super(message);
    }
}
