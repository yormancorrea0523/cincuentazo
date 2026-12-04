package com.cincuentazo.controller;

import com.cincuentazo.exception.InvalidMoveException;
import com.cincuentazo.model.Card;
import com.cincuentazo.model.Game;
import com.cincuentazo.model.MachinePlayer;
import com.cincuentazo.model.Move;
import com.cincuentazo.model.Player;
import com.cincuentazo.thread.GameClockThread;
import com.cincuentazo.thread.MachineTurnThread;
import com.cincuentazo.view.CardView;
import com.cincuentazo.view.SceneManager;
import javafx.animation.PauseTransition;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.util.Duration;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Controlador de la pantalla de juego. Conecta el modelo ({@link Game}) con
 * la vista y coordina los turnos del humano y de las maquinas (HU-2 a HU-6).
 *
 * @author Santiago Jurado (2537685), Samuel Tutalcha (2536990), Yorman Correa (2538731)
 */
public class GameController {

    /** Muestra de quien es el turno. */
    @FXML
    private Label turnLabel;

    /** Muestra cuantas cartas quedan en el mazo. */
    @FXML
    private Label deckLabel;

    /** Muestra el tiempo transcurrido de la partida. */
    @FXML
    private Label clockLabel;

    /** Contenedor de las manos (boca abajo) de las maquinas. */
    @FXML
    private HBox machinesBox;

    /** Contenedor del mazo y de la ultima carta jugada. */
    @FXML
    private HBox tableBox;

    /** Muestra la suma actual de la mesa. */
    @FXML
    private Label sumLabel;

    /** Mensajes para el jugador (turno, errores, eliminaciones). */
    @FXML
    private Label messageLabel;

    /** Lista visual del historial de jugadas. */
    @FXML
    private ListView<String> logList;

    /** Recuadro del jugador humano (nombre y mano). */
    @FXML
    private VBox humanBox;

    /** Contenedor de las cartas (boca arriba) del humano. */
    @FXML
    private HBox handBox;

    /** Muestra el nombre del jugador humano. */
    @FXML
    private Label humanNameLabel;

    /** Datos del historial que se muestran en {@link #logList}. */
    private final ObservableList<String> log = FXCollections.observableArrayList();

    /** Modelo de la partida en curso. */
    private Game game;

    /** Referencia al jugador humano dentro del modelo. */
    private Player human;

    /** Indica si el humano puede hacer clic en sus cartas en este momento. */
    private boolean humanTurn;

    /** Indica que se salio de la partida y ya no se debe actualizar nada. */
    private boolean stopped;

    /** Hilo que simula el turno de la maquina actual. */
    private MachineTurnThread machineThread;

    /** Hilo que cuenta el tiempo de la partida. */
    private GameClockThread clockThread;

    /** Pausa breve que se usa antes de pasar al siguiente turno tras una eliminacion. */
    private PauseTransition nextTurnPause;

    /**
     * Constructor por defecto; JavaFX lo usa al cargar {@code game-view.fxml}.
     */
    public GameController() {
    }

    /**
     * Crea la partida, reparte las cartas y empieza el primer turno.
     *
     * @param humanName    nombre del jugador humano
     * @param machineCount cantidad de maquinas (1 a 3)
     */
    public void startGame(String humanName, int machineCount) {
        game = new Game(humanName, machineCount);
        human = game.getPlayers().get(0);
        logList.setItems(log);
        addLog("Partida iniciada. Carta inicial: " + game.getTopCard()
                + ", la suma empieza en " + game.getTableSum() + ".");

        clockThread = new GameClockThread(seconds -> Platform.runLater(() -> updateClock(seconds)));
        clockThread.start();

        refresh();
        beginTurn();
    }

    /**
     * Detiene los hilos y las pausas pendientes. Se llama al salir de la partida.
     */
    public void shutdown() {
        stopped = true;
        if (machineThread != null) {
            machineThread.interrupt();
        }
        if (clockThread != null) {
            clockThread.stopClock();
        }
        if (nextTurnPause != null) {
            nextTurnPause.stop();
        }
    }

    /**
     * Vuelve a la pantalla de inicio. Se ejecuta al pulsar "Nueva partida".
     */
    @FXML
    private void onNewGame() {
        SceneManager.showStart();
    }

    // ------------------------------------------------------------------
    // Flujo de turnos
    // ------------------------------------------------------------------

    /**
     * Inicia el turno del jugador actual. Si la partida termino muestra al
     * ganador; si el jugador no puede jugar lo elimina; si es humano habilita
     * sus cartas y si es maquina lanza su hilo.
     */
    private void beginTurn() {
        if (stopped) {
            return;
        }
        if (game.isOver()) {
            finishGame();
            return;
        }
        Player current = game.getCurrentPlayer();

        if (!game.currentPlayerCanPlay()) {
            eliminateCurrent(current);
            return;
        }

        refresh();
        if (current.isHuman()) {
            humanTurn = true;
            messageLabel.setText("Es tu turno. Elige una carta de tu mano.");
            refreshHand();
        } else {
            humanTurn = false;
            messageLabel.setText(current.getName() + " esta pensando...");
            startMachineTurn();
        }
    }

    /**
     * Elimina al jugador del turno (HU-5), avisa en pantalla y, tras una
     * pausa corta, pasa al siguiente turno.
     *
     * @param current jugador que se elimina
     */
    private void eliminateCurrent(Player current) {
        addLog(current.getName() + " no tiene cartas que pueda jugar y queda eliminado.");
        game.eliminateCurrentPlayer();
        messageLabel.setText(current.getName() + " fue eliminado.");
        if (current.isHuman()) {
            showInfo("Eliminado", "No tenias ninguna carta que pudieras jugar. "
                    + "Puedes ver como termina la partida.");
        }
        game.nextTurn();
        refresh();
        pauseThen(1200, this::beginTurn);
    }

    /**
     * Lanza el hilo que juega y toma carta por la maquina del turno.
     * Las acciones se pasan al hilo de JavaFX con {@link Platform#runLater(Runnable)}.
     */
    private void startMachineTurn() {
        machineThread = new MachineTurnThread(
                () -> Platform.runLater(this::machinePlays),
                () -> Platform.runLater(this::machineDraws));
        machineThread.start();
    }

    /**
     * La maquina del turno elige una carta valida y la juega en la mesa (HU-3).
     */
    private void machinePlays() {
        if (stopped) {
            return;
        }
        MachinePlayer machine = (MachinePlayer) game.getCurrentPlayer();
        Move move = machine.chooseMove(game.getTableSum(), Game.LIMIT);
        try {
            game.playCard(move.getCard(), move.getValue());
            addLog(machine.getName() + " juega " + move.getCard()
                    + " y la suma queda en " + game.getTableSum() + ".");
        } catch (InvalidMoveException e) {
            // La maquina solo elige cartas validas, esto no deberia ocurrir.
            addLog("Jugada invalida de " + machine.getName() + ": " + e.getMessage());
        }
        refresh();
    }

    /**
     * La maquina del turno toma una carta del mazo (HU-4) y el turno pasa
     * al siguiente jugador.
     */
    private void machineDraws() {
        if (stopped) {
            return;
        }
        Player machine = game.getCurrentPlayer();
        game.drawForCurrentPlayer();
        addLog(machine.getName() + " toma una carta del mazo.");
        game.nextTurn();
        refresh();
        beginTurn();
    }

    /**
     * Atiende el clic del humano sobre una carta de su mano: valida la jugada,
     * pregunta el valor del As si hace falta, juega la carta, toma una del
     * mazo y pasa el turno (HU-3 y HU-4).
     *
     * @param card carta sobre la que se hizo clic
     */
    private void onHumanCardClicked(Card card) {
        if (!humanTurn || stopped) {
            return;
        }
        int sum = game.getTableSum();
        List<Integer> valid = new ArrayList<>();
        for (int v : card.possibleValues()) {
            if (sum + v <= Game.LIMIT) {
                valid.add(v);
            }
        }
        if (valid.isEmpty()) {
            messageLabel.setText("Con " + card + " la suma pasaria de 50. Elige otra carta.");
            return;
        }
        int value = valid.size() == 1 ? valid.get(0) : askAceValue();

        try {
            game.playCard(card, value);
        } catch (InvalidMoveException e) {
            messageLabel.setText(e.getMessage());
            return;
        }
        humanTurn = false;
        addLog(human.getName() + " juega " + card + " y la suma queda en " + game.getTableSum() + ".");
        game.drawForCurrentPlayer();
        addLog(human.getName() + " toma una carta del mazo.");
        game.nextTurn();
        refresh();
        beginTurn();
    }

    /**
     * Muestra un dialogo para que el humano elija si su As vale 1 o 10.
     *
     * @return 10 si elige "Sumar 10"; 1 si elige "Sumar 1" o cierra el dialogo
     */
    private int askAceValue() {
        ButtonType one = new ButtonType("Sumar 1");
        ButtonType ten = new ButtonType("Sumar 10");
        Alert alert = new Alert(Alert.AlertType.NONE,
                "El As puede valer 1 o 10. Cual prefieres?", one, ten);
        alert.setTitle("Valor del As");
        Optional<ButtonType> choice = alert.showAndWait();
        return choice.isPresent() && choice.get() == ten ? 10 : 1;
    }

    /**
     * Termina la partida (HU-6): detiene el reloj y anuncia al ganador.
     */
    private void finishGame() {
        if (clockThread != null) {
            clockThread.stopClock();
        }
        humanTurn = false;
        Player winner = game.getWinner();
        String text = winner == null ? "La partida termino." : "Ganador: " + winner.getName();
        addLog(text);
        messageLabel.setText(text);
        refresh();
        if (winner != null) {
            String detail = winner.isHuman()
                    ? "Felicitaciones, eres el ultimo jugador en pie."
                    : winner.getName() + " fue el ultimo jugador en pie.";
            showInfo("Fin del juego", text + "\n" + detail);
        }
    }

    // ------------------------------------------------------------------
    // Actualizacion de la vista
    // ------------------------------------------------------------------

    /**
     * Redibuja toda la pantalla con el estado actual del modelo: suma, mazo,
     * turno, mesa, maquinas y mano del humano.
     */
    private void refresh() {
        sumLabel.setText(String.valueOf(game.getTableSum()));
        deckLabel.setText("Mazo: " + game.getDeckSize() + " cartas");
        Player current = game.getCurrentPlayer();
        turnLabel.setText(game.isOver() ? "Fin del juego" : "Turno de " + current.getName());

        tableBox.getChildren().setAll(
                labeled(CardView.faceDown(), "Mazo"),
                labeled(CardView.faceUp(game.getTopCard()), "Ultima carta"));

        refreshMachines(current);
        refreshHand();
    }

    /**
     * Dibuja a cada maquina con sus cartas boca abajo y resalta a la que
     * tiene el turno o a las eliminadas.
     *
     * @param current jugador que tiene el turno
     */
    private void refreshMachines(Player current) {
        machinesBox.getChildren().clear();
        for (Player p : game.getPlayers()) {
            if (p.isHuman()) {
                continue;
            }
            HBox cards = new HBox(-44);
            cards.setAlignment(Pos.CENTER);
            for (int i = 0; i < p.getHand().size(); i++) {
                cards.getChildren().add(CardView.faceDown());
            }
            Label state = new Label(p.isEliminated() ? "Eliminado" : p.getHand().size() + " cartas");
            state.getStyleClass().add("info-text");
            VBox box = new VBox(6, name(p.getName()), cards, state);
            box.setAlignment(Pos.CENTER);
            box.getStyleClass().add("player-box");
            if (p == current && !game.isOver()) {
                box.getStyleClass().add("player-box-active");
            }
            if (p.isEliminated()) {
                box.getStyleClass().add("player-box-out");
            }
            machinesBox.getChildren().add(box);
        }
    }

    /**
     * Dibuja la mano del humano boca arriba. En su turno, las cartas jugables
     * se pueden pulsar y las demas aparecen atenuadas.
     */
    private void refreshHand() {
        handBox.getChildren().clear();
        boolean out = human.isEliminated();
        humanNameLabel.setText(human.getName() + (out ? " (eliminado)" : ""));
        humanBox.getStyleClass().removeAll("player-box-active", "player-box-out");
        if (out) {
            humanBox.getStyleClass().add("player-box-out");
        } else if (game.getCurrentPlayer() == human && !game.isOver()) {
            humanBox.getStyleClass().add("player-box-active");
        }

        int sum = game.getTableSum();
        for (Card card : human.getHand()) {
            StackPane view = CardView.faceUp(card);
            boolean playable = humanTurn && card.isPlayable(sum, Game.LIMIT);
            if (playable) {
                view.getStyleClass().add("card-clickable");
                view.setOnMouseClicked(e -> onHumanCardClicked(card));
            } else if (humanTurn) {
                view.getStyleClass().add("card-disabled");
            }
            handBox.getChildren().add(view);
        }
    }

    /**
     * Pone un texto debajo de una carta.
     *
     * @param card nodo de la carta
     * @param text texto que se muestra debajo
     * @return contenedor con la carta y su texto
     */
    private VBox labeled(StackPane card, String text) {
        Label label = new Label(text);
        label.getStyleClass().add("info-text");
        VBox box = new VBox(6, card, label);
        box.setAlignment(Pos.CENTER);
        return box;
    }

    /**
     * Crea la etiqueta con el nombre de un jugador.
     *
     * @param text nombre del jugador
     * @return etiqueta con estilo de nombre
     */
    private Label name(String text) {
        Label label = new Label(text);
        label.getStyleClass().add("player-name");
        return label;
    }

    /**
     * Actualiza el reloj en formato mm:ss.
     *
     * @param seconds segundos transcurridos desde el inicio de la partida
     */
    private void updateClock(int seconds) {
        clockLabel.setText(String.format("Tiempo: %02d:%02d", seconds / 60, seconds % 60));
    }

    /**
     * Agrega una linea al historial y lo desplaza hasta el final.
     *
     * @param text texto de la jugada o evento
     */
    private void addLog(String text) {
        log.add(text);
        logList.scrollTo(log.size() - 1);
    }

    /**
     * Ejecuta una accion despues de una pausa sin bloquear la interfaz.
     *
     * @param millis duracion de la pausa en milisegundos
     * @param action accion a ejecutar al terminar la pausa
     */
    private void pauseThen(int millis, Runnable action) {
        nextTurnPause = new PauseTransition(Duration.millis(millis));
        nextTurnPause.setOnFinished(e -> action.run());
        nextTurnPause.play();
    }

    /**
     * Muestra un dialogo informativo. Se pospone con
     * {@link Platform#runLater(Runnable)} para no abrirlo en medio de una animacion.
     *
     * @param title titulo de la ventana
     * @param text  mensaje que se muestra
     */
    private void showInfo(String title, String text) {
        Platform.runLater(() -> {
            if (stopped) {
                return;
            }
            Alert alert = new Alert(Alert.AlertType.INFORMATION, text, ButtonType.OK);
            alert.setTitle(title);
            alert.setHeaderText(null);
            alert.showAndWait();
        });
    }
}
