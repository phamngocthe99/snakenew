package com.gamehub.snakegame;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class Snakegame extends Application {
    private SnakeController controller;

    public Node createGameView(int userId) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/gamehub/snakegame/snakegame.fxml"));
            Parent root = loader.load();
            controller = loader.getController();
            controller.setCurrentUserId(userId);
            return root;
        } catch (IOException e) {
            throw new RuntimeException("Không thể tải giao diện snakegame.fxml", e);
        }
    }

    public void stopGame() {
        if (controller != null) {
            controller.stopGame();
        }
    }

    @Override
    public void start(Stage stage) {
        Parent root = (Parent) createGameView(1);
        Scene scene = new Scene(root);
        stage.setTitle("Game Rắn Săn Mồi - JavaFX & Scene Builder");
        stage.setScene(scene);
        stage.setResizable(false);
        root.applyCss();
        root.layout();
        stage.sizeToScene();
        stage.setOnCloseRequest(e -> stopGame());
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}