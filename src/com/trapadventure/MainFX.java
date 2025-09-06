package com.trapadventure;

import javafx.animation.AnimationTimer;
import javafx.application.Application;
import javafx.geometry.Pos;
import javafx.scene.Group;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.stage.Stage;

import java.util.ArrayList;
import java.util.List;

public class MainFX extends Application {
    private static final int WIDTH = 900;
    private static final int HEIGHT = 600;

    private Group world = new Group();          // everything that scrolls (background + world)
    private Group uiLayer = new Group();        // static UI
    private BackgroundManager bg;
    private Player player;
    private List<Platform> platforms = new ArrayList<>();
    private List<Obstacle> obstacles = new ArrayList<>();
    private Platform exitPlatform;

    private AnimationTimer loop;
    private boolean running = false;

    private Label overlayLabel;
    private Button restartBtn;

    // camera offset (simple horizontal following)
    private double cameraX = 0;

    @Override
    public void start(Stage stage) {
        // root layout: stack world and UI controls
        StackPane root = new StackPane();
        Pane worldPane = new Pane();
        worldPane.setPrefSize(WIDTH, HEIGHT);

        // background + world
        bg = new BackgroundManager(world, WIDTH, HEIGHT);
        worldPane.getChildren().add(world);
        // NOTE: We'll not use worldPane background to allow bg nodes inside `world`

        // UI layer (buttons)
        BorderPane overlay = new BorderPane();
        overlay.setPickOnBounds(false);

        HBox controls = new HBox(10);
        controls.setAlignment(Pos.CENTER);
        controls.setTranslateY(HEIGHT - 70);
        controls.setPrefWidth(WIDTH);

        Button playBtn = new Button("Play");
        Button pauseBtn = new Button("Pause");
        restartBtn = new Button("Restart");
        playBtn.setFocusTraversable(false);
        pauseBtn.setFocusTraversable(false);
        restartBtn.setFocusTraversable(false);

        // movement buttons
        Button leftBtn = new Button("◀");
        Button rightBtn = new Button("▶");
        Button jumpBtn = new Button("▲");
        leftBtn.setPrefWidth(60);
        rightBtn.setPrefWidth(60);
        jumpBtn.setPrefWidth(60);
        leftBtn.setFocusTraversable(false);
        rightBtn.setFocusTraversable(false);
        jumpBtn.setFocusTraversable(false);

        controls.getChildren().addAll(playBtn, pauseBtn, restartBtn, new Label("   "), leftBtn, rightBtn, jumpBtn);
        overlay.setBottom(controls);

        // HUD top-left
        Label instructions = new Label("Keys: ← → to move, ↑ / Space to jump. Use Play / Pause / Restart buttons.");
        instructions.setTextFill(Color.WHITE);
        instructions.setFont(Font.font(14));
        instructions.setTranslateX(10);
        instructions.setTranslateY(10);
        uiLayer.getChildren().add(instructions);

        // overlay center for game over / complete
        overlayLabel = new Label("");
        overlayLabel.setFont(Font.font(48));
        overlayLabel.setTextFill(Color.WHITE);
        overlayLabel.setStyle("-fx-effect: dropshadow( gaussian , black , 8 , 0 , 0 , 0 );");
        overlayLabel.setVisible(false);
        overlayLabel.setTranslateY(-40);
        overlayLabel.setTranslateX(0);

        restartBtn.setOnAction(e -> restartLevel());
        playBtn.setOnAction(e -> startGame());
        pauseBtn.setOnAction(e -> pauseGame());

        leftBtn.setOnMousePressed(e -> player.setLeft(true));
        leftBtn.setOnMouseReleased(e -> player.setLeft(false));
        rightBtn.setOnMousePressed(e -> player.setRight(true));
        rightBtn.setOnMouseReleased(e -> player.setRight(false));
        jumpBtn.setOnAction(e -> player.requestJump());

        // Build level: player, platforms, obstacles, exit
        buildLevel();

        // Add overlayLabel and restart to uiLayer (center)
        uiLayer.getChildren().addAll(overlayLabel);

        // Put worldPane and UI overlay inside StackPane
        root.getChildren().addAll(worldPane, overlay, uiLayer);

        Scene scene = new Scene(root, WIDTH, HEIGHT);

        // Keyboard controls
        scene.setOnKeyPressed(e -> {
            KeyCode k = e.getCode();
            if (k == KeyCode.LEFT) player.setLeft(true);
            if (k == KeyCode.RIGHT) player.setRight(true);
            if (k == KeyCode.UP || k == KeyCode.SPACE) player.requestJump();
            if (k == KeyCode.P) togglePause();
            if (k == KeyCode.R) restartLevel();
            if (k == KeyCode.ENTER) startGame();
        });
        scene.setOnKeyReleased(e -> {
            KeyCode k = e.getCode();
            if (k == KeyCode.LEFT) player.setLeft(false);
            if (k == KeyCode.RIGHT) player.setRight(false);
        });

        stage.setTitle("Trap Adventure - Java App");
        stage.setScene(scene);
        stage.show();

        // Game loop
        loop = new AnimationTimer() {
            private long last = 0;
            @Override
            public void handle(long now) {
                if (last == 0) last = now;
                double dt = Math.min(0.04, (now - last) / 1e9);
                last = now;
                if (running) update(dt);
            }
        };

        // start paused initially
        pauseGame();
    }

    private void buildLevel() {
        world.getChildren().clear();
        platforms.clear();
        obstacles.clear();

        // Background manager already added bg nodes to world in constructor.
        // Add ground and platforms (world coordinates)
        Platform ground = new Platform(0, 560, 3000, 40); // wide ground so camera can move
        addPlatform(ground);

        addPlatform(new Platform(200, 460, 140, 20));
        addPlatform(new Platform(420, 380, 140, 20));
        addPlatform(new Platform(700, 320, 160, 20));
        addPlatform(new Platform(1000, 440, 120, 20));
        addPlatform(new Platform(1250, 360, 160, 20));
        addPlatform(new Platform(1550, 420, 180, 20));
        addPlatform(new Platform(1850, 360, 140, 20));
        addPlatform(new Platform(2100, 300, 200, 20));
        addPlatform(new Platform(2400, 420, 300, 20));

        // obstacles (spikes) placed in world coordinates
        addObstacle(new Obstacle(360, 500));
        addObstacle(new Obstacle(900, 520));
        addObstacle(new Obstacle(1350, 400));
        addObstacle(new Obstacle(1700, 500));
        addObstacle(new Obstacle(2000, 260));
        addObstacle(new Obstacle(2300, 500));

        // Exit (destination)
        exitPlatform = new Platform(2700, 360, 120, 20);
        exitPlatform.getNode().setFill(Color.DARKGREEN);
        addPlatform(exitPlatform);

        // Player start
        player = new Player(100, 480);
        world.getChildren().add(player.getNode());

        // ensure background is behind everything (bg nodes are earlier in world children)
        // move bg nodes to bottom (BackgroundManager already added them first)
    }

    private void addPlatform(Platform p) {
        platforms.add(p);
        world.getChildren().add(p.getNode());
    }

    private void addObstacle(Obstacle o) {
        obstacles.add(o);
        world.getChildren().add(o.getNode());
    }

    private void update(double dt) {
        player.update(dt);

        // horizontal camera following (player centered horizontally)
        double targetCameraX = player.getX() - 350; // keep player around 350 px from left
        cameraX += (targetCameraX - cameraX) * 0.12; // smooth follow

        // move world group opposite to cameraX to create scrolling
        world.setTranslateX(-cameraX);

        // update background with player world X (not screen X)
        bg.update(player.getX());

        // collisions: platforms
        boolean onAnyPlatform = false;
        for (Platform p : platforms) {
            if (p.checkCollisionWithPlayer(player)) onAnyPlatform = true;
        }
        player.setOnGround(onAnyPlatform);

        // obstacles: if player intersects any spike -> game over
        for (Obstacle o : obstacles) {
            if (o.intersectsPlayer(player)) {
                // game over
                gameOver();
                return;
            }
        }

        // check exit reached (player's feet intersects exit platform)
        if (exitPlatform != null && exitPlatform.checkReachedExit(player)) {
            levelComplete();
            return;
        }
    }

    private void startGame() {
        running = true;
        loop.start();
        overlayLabel.setVisible(false);
    }

    private void pauseGame() {
        running = false;
        loop.stop();
    }

    private void togglePause() {
        if (running) pauseGame(); else startGame();
    }

    private void gameOver() {
        pauseGame();
        overlayLabel.setText("GAME OVER");
        overlayLabel.setVisible(true);
    }

    private void levelComplete() {
        pauseGame();
        overlayLabel.setText("LEVEL COMPLETE!");
        overlayLabel.setVisible(true);
    }

    private void restartLevel() {
        overlayLabel.setVisible(false);
        buildLevel();
        cameraX = 0;
    }

    public static void main(String[] args) {
        launch(args);
    }
}
