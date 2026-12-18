package com.racing.model;

public class RaceManager {
    private final Track track;
    private final Vehicle player1;
    private final Vehicle player2;
    private final int totalLaps;

    private double countdownRemaining = 3.5;
    private boolean raceStarted = false;
    private boolean raceFinished = false;
    private double raceElapsedSeconds = 0;
    private String winnerName = null;

    public RaceManager(Track track, Vehicle player1, Vehicle player2, int totalLaps) {
        this.track = track;
        this.player1 = player1;
        this.player2 = player2;
        this.totalLaps = totalLaps;
        resetRace();
    }

    public void resetRace() {
        player1.resetPosition(track.getP1StartX(), track.getP1StartY(), 0);
        player2.resetPosition(track.getP2StartX(), track.getP2StartY(), 0);
        for (TrackObject obj : track.getTrackObjects()) {
            obj.reset();
        }
        countdownRemaining = 3.5;
        raceStarted = false;
        raceFinished = false;
        raceElapsedSeconds = 0;
        winnerName = null;
    }

    public void update(double dt,
                       boolean p1Accel, boolean p1Brake, boolean p1Left, boolean p1Right,
                       boolean p2Accel, boolean p2Brake, boolean p2Left, boolean p2Right) {
        if (raceFinished) return;

        if (!raceStarted) {
            countdownRemaining -= dt;
            if (countdownRemaining <= 0) {
                raceStarted = true;
            }
            return;
        }

        raceElapsedSeconds += dt;

        for (TrackObject obj : track.getTrackObjects()) {
            obj.update(dt);
        }

        updatePlayer(player1, "Player 1", dt, p1Accel, p1Brake, p1Left, p1Right);
        if (!raceFinished) {
            updatePlayer(player2, "Player 2", dt, p2Accel, p2Brake, p2Left, p2Right);
        }
    }

    private void updatePlayer(Vehicle v, String playerLabel, double dt,
                              boolean accel, boolean brake, boolean left, boolean right) {
        v.update(dt, accel, brake, left, right);
        track.constrainVehicle(v);

        Hitbox vehicleBox = v.getHitbox();

        v.beginObstacleCheck();
        for (TrackObject obj : track.getTrackObjects()) {
            if (vehicleBox.intersects(obj.getHitbox())) {
                obj.applyEffect(v);
            }
        }
        v.endObstacleCheck();

        int nextIdx = v.getCurrentCheckpointIndex();
        int totalCheckpoints = track.getCheckpoints().size();

        if (nextIdx < totalCheckpoints) {
            Checkpoint nextCp = track.getCheckpoints().get(nextIdx);
            if (vehicleBox.intersects(nextCp.getHitbox())) {
                v.setCurrentCheckpointIndex(nextIdx + 1);
            }
        } else {
            if (vehicleBox.intersects(track.getFinishLine())) {
                if (v.getCurrentLap() >= totalLaps) {
                    v.markFinished(raceElapsedSeconds);
                    raceFinished = true;
                    winnerName = playerLabel + " (" + v.getName() + ")";
                } else {
                    v.incrementLap();
                    v.setCurrentCheckpointIndex(0);
                }
            }
        }
    }

    public String getCountdownText() {
        if (raceStarted) return "";
        if (countdownRemaining > 2.5) return "3";
        if (countdownRemaining > 1.5) return "2";
        if (countdownRemaining > 0.5) return "1";
        return "GO!";
    }

    public Track getTrack() { return track; }
    public Vehicle getPlayer1() { return player1; }
    public Vehicle getPlayer2() { return player2; }
    public int getTotalLaps() { return totalLaps; }
    public boolean isRaceStarted() { return raceStarted; }
    public boolean isRaceFinished() { return raceFinished; }
    public double getRaceElapsedSeconds() { return raceElapsedSeconds; }
    public String getWinnerName() { return winnerName; }
}