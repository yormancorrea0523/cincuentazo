# Cincuentazo

Mini proyecto 3 de **Fundamentos de Programacion Orientada a Eventos (750014C)**.
Juego de cartas para un jugador humano contra 1, 2 o 3 maquinas, hecho con Java y JavaFX.

## Integrantes

| Nombre            | Codigo     |
|-------------------|------------|
| Santiago Jurado   | 2537685    |
| Samuel Tutalcha   | 2536990    |
| Yorman Correa     | 2538731    |

## Como se juega

Cada jugador tiene siempre 4 cartas. En la mesa hay una suma que no puede pasar de 50.
En su turno el jugador juega una carta, la suma cambia segun su valor y luego toma una
carta del mazo para volver a tener 4. Quien no tenga ninguna carta que pueda jugar queda
eliminado y sus cartas van al final del mazo. Gana el ultimo jugador que quede.

| Carta             | Efecto sobre la suma        |
|-------------------|-----------------------------|
| 2 al 8 y 10       | Suman su numero             |
| 9                 | No suma ni resta            |
| J, Q, K           | Restan 10                   |
| A                 | Suma 1 o 10, a eleccion     |

La carta inicial de la mesa define el punto de partida de la suma (0 con un 9, 1 con un As
y -10 con J, Q o K). Si el mazo se acaba, se barajan las cartas de la mesa (menos la ultima
jugada) y pasan a ser el nuevo mazo; la suma no cambia.

En la interfaz, las cartas que no se pueden jugar en tu turno aparecen atenuadas y las
que si se pueden se levantan al pasar el mouse. Cuando juegas un As y ambos valores caben,
el juego te pregunta cual prefieres.

## Requisitos

* JDK 17 o superior
* Maven 3.8 o superior (IntelliJ y VS Code ya lo traen integrado)
* No hace falta instalar JavaFX por separado: Maven lo descarga como dependencia.

## Como ejecutarlo

### IntelliJ IDEA

1. `File > Open` y elegir la carpeta del proyecto (o su `pom.xml`).
2. Esperar a que Maven termine de descargar las dependencias.
3. Abrir `src/main/java/com/cincuentazo/Launcher.java` y ejecutar su metodo `main`.

### Visual Studio Code

1. Tener instalado el *Extension Pack for Java* y abrir la carpeta del proyecto.
2. Esperar a que se importe el proyecto Maven.
3. Ejecutar la configuracion **Cincuentazo** (`F5`) o abrir `Launcher.java` y usar *Run*.

### Terminal

```bash
mvn javafx:run      # ejecutar el juego
mvn test            # correr las pruebas unitarias
mvn javadoc:javadoc # generar la documentacion (queda en target/site/apidocs)
```

> Se ejecuta `Launcher` y no `Main` porque asi JavaFX funciona desde el IDE sin configurar
> el module path.

## Arquitectura (MVC)

```
src/main/java/com/cincuentazo
  Launcher, Main          arranque de la aplicacion
  model/                  reglas y estado del juego (sin dependencias de JavaFX)
    Card, Rank, Suit, Deck, Player, MachinePlayer, Move, Game
  view/                   CardView (dibujo de cartas) y SceneManager (cambio de pantallas)
  controller/             StartController (inicio) y GameController (partida)
  exception/              excepciones propias
  thread/                 hilos del juego
src/main/resources/com/cincuentazo/view
  start-view.fxml, game-view.fxml, style.css   (editables con Scene Builder)
src/test/java/com/cincuentazo/model
  CardTest, DeckTest, GameTest, MachinePlayerTest
```

## Cumplimiento de lo solicitado

* **Interfaz grafica**: JavaFX con FXML y CSS; muestra la suma de la mesa, el mazo, el turno
  activo, el historial de jugadas y un reloj. Las cartas de las maquinas se ven boca abajo.
* **MVC**: el modelo no conoce la vista; los controladores conectan ambos.
* **Javadoc**: todas las clases y metodos publicos estan documentados.
* **Excepciones**:
  * Marcadas propias: `InvalidMoveException` y `EmptyDeckException`.
  * No marcada propia: `InvalidConfigurationException` (cantidad de maquinas fuera de 1 a 3).
  * De Java: `InterruptedException` (marcada, en los hilos) e `IllegalStateException`,
    `UncheckedIOException` (no marcadas).
* **Dos hilos**:
  * `MachineTurnThread`: simula el turno de la maquina (2 a 4 s para jugar y 2 a 4 s para tomar carta).
  * `GameClockThread`: lleva el tiempo de la partida. Ninguno toca la interfaz directamente,
    usan `Platform.runLater`.
* **Pruebas unitarias**: `CardTest`, `DeckTest`, `GameTest` y `MachinePlayerTest` (JUnit 5).
* **Historias de usuario**: HU-1 (`StartController`), HU-2 a HU-4 (`Game` y `GameController`),
  HU-5 (`Game.eliminateCurrentPlayer`), HU-6 (`Game.isOver` y `Game.getWinner`).


