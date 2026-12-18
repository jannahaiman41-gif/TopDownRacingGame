package com.racing.view;

import com.racing.model.*;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import java.util.function.Supplier;

public class SelectionView {

    public interface RaceStartHandler {
        void onStartRace(Vehicle p1, Vehicle p2, int laps);
    }

    private static class VehicleOption {
        final String label;
        final Supplier<Vehicle> factory;

        VehicleOption(String label, Supplier<Vehicle> factory) {
            this.label = label;
            this.factory = factory;
        }

        @Override
        public String toString() { return label; }
    }

    public Scene createScene(RaceStartHandler startHandler) {
        VBox root = new VBox(22);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(30));
        root.setStyle("-fx-background-color: linear-gradient(to bottom, #16213e, #0f3460);");

        Label title = new Label("TOP-DOWN RACING");
        title.setFont(Font.font("System", FontWeight.EXTRA_BOLD, 38));
        title.setTextFill(Color.web("#f8b400"));

        Label subtitle = new Label("Choose your vehicles and race settings");
        subtitle.setFont(Font.font("System", 16));
        subtitle.setTextFill(Color.LIGHTGRAY);

        ComboBox<VehicleOption> p1Box = createVehicleComboBox();
        ComboBox<VehicleOption> p2Box = createVehicleComboBox();
        p1Box.getSelectionModel().select(0);
        p2Box.getSelectionModel().select(2);

        VBox p1Card = createPlayerCard("PLAYER 1 (WASD)", "#3498db", p1Box);
        VBox p2Card = createPlayerCard("PLAYER 2 (ARROWS)", "#e74c3c", p2Box);

        HBox cardsRow = new HBox(35, p1Card, p2Card);
        cardsRow.setAlignment(Pos.CENTER);

        HBox lapRow = new HBox(12);
        lapRow.setAlignment(Pos.CENTER);
        Label lapLabel = new Label("Number of Laps:");
        lapLabel.setFont(Font.font("System", FontWeight.BOLD, 16));
        lapLabel.setTextFill(Color.WHITE);

        ComboBox<Integer> lapCombo = new ComboBox<>();
        lapCombo.getItems().addAll(1, 3, 5);
        lapCombo.setValue(3);
        lapCombo.setStyle("-fx-font-size: 14px;");
        lapRow.getChildren().addAll(lapLabel, lapCombo);

        Button startBtn = new Button("START RACE");
        startBtn.setPrefSize(220, 48);
        startBtn.setStyle(
                "-fx-background-color: #2ecc71; -fx-text-fill: white; " +
                        "-fx-font-size: 18px; -fx-font-weight: bold; -fx-background-radius: 8;"
        );
        startBtn.setOnAction(e -> {
            Vehicle v1 = p1Box.getValue().factory.get();
            Vehicle v2 = p2Box.getValue().factory.get();
            startHandler.onStartRace(v1, v2, lapCombo.getValue());
        });

        root.getChildren().addAll(title, subtitle, cardsRow, lapRow, startBtn);
        return new Scene(root, 1100, 740);
    }

    private ComboBox<VehicleOption> createVehicleComboBox() {
        ComboBox<VehicleOption> box = new ComboBox<>();
        box.getItems().addAll(
                new VehicleOption("Sports Car", SportsCar::new),
                new VehicleOption("Truck", Truck::new),
                new VehicleOption("Bike", Bike::new)
        );
        box.setPrefWidth(220);
        box.setStyle("-fx-font-size: 14px;");
        return box;
    }

    private VBox createPlayerCard(String titleText, String accentColor, ComboBox<VehicleOption> combo) {
        VBox card = new VBox(12);
        card.setPrefWidth(340);
        card.setPadding(new Insets(20));
        card.setAlignment(Pos.TOP_LEFT);
        card.setStyle(
                "-fx-background-color: rgba(255,255,255,0.08); " +
                        "-fx-border-color: " + accentColor + "; -fx-border-width: 2; " +
                        "-fx-background-radius: 10; -fx-border-radius: 10;"
        );

        Label header = new Label(titleText);
        header.setFont(Font.font("System", FontWeight.BOLD, 18));
        header.setTextFill(Color.web(accentColor));

        ProgressBar speedBar = new ProgressBar();
        ProgressBar accelBar = new ProgressBar();
        ProgressBar handlingBar = new ProgressBar();
        speedBar.setPrefWidth(200);
        accelBar.setPrefWidth(200);
        handlingBar.setPrefWidth(200);

        Label speedVal = new Label();
        Label accelVal = new Label();
        Label handlingVal = new Label();
        Label specialLabel = new Label();
        specialLabel.setWrapText(true);
        specialLabel.setTextFill(Color.web("#f8b400"));

        Runnable refreshStats = () -> {
            Vehicle sample = combo.getValue().factory.get();
            speedBar.setProgress(sample.getMaxSpeed() / 360.0);
            accelBar.setProgress(sample.getAcceleration() / 280.0);
            handlingBar.setProgress(sample.getHandling() / 250.0);

            speedVal.setText("Top Speed: " + (int) sample.getMaxSpeed());
            accelVal.setText("Acceleration: " + (int) sample.getAcceleration());
            handlingVal.setText("Handling: " + (int) sample.getHandling());
            specialLabel.setText("Special: " + sample.getSpecialEffect());
        };

        for (Label l : new Label[]{speedVal, accelVal, handlingVal}) {
            l.setTextFill(Color.WHITE);
        }

        combo.setOnAction(e -> refreshStats.run());
        refreshStats.run();

        card.getChildren().addAll(
                header, combo,
                speedVal, speedBar,
                accelVal, accelBar,
                handlingVal, handlingBar,
                specialLabel
        );
        return card;
    }
}