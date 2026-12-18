package com.racing.view;

import com.racing.model.*;
import javafx.animation.AnimationTimer;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.effect.DropShadow;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import java.util.*;

public class RaceView {

    public interface MenuNavigator {
        void onBackToMenu();
        void onRestart();
    }

    private static class SmokeParticle {
        final Circle node;
        final double vx, vy;
        double life, maxLife;

        SmokeParticle(double x, double y, double vx, double vy, double radius, Color color, double maxLife) {
            this.node = new Circle(x, y, radius, color);
            this.vx = vx;
            this.vy = vy;
            this.life = maxLife;
            this.maxLife = maxLife;
        }
    }

    private final RaceManager raceManager;
    private final MenuNavigator navigator;
    private final Set<KeyCode> pressedKeys = new HashSet<>();
    private final List<SmokeParticle> particles = new ArrayList<>();
    private final Random random = new Random();

    private Group p1Node, p2Node;
    private Rectangle p1BrakeLights, p2BrakeLights;
    private Pane particleLayer;
    private final List<Rectangle> checkpointDebugRects = new ArrayList<>();
    private final Map<Obstacle, Node> obstacleNodes = new HashMap<>();

    private Label p1LapLabel, p1SpeedLabel, p2LapLabel, p2SpeedLabel, timerLabel, countdownLabel;
    private ProgressBar p1SpeedBar, p2SpeedBar;
    private VBox winnerOverlay;
    private Label winnerTextLabel, winnerTimeLabel;
    private AnimationTimer gameLoop;
    private double particleSpawnAccum = 0;

    public RaceView(RaceManager raceManager, MenuNavigator navigator) {
        this.raceManager = raceManager;
        this.navigator = navigator;
    }

    public Scene createScene() {
        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: #1b1b2f;");
        root.setTop(createHud());

        Pane trackPane = createTrackPane();
        countdownLabel = new Label("3");
        countdownLabel.setFont(Font.font("System", FontWeight.EXTRA_BOLD, 76));
        countdownLabel.setTextFill(Color.web("#ffd60a"));
        countdownLabel.setStyle("-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.85), 14, 0.7, 0, 0);");

        winnerOverlay = createWinnerOverlay();
        winnerOverlay.setVisible(false);

        StackPane centerStack = new StackPane(trackPane, countdownLabel, winnerOverlay);
        root.setCenter(centerStack);

        Scene scene = new Scene(root, Track.WIDTH, Track.HEIGHT + 100);
        scene.setOnKeyPressed(e -> pressedKeys.add(e.getCode()));
        scene.setOnKeyReleased(e -> pressedKeys.remove(e.getCode()));

        startLoop();
        return scene;
    }

    private HBox createHud() {
        HBox hud = new HBox(20);
        hud.setPrefHeight(100);
        hud.setPadding(new Insets(10, 22, 10, 22));
        hud.setAlignment(Pos.CENTER);
        hud.setStyle("-fx-background-color: #16213e; -fx-border-color: #0f3460; -fx-border-width: 0 0 2 0;");

        p1LapLabel = new Label();
        p1SpeedLabel = new Label();
        p1SpeedBar = new ProgressBar(0);
        VBox p1Hud = buildPlayerHudBox("P1 (WASD): " + raceManager.getPlayer1().getName(), "#ffd60a",
                p1LapLabel, p1SpeedLabel, p1SpeedBar);

        timerLabel = new Label("00:00.00");
        timerLabel.setFont(Font.font("Monospaced", FontWeight.EXTRA_BOLD, 26));
        timerLabel.setTextFill(Color.web("#00f5d4"));

        CheckBox debugCheckpoints = new CheckBox("Show Checkpoints");
        debugCheckpoints.setTextFill(Color.LIGHTGRAY);
        debugCheckpoints.setFocusTraversable(false);
        debugCheckpoints.setOnAction(e -> {
            boolean show = debugCheckpoints.isSelected();
            checkpointDebugRects.forEach(r -> r.setVisible(show));
        });

        Label raceTimeHeader = new Label("RACE TIME");
        raceTimeHeader.setTextFill(Color.web("#adb5bd"));
        raceTimeHeader.setFont(Font.font("System", FontWeight.BOLD, 12));

        VBox centerHud = new VBox(6, raceTimeHeader, timerLabel, debugCheckpoints);
        centerHud.setAlignment(Pos.CENTER);
        HBox.setHgrow(centerHud, Priority.ALWAYS);

        p2LapLabel = new Label();
        p2SpeedLabel = new Label();
        p2SpeedBar = new ProgressBar(0);
        VBox p2Hud = buildPlayerHudBox("P2 (ARROWS): " + raceManager.getPlayer2().getName(), "#ff4dff",
                p2LapLabel, p2SpeedLabel, p2SpeedBar);

        hud.getChildren().addAll(p1Hud, centerHud, p2Hud);
        return hud;
    }

    private VBox buildPlayerHudBox(String name, String color, Label lapLbl, Label spdLbl, ProgressBar bar) {
        Label nameLbl = new Label(name);
        nameLbl.setFont(Font.font("System", FontWeight.BOLD, 15));
        nameLbl.setTextFill(Color.web(color));

        lapLbl.setTextFill(Color.WHITE);
        lapLbl.setFont(Font.font("System", FontWeight.BOLD, 14));
        spdLbl.setTextFill(Color.web("#e0fbfc"));
        bar.setPrefWidth(220);
        bar.setStyle("-fx-accent: " + color + ";");

        VBox box = new VBox(4, nameLbl, new HBox(15, lapLbl, spdLbl), bar);
        box.setPrefWidth(300);
        return box;
    }

    private Pane createTrackPane() {
        Pane pane = new Pane();
        pane.setPrefSize(Track.WIDTH, Track.HEIGHT);
        pane.setMaxSize(Track.WIDTH, Track.HEIGHT);
        pane.setClip(new Rectangle(Track.WIDTH, Track.HEIGHT));

        // 1. Classic dark racing turf
        Rectangle grass = new Rectangle(0, 0, Track.WIDTH, Track.HEIGHT);
        grass.setFill(Color.web("#2d6a4f"));
        pane.getChildren().add(grass);

        // 2. Asphalt road + red-and-white racing curbs
        Rectangle roadOuter = new Rectangle(Track.OUTER_X, Track.OUTER_Y, Track.OUTER_W, Track.OUTER_H);
        roadOuter.setArcWidth(Track.OUTER_ARC);
        roadOuter.setArcHeight(Track.OUTER_ARC);
        roadOuter.setFill(Color.web("#3d405b"));

        Rectangle outerCurbWhite = new Rectangle(Track.OUTER_X, Track.OUTER_Y, Track.OUTER_W, Track.OUTER_H);
        outerCurbWhite.setArcWidth(Track.OUTER_ARC);
        outerCurbWhite.setArcHeight(Track.OUTER_ARC);
        outerCurbWhite.setFill(Color.TRANSPARENT);
        outerCurbWhite.setStroke(Color.WHITE);
        outerCurbWhite.setStrokeWidth(8);

        Rectangle outerCurbRed = new Rectangle(Track.OUTER_X, Track.OUTER_Y, Track.OUTER_W, Track.OUTER_H);
        outerCurbRed.setArcWidth(Track.OUTER_ARC);
        outerCurbRed.setArcHeight(Track.OUTER_ARC);
        outerCurbRed.setFill(Color.TRANSPARENT);
        outerCurbRed.setStroke(Color.web("#e63946"));
        outerCurbRed.setStrokeWidth(8);
        outerCurbRed.getStrokeDashArray().addAll(18.0, 18.0);

        // Dashed yellow center lane line
        Rectangle centerLane = new Rectangle(155, 122.5, 790, 395);
        centerLane.setArcWidth(105);
        centerLane.setArcHeight(105);
        centerLane.setFill(Color.TRANSPARENT);
        centerLane.setStroke(Color.web("#ffd60a"));
        centerLane.setStrokeWidth(3.5);
        centerLane.getStrokeDashArray().addAll(22.0, 18.0);

        // Inner grass island + curbs
        Rectangle innerIsland = new Rectangle(Track.INNER_X, Track.INNER_Y, Track.INNER_W, Track.INNER_H);
        innerIsland.setArcWidth(Track.INNER_ARC);
        innerIsland.setArcHeight(Track.INNER_ARC);
        innerIsland.setFill(Color.web("#2d6a4f"));

        Rectangle innerCurbWhite = new Rectangle(Track.INNER_X, Track.INNER_Y, Track.INNER_W, Track.INNER_H);
        innerCurbWhite.setArcWidth(Track.INNER_ARC);
        innerCurbWhite.setArcHeight(Track.INNER_ARC);
        innerCurbWhite.setFill(Color.TRANSPARENT);
        innerCurbWhite.setStroke(Color.WHITE);
        innerCurbWhite.setStrokeWidth(7);

        Rectangle innerCurbRed = new Rectangle(Track.INNER_X, Track.INNER_Y, Track.INNER_W, Track.INNER_H);
        innerCurbRed.setArcWidth(Track.INNER_ARC);
        innerCurbRed.setArcHeight(Track.INNER_ARC);
        innerCurbRed.setFill(Color.TRANSPARENT);
        innerCurbRed.setStroke(Color.web("#e63946"));
        innerCurbRed.setStrokeWidth(7);
        innerCurbRed.getStrokeDashArray().addAll(16.0, 16.0);

        // Solid inner wall barrier
        Hitbox barrier = raceManager.getTrack().getInnerBarrier();
        Rectangle innerWall = new Rectangle(barrier.getX(), barrier.getY(), barrier.getWidth(), barrier.getHeight());
        innerWall.setArcWidth(28);
        innerWall.setArcHeight(28);
        innerWall.setFill(Color.web("#8d99ae"));
        innerWall.setStroke(Color.web("#e63946"));
        innerWall.setStrokeWidth(4);
        innerWall.setEffect(new DropShadow(10, Color.rgb(0, 0, 0, 0.35)));

        pane.getChildren().addAll(roadOuter, outerCurbWhite, outerCurbRed, centerLane,
                innerIsland, innerCurbWhite, innerCurbRed, innerWall);

        // 3. Trees around the track & inside the center island
        double[][] treeCoords = {
                {35, 240}, {35, 380},
                {1065, 240}, {1065, 380},
                {240, 24}, {550, 24}, {860, 24},
                {240, 616}, {860, 616},
                {360, 320}, {550, 320}, {740, 320}
        };
        for (double[] pos : treeCoords) {
            pane.getChildren().add(createTree(pos[0], pos[1]));
        }

        // 4. Corner chevron turn signs
        pane.getChildren().addAll(
                createChevronSign(1045, 520, -45),
                createChevronSign(1045, 115, -135),
                createChevronSign(55, 115, 135),
                createChevronSign(55, 520, 45)
        );

        // 5. Start / Finish Line
        Hitbox finish = raceManager.getTrack().getFinishLine();
        for (int row = 0; row < 12; row++) {
            double cellH = finish.getHeight() / 12.0;
            for (int col = 0; col < 2; col++) {
                Rectangle sq = new Rectangle(
                        finish.getX() + col * (finish.getWidth() / 2.0),
                        finish.getY() + row * cellH,
                        finish.getWidth() / 2.0,
                        cellH
                );
                sq.setFill((row + col) % 2 == 0 ? Color.WHITE : Color.web("#111111"));
                pane.getChildren().add(sq);
            }
        }

        // 6. Checkpoints (hidden unless Show Checkpoints is checked)
        for (Checkpoint cp : raceManager.getTrack().getCheckpoints()) {
            Hitbox hb = cp.getHitbox();
            Rectangle r = new Rectangle(hb.getX(), hb.getY(), hb.getWidth(), hb.getHeight());
            r.setFill(Color.color(0, 1, 1, 0.25));
            r.setStroke(Color.CYAN);
            r.setVisible(false);
            checkpointDebugRects.add(r);
            pane.getChildren().add(r);
        }

        // 7. Track Objects (Obstacles, Boosts, Oil Spills)
        for (TrackObject obj : raceManager.getTrack().getTrackObjects()) {
            pane.getChildren().add(createTrackObjectNode(obj));
        }

        // 8. Particle layer (exhaust smoke & boost flames)
        particleLayer = new Pane();
        particleLayer.setMouseTransparent(true);
        pane.getChildren().add(particleLayer);

        // 9. Vehicles
        p1BrakeLights = new Rectangle();
        p2BrakeLights = new Rectangle();
        p1Node = createVehicleNode(raceManager.getPlayer1(), Color.web("#f5cb00"), Color.web("#b58900"), p1BrakeLights);
        p2Node = createVehicleNode(raceManager.getPlayer2(), Color.web("#e836e8"), Color.web("#8f008f"), p2BrakeLights);
        pane.getChildren().addAll(p1Node, p2Node);

        syncNodes();
        return pane;
    }

    private Group createTree(double x, double y) {
        Group tree = new Group();
        Circle shadow = new Circle(4, 5, 19, Color.rgb(0, 0, 0, 0.25));
        tree.getChildren().add(shadow);

        for (int i = 0; i < 6; i++) {
            Ellipse leaf = new Ellipse(11, 0, 12, 4.5);
            leaf.setFill(i % 2 == 0 ? Color.web("#55a630") : Color.web("#80b918"));
            leaf.setRotate(i * 60);
            tree.getChildren().add(leaf);
        }
        Circle trunkTop = new Circle(0, 0, 5, Color.web("#7f4f24"));
        tree.getChildren().add(trunkTop);
        tree.setTranslateX(x);
        tree.setTranslateY(y);
        return tree;
    }

    private Group createChevronSign(double x, double y, double angleDeg) {
        Group g = new Group();
        Rectangle bg = new Rectangle(-12, -12, 24, 24);
        bg.setArcWidth(5);
        bg.setArcHeight(5);
        bg.setFill(Color.web("#212529"));
        bg.setStroke(Color.web("#ffd60a"));
        bg.setStrokeWidth(2);

        Polygon chev = new Polygon(-5, -7, 6, 0, -5, 7, -1, 0);
        chev.setFill(Color.web("#ffd60a"));

        g.getChildren().addAll(bg, chev);
        g.setTranslateX(x);
        g.setTranslateY(y);
        g.setRotate(angleDeg);
        return g;
    }

    private Node createTrackObjectNode(TrackObject obj) {
        if (obj instanceof Boost) {
            Group g = new Group();
            Rectangle pad = new Rectangle(obj.getX(), obj.getY(), obj.getWidth(), obj.getHeight());
            pad.setArcWidth(10);
            pad.setArcHeight(10);
            pad.setFill(Color.web("#00f5d4"));
            pad.setStroke(Color.WHITE);
            pad.setStrokeWidth(2);

            double midY = obj.getY() + obj.getHeight() / 2.0;
            Polygon arrow1 = new Polygon(
                    obj.getX() + 8, obj.getY() + 7,
                    obj.getX() + 22, midY,
                    obj.getX() + 8, obj.getY() + obj.getHeight() - 7
            );
            Polygon arrow2 = new Polygon(
                    obj.getX() + 22, obj.getY() + 7,
                    obj.getX() + obj.getWidth() - 7, midY,
                    obj.getX() + 22, obj.getY() + obj.getHeight() - 7
            );
            arrow1.setFill(Color.web("#03045e"));
            arrow2.setFill(Color.web("#ffd60a"));
            g.getChildren().addAll(pad, arrow1, arrow2);
            return g;
        } else if (obj instanceof OilSpill) {
            Group g = new Group();
            double cx = obj.getX() + obj.getWidth() / 2;
            double cy = obj.getY() + obj.getHeight() / 2;
            Ellipse main = new Ellipse(cx, cy, obj.getWidth() / 2, obj.getHeight() / 2);
            main.setFill(Color.web("#141414"));
            main.setStroke(Color.web("#4cc9f0"));
            main.setStrokeWidth(1.5);
            Ellipse sheen = new Ellipse(cx - 5, cy - 3, obj.getWidth() / 4, obj.getHeight() / 5);
            sheen.setFill(Color.rgb(180, 100, 255, 0.35));
            g.getChildren().addAll(main, sheen);
            return g;
        } else {
            double cx = obj.getX() + obj.getWidth() / 2;
            double cy = obj.getY() + obj.getHeight() / 2;
            double r = obj.getWidth() / 2;
            Obstacle obstacle = (obj instanceof Obstacle) ? (Obstacle) obj : null;
            Obstacle.ObstacleType type = (obstacle != null) ? obstacle.getType() : Obstacle.ObstacleType.BARREL;

            Group g = new Group();
            if (type == Obstacle.ObstacleType.CONE) {
                Circle base = new Circle(cx, cy, r, Color.web("#ff6d00"));
                base.setStroke(Color.WHITE);
                base.setStrokeWidth(2);
                Circle stripe = new Circle(cx, cy, r * 0.65, Color.WHITE);
                Circle tip = new Circle(cx, cy, r * 0.35, Color.web("#ff8500"));
                g.getChildren().addAll(base, stripe, tip);
            } else if (type == Obstacle.ObstacleType.ROCK) {
                Polygon rock = new Polygon(
                        cx - r * 0.9, cy - r * 0.2,
                        cx - r * 0.3, cy - r * 0.9,
                        cx + r * 0.6, cy - r * 0.7,
                        cx + r * 0.95, cy + r * 0.1,
                        cx + r * 0.4, cy + r * 0.85,
                        cx - r * 0.6, cy + r * 0.7
                );
                rock.setFill(Color.web("#6c757d"));
                rock.setStroke(Color.web("#343a40"));
                rock.setStrokeWidth(2.5);
                Polygon facet = new Polygon(
                        cx - r * 0.3, cy - r * 0.6,
                        cx + r * 0.4, cy - r * 0.45,
                        cx + r * 0.1, cy + r * 0.15,
                        cx - r * 0.5, cy - r * 0.05
                );
                facet.setFill(Color.web("#adb5bd"));
                g.getChildren().addAll(rock, facet);
            } else {
                Circle barrel = new Circle(cx, cy, r, Color.web("#d62828"));
                barrel.setStroke(Color.web("#ffd60a"));
                barrel.setStrokeWidth(3);
                Circle innerRing = new Circle(cx, cy, r * 0.5, Color.TRANSPARENT);
                innerRing.setStroke(Color.web("#800f2f"));
                innerRing.setStrokeWidth(2);
                g.getChildren().addAll(barrel, innerRing);
            }
            g.setEffect(new DropShadow(5, Color.rgb(0, 0, 0, 0.45)));
            if (obstacle != null) {
                obstacleNodes.put(obstacle, g);
            }
            return g;
        }
    }

    private Group createVehicleNode(Vehicle v, Color primary, Color darkAccent, Rectangle brakeLightsOut) {
        Group g = new Group();
        double w = (v instanceof Truck) ? 44 : (v instanceof Bike ? 32 : 42);
        double h = (v instanceof Truck) ? 24 : (v instanceof Bike ? 14 : 22);

        if (!(v instanceof Bike)) {
            for (double wx : new double[]{-w * 0.32, w * 0.22}) {
                for (double wy : new double[]{-h / 2 - 2, h / 2 - 2}) {
                    Rectangle wheel = new Rectangle(wx, wy, 9, 4);
                    wheel.setArcWidth(2);
                    wheel.setArcHeight(2);
                    wheel.setFill(Color.web("#111111"));
                    g.getChildren().add(wheel);
                }
            }
        }

        Rectangle body = new Rectangle(-w / 2, -h / 2, w, h);
        body.setArcWidth(v instanceof Bike ? 12 : 9);
        body.setArcHeight(v instanceof Bike ? 12 : 9);
        body.setFill(primary);
        body.setStroke(Color.WHITE);
        body.setStrokeWidth(1.6);
        body.setEffect(new DropShadow(7, Color.rgb(0, 0, 0, 0.55)));
        g.getChildren().add(body);

        Rectangle stripe = new Rectangle(-w / 2 + 4, -3, w - 8, 6);
        stripe.setFill(darkAccent);
        g.getChildren().add(stripe);

        Rectangle windshield = new Rectangle(w * 0.08, -h / 2 + 4, w * 0.24, h - 8);
        windshield.setArcWidth(4);
        windshield.setArcHeight(4);
        windshield.setFill(Color.web("#212529"));
        g.getChildren().add(windshield);

        if (v instanceof SportsCar) {
            Rectangle spoiler = new Rectangle(-w / 2 - 1, -h / 2 + 1, 5, h - 2);
            spoiler.setArcWidth(2);
            spoiler.setArcHeight(2);
            spoiler.setFill(Color.web("#1b1b1b"));
            g.getChildren().add(spoiler);
        }

        Rectangle hl1 = new Rectangle(w / 2 - 3, -h / 2 + 3, 3, 4);
        Rectangle hl2 = new Rectangle(w / 2 - 3, h / 2 - 7, 3, 4);
        hl1.setFill(Color.web("#fff3b0"));
        hl2.setFill(Color.web("#fff3b0"));
        g.getChildren().addAll(hl1, hl2);

        brakeLightsOut.setX(-w / 2);
        brakeLightsOut.setY(-h / 2 + 3);
        brakeLightsOut.setWidth(3);
        brakeLightsOut.setHeight(h - 6);
        brakeLightsOut.setFill(Color.web("#590d22"));
        g.getChildren().add(brakeLightsOut);

        return g;
    }

    private VBox createWinnerOverlay() {
        VBox box = new VBox(16);
        box.setMaxSize(420, 240);
        box.setAlignment(Pos.CENTER);
        box.setPadding(new Insets(25));
        box.setStyle(
                "-fx-background-color: rgba(15, 23, 42, 0.94); " +
                        "-fx-border-color: #ffd60a; -fx-border-width: 3; " +
                        "-fx-background-radius: 14; -fx-border-radius: 14;"
        );

        Label title = new Label("RACE FINISHED!");
        title.setFont(Font.font("System", FontWeight.EXTRA_BOLD, 28));
        title.setTextFill(Color.web("#ffd60a"));

        winnerTextLabel = new Label();
        winnerTextLabel.setFont(Font.font("System", FontWeight.BOLD, 20));
        winnerTextLabel.setTextFill(Color.WHITE);

        winnerTimeLabel = new Label();
        winnerTimeLabel.setFont(Font.font("System", 16));
        winnerTimeLabel.setTextFill(Color.LIGHTGRAY);

        Button restartBtn = new Button("Restart");
        restartBtn.setStyle("-fx-background-color: #2ecc71; -fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 14px;");
        restartBtn.setPrefWidth(130);
        restartBtn.setOnAction(e -> {
            stopLoop();
            navigator.onRestart();
        });

        Button menuBtn = new Button("Back to Menu");
        menuBtn.setStyle("-fx-background-color: #3498db; -fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 14px;");
        menuBtn.setPrefWidth(130);
        menuBtn.setOnAction(e -> {
            stopLoop();
            navigator.onBackToMenu();
        });

        HBox buttons = new HBox(18, restartBtn, menuBtn);
        buttons.setAlignment(Pos.CENTER);

        box.getChildren().addAll(title, winnerTextLabel, winnerTimeLabel, buttons);
        return box;
    }

    private void startLoop() {
        gameLoop = new AnimationTimer() {
            private long lastNano = 0;

            @Override
            public void handle(long now) {
                if (lastNano == 0) {
                    lastNano = now;
                    return;
                }
                double dt = Math.min(0.05, (now - lastNano) / 1_000_000_000.0);
                lastNano = now;

                boolean p1Accel = pressedKeys.contains(KeyCode.W);
                boolean p1Brake = pressedKeys.contains(KeyCode.S);
                boolean p1Left  = pressedKeys.contains(KeyCode.A);
                boolean p1Right = pressedKeys.contains(KeyCode.D);

                boolean p2Accel = pressedKeys.contains(KeyCode.UP);
                boolean p2Brake = pressedKeys.contains(KeyCode.DOWN);
                boolean p2Left  = pressedKeys.contains(KeyCode.LEFT);
                boolean p2Right = pressedKeys.contains(KeyCode.RIGHT);

                raceManager.update(dt,
                        p1Accel, p1Brake, p1Left, p1Right,
                        p2Accel, p2Brake, p2Left, p2Right);

                p1BrakeLights.setFill(p1Brake ? Color.web("#ff002b") : Color.web("#590d22"));
                p2BrakeLights.setFill(p2Brake ? Color.web("#ff002b") : Color.web("#590d22"));

                updateParticles(dt);

                syncNodes();
                updateHud();
            }
        };
        gameLoop.start();
    }

    private void updateParticles(double dt) {
        particleSpawnAccum += dt;
        if (raceManager.isRaceStarted() && !raceManager.isRaceFinished() && particleSpawnAccum >= 0.04) {
            particleSpawnAccum = 0;
            spawnVehicleParticles(raceManager.getPlayer1());
            spawnVehicleParticles(raceManager.getPlayer2());
        }

        Iterator<SmokeParticle> it = particles.iterator();
        while (it.hasNext()) {
            SmokeParticle p = it.next();
            p.life -= dt;
            if (p.life <= 0) {
                particleLayer.getChildren().remove(p.node);
                it.remove();
            } else {
                p.node.setCenterX(p.node.getCenterX() + p.vx * dt);
                p.node.setCenterY(p.node.getCenterY() + p.vy * dt);
                p.node.setRadius(p.node.getRadius() + 12 * dt);
                p.node.setOpacity(p.life / p.maxLife * 0.75);
            }
        }
    }

    private void spawnVehicleParticles(Vehicle v) {
        if (Math.abs(v.getSpeed()) < 50) return;

        double backRad = Math.toRadians(v.getHeading() + 180);
        double ex = v.getX() + Math.cos(backRad) * 20 + (random.nextDouble() - 0.5) * 6;
        double ey = v.getY() + Math.sin(backRad) * 20 + (random.nextDouble() - 0.5) * 6;

        Color c = v.isBoosted()
                ? Color.web("#00f5d4")
                : (v.isOffTrack() ? Color.web("#95d5b2") : Color.rgb(240, 248, 255));
        double radius = v.isBoosted() ? 5.0 : 3.8;

        SmokeParticle sp = new SmokeParticle(
                ex, ey,
                Math.cos(backRad) * 30 + (random.nextDouble() - 0.5) * 20,
                Math.sin(backRad) * 30 + (random.nextDouble() - 0.5) * 20,
                radius, c, 0.45
        );
        particles.add(sp);
        particleLayer.getChildren().add(sp.node);
    }

    public void stopLoop() {
        if (gameLoop != null) {
            gameLoop.stop();
        }
    }

    private void syncNodes() {
        Vehicle p1 = raceManager.getPlayer1();
        p1Node.setTranslateX(p1.getX());
        p1Node.setTranslateY(p1.getY());
        p1Node.setRotate(p1.getHeading());

        Vehicle p2 = raceManager.getPlayer2();
        p2Node.setTranslateX(p2.getX());
        p2Node.setTranslateY(p2.getY());
        p2Node.setRotate(p2.getHeading());

        for (Map.Entry<Obstacle, Node> entry : obstacleNodes.entrySet()) {
            boolean hit = entry.getKey().isRecentlyHit();
            Node node = entry.getValue();
            node.setScaleX(hit ? 1.15 : 1.0);
            node.setScaleY(hit ? 1.15 : 1.0);
            node.setOpacity(hit ? 0.75 : 1.0);
        }
    }

    private void updateHud() {
        Vehicle p1 = raceManager.getPlayer1();
        Vehicle p2 = raceManager.getPlayer2();

        p1LapLabel.setText("Lap " + p1.getCurrentLap() + "/" + raceManager.getTotalLaps());
        p1SpeedLabel.setText(String.format("Speed: %d", (int) Math.abs(p1.getSpeed())));
        p1SpeedBar.setProgress(Math.min(1.0, Math.abs(p1.getSpeed()) / (p1.getMaxSpeed() * 1.45)));

        p2LapLabel.setText("Lap " + p2.getCurrentLap() + "/" + raceManager.getTotalLaps());
        p2SpeedLabel.setText(String.format("Speed: %d", (int) Math.abs(p2.getSpeed())));
        p2SpeedBar.setProgress(Math.min(1.0, Math.abs(p2.getSpeed()) / (p2.getMaxSpeed() * 1.45)));

        double elapsed = raceManager.getRaceElapsedSeconds();
        int mins = (int) (elapsed / 60);
        double secs = elapsed % 60;
        timerLabel.setText(String.format("%02d:%05.2f", mins, secs));

        if (!raceManager.isRaceStarted()) {
            countdownLabel.setVisible(true);
            countdownLabel.setText(raceManager.getCountdownText());
        } else {
            countdownLabel.setVisible(false);
        }

        if (raceManager.isRaceFinished() && !winnerOverlay.isVisible()) {
            winnerTextLabel.setText("Winner: " + raceManager.getWinnerName());
            winnerTimeLabel.setText(String.format("Total Race Time: %02d:%05.2f", mins, secs));
            winnerOverlay.setVisible(true);
        }
    }
}
