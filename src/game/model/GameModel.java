package game.model;

import javafx.application.Platform;
import javafx.beans.property.*;
import java.util.Random;
import java.util.Timer;
import java.util.TimerTask;

public class GameModel {

    private IntegerProperty score = new SimpleIntegerProperty(0);
    private BooleanProperty gameActive = new SimpleBooleanProperty(true);

    private DoubleProperty ballX = new SimpleDoubleProperty();
    private DoubleProperty ballY = new SimpleDoubleProperty();

    private Timer timer;
    private Random random = new Random();

    private double paneWidth;
    private double paneHeight;
    private double radius = 30;

    private double dx = 3;
    private double dy = 3;

    public GameModel() {
        timer = new Timer(true);

        timer.schedule(new TimerTask() {
            @Override
            public void run() {
                if (gameActive.get()) {
                    Platform.runLater(() -> moveRandomly());
                }
            }
        }, 0, 50);

        score.addListener((obs, oldVal, newVal) -> updateDifficulty());
    }

    public void setPaneSize(double width, double height) {
        this.paneWidth = width;
        this.paneHeight = height;
    }

    private void moveRandomly() {
        if (paneWidth == 0 || paneHeight == 0) return;

        double newX = ballX.get() + dx;
        double newY = ballY.get() + dy;

        if (newX < radius) {
            newX = radius;
            dx = Math.abs(dx);
        } else if (newX > paneWidth - radius) {
            newX = paneWidth - radius;
            dx = -Math.abs(dx);
        }

        if (newY < radius) {
            newY = radius;
            dy = Math.abs(dy);
        } else if (newY > paneHeight - radius) {
            newY = paneHeight - radius;
            dy = -Math.abs(dy);
        }

        ballX.set(newX);
        ballY.set(newY);
    }

    private void updateDifficulty() {
        int s = score.get();
        if (s < 10) {         // EASY
            dx = dy = 3;
        } else if (s < 20) {  // MEDIUM
            dx = dy = 6;
        } else {              // HARD
            dx = dy = 10;
        }
    }

    public IntegerProperty scoreProperty() { return score; }
    public BooleanProperty gameActiveProperty() { return gameActive; }
    public DoubleProperty ballXProperty() { return ballX; }
    public DoubleProperty ballYProperty() { return ballY; }

    public void addScore() { score.set(score.get() + 1); }
    public void togglePause() { gameActive.set(!gameActive.get()); }
}