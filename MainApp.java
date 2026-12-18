package com.racing;

import com.racing.model.*;
import com.racing.view.RaceView;
import com.racing.view.SelectionView;
import javafx.application.Application;
import javafx.stage.Stage;

public class MainApp extends Application {

    private Stage primaryStage;
    private Vehicle lastP1Choice;
    private Vehicle lastP2Choice;
    private int lastLaps = 3;

    @Override
    public void start(Stage stage) {
        this.primaryStage = stage;
        stage.setTitle("2D Top-Down Racing Game");
        stage.setResizable(false);
        showSelectionScene();
        stage.show();
    }

    private void showSelectionScene() {
        SelectionView selectionView = new SelectionView();
        primaryStage.setScene(selectionView.createScene(this::startRace));
    }

    private void startRace(Vehicle p1, Vehicle p2, int laps) {
        this.lastP1Choice = p1;
        this.lastP2Choice = p2;
        this.lastLaps = laps;

        Track track = new Track();
        RaceManager manager = new RaceManager(track, cloneVehicle(p1), cloneVehicle(p2), laps);

        RaceView raceView = new RaceView(manager, new RaceView.MenuNavigator() {
            @Override
            public void onBackToMenu() {
                showSelectionScene();
            }

            @Override
            public void onRestart() {
                startRace(lastP1Choice, lastP2Choice, lastLaps);
            }
        });

        primaryStage.setScene(raceView.createScene());
    }

    private Vehicle cloneVehicle(Vehicle v) {
        if (v instanceof SportsCar) return new SportsCar();
        if (v instanceof Truck) return new Truck();
        return new Bike();
    }

    public static void main(String[] args) {
        launch(args);
    }
}