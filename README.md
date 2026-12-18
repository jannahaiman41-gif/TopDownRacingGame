# TopDownRacingGame

A 2D two-player top-down racing game built with **Java OOP** principles, **JavaFX**, and **Maven**, structured with a clean separation between core entry points, domain models, and UI views.

## Project Overview
Two players choose their vehicles and the number of laps, then race simultaneously on a closed track. Players must pass checkpoints in order, avoid obstacles, hit oil spills (bonus), and collect speed boosts to finish the required laps first.

## Project Structure

```text
TopDownRacingGame/
├── pom.xml
├── .gitignore
├── README.md
└── src/
    └── main/
        └── java/
            └── com/
                └── racing/
                    ├── Launcher.java
                    ├── MainApp.java
                    ├── model/
                    │   ├── Vehicle.java
                    │   ├── SportsCar.java
                    │   ├── Truck.java
                    │   ├── Bike.java
                    │   ├── Track.java
                    │   ├── TrackObject.java
                    │   ├── Obstacle.java
                    │   ├── OilSpill.java
                    │   ├── Boost.java
                    │   ├── Checkpoint.java
                    │   ├── Hitbox.java
                    │   └── RaceManager.java
                    └── view/
                        ├── RaceView.java
                        └── SelectionView.java
```

## Features
- **Vehicle Selection Screen:** Pick vehicles for both players, choose the number of laps, and view vehicle stats (speed, acceleration, handling).
- **Multiple Vehicles (Inheritance & Abstraction):** `SportsCar`, `Truck`, and `Bike` extend the abstract `Vehicle` class with distinct stats and collision behaviors.
- **Interactive Track Elements (Polymorphism):** `Obstacle`, `OilSpill`, and `Boost` extend `TrackObject` and apply their effects dynamically.
- **Ordered Checkpoints & Lap Counting:** Ensures laps only count when checkpoints are passed in sequence before crossing the finish line.
- **Real-Time 2-Player Controls:** Simultaneous movement support (e.g., `WASD` for Player 1 and Arrow Keys for Player 2).
- **HUD & Race Management:** Live display of lap count, selected vehicle, speed, race timer, and a winner screen with restart/menu options.

## How to Run
1. Clone the repository:
   ```bash
   git clone https://github.com/jannahaiman41-gif/TopDownRacingGame.git
   ```
2. Open the project in **IntelliJ IDEA** (or any Java IDE with Maven support).
3. Wait for Maven to download dependencies from `pom.xml`.
4. Run `Launcher.java` located at `src/main/java/com/racing/Launcher.java`.

## Team Members & Contributions

| Member | Role | Uploaded Files |
| :--- | :--- | :--- |
| **Jannah** (`jannahaiman41-gif`) | Setup, Entry Points & UI Views | `Launcher.java`, `MainApp.java`, `pom.xml`, `.gitignore`, `RaceView.java`, `SelectionView.java` |
| **Yassmen** | Core Vehicle & Sports Car | `Vehicle.java`, `SportsCar.java` |
| **Shrouk** | Heavy & Two-Wheeled Vehicles | `Truck.java`, `Bike.java` |
| **Basmala** | Track & Base Objects | `Track.java`, `TrackObject.java` |
| **Habiba** | Hazards & Boosts | `Obstacle.java`, `OilSpill.java`, `Boost.java` |
| **Maya** | Race Logic & Collision | `RaceManager.java`, `Checkpoint.java`, `Hitbox.java` |