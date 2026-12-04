package com.cincuentazo;

/**
 * Punto de entrada alterno. Al no extender {@code Application}, permite
 * ejecutar el proyecto desde IntelliJ IDEA o VS Code con JavaFX como
 * dependencia de Maven sin configurar el module path a mano.
 *
 * @author Santiago Jurado (2537685), Samuel Tutalcha (2536990), Yorman Correa (2538731)
 */
public class Launcher {

    /**
     * Constructor por defecto; la clase solo se usa por su metodo {@link #main(String[])}.
     */
    public Launcher() {
    }

    /**
     * Delega el arranque en {@link Main#main(String[])}.
     *
     * @param args argumentos de la linea de comandos (no se usan)
     */
    public static void main(String[] args) {
        Main.main(args);
    }
}
