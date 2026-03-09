package game.controller;

import game.model.GameModel;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;

import java.util.Random;

public class GameController {

    @FXML
    private Pane gamePane;

    @FXML
    private Circle ball;

    @FXML
    private Label scoreLabel;

    @FXML
    private Label statusLabel;

    private GameModel model = new GameModel();
    private Random random = new Random();
    private double radius = 30;

    public void initialize() {

        ball.centerXProperty().bind(model.ballXProperty());
        ball.centerYProperty().bind(model.ballYProperty());

        scoreLabel.textProperty().bind(
                model.scoreProperty().asString("Счет: %d")
        );

        statusLabel.textProperty().bind(
                model.gameActiveProperty().map(active -> active ? "Игра активна" : "Пауза")
        );

        Platform.runLater(() -> {
            model.setPaneSize(gamePane.getWidth(), gamePane.getHeight());
            model.ballXProperty().set(gamePane.getWidth() / 2);
            model.ballYProperty().set(gamePane.getHeight() / 2);
        });

        gamePane.widthProperty().addListener((obs, oldVal, newVal) -> {
            model.setPaneSize(newVal.doubleValue(), gamePane.getHeight());
            correctBallPosition();
        });

        gamePane.heightProperty().addListener((obs, oldVal, newVal) -> {
            model.setPaneSize(gamePane.getWidth(), newVal.doubleValue());
            correctBallPosition();
        });
    }

    @FXML
    private void handleMouseClick(MouseEvent event) {
        // проверка паузы
        if (!model.gameActiveProperty().get()) return;

        double dx = event.getX() - ball.getCenterX();
        double dy = event.getY() - ball.getCenterY();
        double distance = Math.sqrt(dx * dx + dy * dy);

        if (distance <= ball.getRadius()) {
            model.addScore();
            ball.setFill(
                    Color.rgb(random.nextInt(256),
                            random.nextInt(256),
                            random.nextInt(256))
            );
        }
    }

    @FXML
    private void handleMouseMove(MouseEvent event) {
        if (!model.gameActiveProperty().get()) return;

        double dx = ball.getCenterX() - event.getX();
        double dy = ball.getCenterY() - event.getY();

        if (Math.sqrt(dx * dx + dy * dy) < 100) {
            model.ballXProperty().set(ball.getCenterX() + dx * 0.2);
            model.ballYProperty().set(ball.getCenterY() + dy * 0.2);
        }
    }

    @FXML
    private void handleDoubleClick(MouseEvent event) {
        if (event.getClickCount() == 2) {
            model.togglePause();
        }
    }

    private void correctBallPosition() {
        double x = model.ballXProperty().get();
        double y = model.ballYProperty().get();

        if (x < radius) x = radius;
        else if (x > gamePane.getWidth() - radius) x = gamePane.getWidth() - radius;

        if (y < radius) y = radius;
        else if (y > gamePane.getHeight() - radius) y = gamePane.getHeight() - radius;

        model.ballXProperty().set(x);
        model.ballYProperty().set(y);
    }
}