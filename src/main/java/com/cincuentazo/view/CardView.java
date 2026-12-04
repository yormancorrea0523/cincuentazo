package com.cincuentazo.view;

import com.cincuentazo.model.Card;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

/**
 * Representacion grafica de una carta, dibujada con nodos de JavaFX
 * (no depende de imagenes externas).
 *
 * @author Santiago Jurado (2537685), Samuel Tutalcha (2536990), Yorman Correa (2538731)
 */
public final class CardView {

    /**
     * Constructor privado: es una clase de utilidad con solo metodos estaticos.
     */
    private CardView() {
    }

    /**
     * Crea una carta boca arriba.
     *
     * @param card carta a mostrar
     * @return nodo con la carta
     */
    public static StackPane faceUp(Card card) {
        Label rank = new Label(card.getRank().getLabel());
        rank.getStyleClass().add("card-rank");
        Label suit = new Label(card.getSuit().getSymbol());
        suit.getStyleClass().add("card-suit");

        VBox content = new VBox(2, rank, suit);
        content.setAlignment(Pos.CENTER);

        StackPane pane = new StackPane(content);
        pane.getStyleClass().add("card");
        pane.getStyleClass().add(card.getSuit().isRed() ? "card-red" : "card-black");
        return pane;
    }

    /**
     * Crea una carta boca abajo.
     *
     * @return nodo con el reverso de una carta
     */
    public static StackPane faceDown() {
        Label mark = new Label("C50");
        mark.getStyleClass().add("card-back-mark");
        StackPane pane = new StackPane(mark);
        pane.getStyleClass().addAll("card", "card-back");
        return pane;
    }
}
