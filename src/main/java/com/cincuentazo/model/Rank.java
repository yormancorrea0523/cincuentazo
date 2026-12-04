package com.cincuentazo.model;

/**
 * Valores de una carta. Cada uno sabe que efectos puede tener sobre la suma
 * de la mesa segun las reglas del Cincuentazo.
 *
 * @author Santiago Jurado (2537685), Samuel Tutalcha (2536990), Yorman Correa (2538731)
 */
public enum Rank {

    /** As: suma 1 o 10, segun convenga. */
    ACE("A"),

    /** Dos: suma 2. */
    TWO("2"),

    /** Tres: suma 3. */
    THREE("3"),

    /** Cuatro: suma 4. */
    FOUR("4"),

    /** Cinco: suma 5. */
    FIVE("5"),

    /** Seis: suma 6. */
    SIX("6"),

    /** Siete: suma 7. */
    SEVEN("7"),

    /** Ocho: suma 8. */
    EIGHT("8"),

    /** Nueve: no suma ni resta. */
    NINE("9"),

    /** Diez: suma 10. */
    TEN("10"),

    /** Jota: resta 10. */
    JACK("J"),

    /** Reina: resta 10. */
    QUEEN("Q"),

    /** Rey: resta 10. */
    KING("K");

    /** Texto corto que se muestra en la carta (A, 2, ..., K). */
    private final String label;

    /**
     * Crea un valor de carta con su texto.
     *
     * @param label texto corto con el que se muestra la carta
     */
    Rank(String label) {
        this.label = label;
    }

    /**
     * Devuelve el texto corto con el que se muestra la carta.
     *
     * @return texto de la carta, por ejemplo "A", "7" o "K"
     */
    public String getLabel() {
        return label;
    }

    /**
     * Valores que esta carta puede aportar a la suma de la mesa.
     * <ul>
     *   <li>2 al 8 y 10: suman su numero.</li>
     *   <li>9: no suma ni resta.</li>
     *   <li>J, Q, K: restan 10.</li>
     *   <li>A: suma 1 o 10.</li>
     * </ul>
     *
     * @return arreglo con una o dos opciones de valor
     */
    public int[] possibleValues() {
        switch (this) {
            case ACE:
                return new int[]{1, 10};
            case NINE:
                return new int[]{0};
            case JACK:
            case QUEEN:
            case KING:
                return new int[]{-10};
            case TWO:
                return new int[]{2};
            case THREE:
                return new int[]{3};
            case FOUR:
                return new int[]{4};
            case FIVE:
                return new int[]{5};
            case SIX:
                return new int[]{6};
            case SEVEN:
                return new int[]{7};
            case EIGHT:
                return new int[]{8};
            default:
                return new int[]{10};
        }
    }
}
