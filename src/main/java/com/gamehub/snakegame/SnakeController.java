package com.gamehub.snakegame;

import javafx.animation.FadeTransition;
import javafx.animation.KeyFrame;
import javafx.animation.ParallelTransition;
import javafx.animation.Timeline;
import javafx.animation.TranslateTransition;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.RowConstraints;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;
import javafx.util.Duration;

import java.awt.Point;
import java.io.InputStream;
import java.util.List;

public class SnakeController {
    private static final String GAME_CODE = "SNAKE";
    private static final int TILE_SIZE = 20;

    @FXML private ComboBox<String> difficultyBox;
    @FXML private Button startBtn;
    @FXML private GridPane gameGrid;
    @FXML private ListView<String> leaderboardList;
    @FXML private Label scoreLabel;

    private final SnakeModel model = new SnakeModel();
    private Timeline timeline;
    private int currentUserId = 1;
    private int currentDelay = 115;
    private boolean isPlaying = false;

    private Image headImg;
    private Image bodyImg;
    private Image foodImg;

    @FXML
    public void initialize() {
        if (difficultyBox != null) {
            difficultyBox.getItems().addAll("Dễ", "Trung bình", "Khó");
            difficultyBox.setValue("Trung bình");
            difficultyBox.setFocusTraversable(false);
        }
        if (startBtn != null) {
            startBtn.setFocusTraversable(false);
            startBtn.setText("BẮT ĐẦU");
        }
        if (leaderboardList != null) {
            leaderboardList.setFocusTraversable(false);
        }

        loadImages();
        normalizeGridSize();
        setupKeyboardControls();
        updateScoreUI();

        hideLeaderboard();
        renderBoard();
        showBanner(
                "VÁN 1 — LƯỢT 1 / 5 (PLAYER 1)\nNhấn nút BẮT ĐẦU bên dưới để chơi",
                "#facc15"
        );
    }

    private void loadImages() {
        headImg = loadFirstAvailable(
                "/com/gamehub/snakegame/images/head.png",
                "/com/gamehub/snakegame/images/head.jpg",
                "/com/gamehub/snakegame/images/facesnake.png",
                "/com/gamehub/snakegame/images/facesnake.jpg"
        );
        bodyImg = loadFirstAvailable(
                "/com/gamehub/snakegame/images/thansnake.png",
                "/com/gamehub/snakegame/images/thansnake.jpg"
        );
        if (bodyImg == null) {
            bodyImg = headImg;
        }
        foodImg = loadFirstAvailable(
                "/com/gamehub/snakegame/images/eggsnake.png",
                "/com/gamehub/snakegame/images/eggsnake.jpg"
        );
    }

    private Image loadFirstAvailable(String... paths) {
        for (String path : paths) {
            InputStream is = getClass().getResourceAsStream(path);
            if (is != null) {
                return new Image(is);
            }
        }
        return null;
    }

    private void normalizeGridSize() {
        if (gameGrid == null) return;
        double totalWidth = SnakeModel.COLS * TILE_SIZE;
        double totalHeight = SnakeModel.ROWS * TILE_SIZE;
        double leftSidebarWidth = 195.0;

        gameGrid.setPrefSize(totalWidth, totalHeight);
        gameGrid.setMinSize(totalWidth, totalHeight);
        gameGrid.setMaxSize(totalWidth, totalHeight);

        gameGrid.getColumnConstraints().clear();
        gameGrid.getRowConstraints().clear();
        for (int c = 0; c < SnakeModel.COLS; c++) {
            ColumnConstraints col = new ColumnConstraints(TILE_SIZE);
            col.setMinWidth(TILE_SIZE);
            col.setMaxWidth(TILE_SIZE);
            gameGrid.getColumnConstraints().add(col);
        }
        for (int r = 0; r < SnakeModel.ROWS; r++) {
            RowConstraints row = new RowConstraints(TILE_SIZE);
            row.setMinHeight(TILE_SIZE);
            row.setMaxHeight(TILE_SIZE);
            gameGrid.getRowConstraints().add(row);
        }

        if (gameGrid.getParent() instanceof BorderPane root) {
            root.setPrefSize(Region.USE_COMPUTED_SIZE, Region.USE_COMPUTED_SIZE);
            root.setMinSize(Region.USE_COMPUTED_SIZE, Region.USE_COMPUTED_SIZE);
            root.setMaxSize(Region.USE_COMPUTED_SIZE, Region.USE_COMPUTED_SIZE);
            BorderPane.setMargin(gameGrid, Insets.EMPTY);
        }

        if (leaderboardList != null && leaderboardList.getParent() instanceof VBox leftBox) {
            leftBox.setPrefWidth(leftSidebarWidth);
            leftBox.setMinWidth(leftSidebarWidth);
            leftBox.setMaxWidth(leftSidebarWidth);
            leftBox.setPrefHeight(totalHeight);
            leftBox.setMinHeight(totalHeight);
            leftBox.setMaxHeight(totalHeight);
        }

        if (startBtn != null) {
            startBtn.setPrefHeight(34);
            startBtn.setMinHeight(34);
            startBtn.setPrefWidth(155);
            startBtn.setMinWidth(155);
            if (startBtn.getParent() instanceof HBox bottomBox) {
                bottomBox.setAlignment(Pos.CENTER);
                bottomBox.setPrefHeight(58);
                bottomBox.setMinHeight(58);
                bottomBox.setPadding(new Insets(12, 0, 12, leftSidebarWidth));
            } else if (startBtn.getParent() instanceof BorderPane) {
                BorderPane.setAlignment(startBtn, Pos.CENTER);
                BorderPane.setMargin(startBtn, new Insets(12, 0, 12, leftSidebarWidth));
            }
        }
    }

    private void setupKeyboardControls() {
        if (gameGrid == null) return;
        gameGrid.sceneProperty().addListener((obs, oldScene, newScene) -> {
            if (newScene != null) {
                newScene.addEventFilter(KeyEvent.KEY_PRESSED, e -> {
                    KeyCode code = e.getCode();
                    if (!isPlaying) {
                        if (code == KeyCode.SPACE || code == KeyCode.ENTER) {
                            handleStartGame();
                            e.consume();
                        }
                        return;
                    }

                    if (code == KeyCode.UP || code == KeyCode.W) {
                        model.setDirection(Direction.UP);
                        e.consume();
                    } else if (code == KeyCode.DOWN || code == KeyCode.S) {
                        model.setDirection(Direction.DOWN);
                        e.consume();
                    } else if (code == KeyCode.LEFT || code == KeyCode.A) {
                        model.setDirection(Direction.LEFT);
                        e.consume();
                    } else if (code == KeyCode.RIGHT || code == KeyCode.D) {
                        model.setDirection(Direction.RIGHT);
                        e.consume();
                    } else if (code == KeyCode.P) {
                        model.togglePause();
                        e.consume();
                    }
                });
            }
        });
    }

    public void setCurrentUserId(int userId) {
        this.currentUserId = userId;
    }

    @FXML
    private void handleStartGame() {
        if (ScoreDAO.isSessionComplete()) {
            ScoreDAO.startNextMatch();
        }

        String level = (difficultyBox != null && difficultyBox.getValue() != null)
                ? difficultyBox.getValue() : "Trung bình";
        int delay = switch (level) {
            case "Dễ" -> 150;
            case "Khó" -> 75;
            default -> 115;
        };
        startNewGame(delay);
    }

    private void startNewGame(int delayMs) {
        this.currentDelay = delayMs;
        this.isPlaying = true;
        model.reset();
        updateScoreUI();

        if (startBtn != null) {
            startBtn.setText("BẮT ĐẦU");
        }

        hideLeaderboard();
        renderBoard();

        if (timeline != null) {
            timeline.stop();
        }
        timeline = new Timeline(new KeyFrame(Duration.millis(delayMs), e -> onTick()));
        timeline.setCycleCount(Timeline.INDEFINITE);
        timeline.play();

        if (gameGrid != null) {
            Platform.runLater(() -> gameGrid.requestFocus());
        }
    }

    private void onTick() {
        int prevScore = model.getScore();
        Point eatenPos = (model.getFood() != null) ? new Point(model.getFood()) : null;

        model.step();
        updateScoreUI();
        renderBoard();

        if (model.getScore() > prevScore && eatenPos != null) {
            showPlusTenEffect(eatenPos);
        }

        if (model.isGameOver()) {
            this.isPlaying = false;
            timeline.stop();

            int matchNum = ScoreDAO.getCurrentMatchNumber();
            int finishedPlayer = ScoreDAO.getCurrentPlayerNumber();
            int finalScore = model.getScore();
            ScoreDAO.saveScore(currentUserId, GAME_CODE, finalScore);

            showLeaderboardAfterGame();

            if (ScoreDAO.isSessionComplete()) {
                ScoreDAO.LeaderboardEntry matchWinner = ScoreDAO.getCurrentMatchWinner();
                String winnerText = (matchWinner != null)
                        ? matchWinner.playerName() + " (" + matchWinner.score() + "đ)"
                        : "Không có";
                if (startBtn != null) {
                    startBtn.setText("VÁN MỚI");
                }
                showBanner(
                        "KẾT THÚC VÁN " + matchNum + " (ĐỦ 5 PLAYER)\n" +
                                "Cao nhất ván " + matchNum + ": " + winnerText + "\n" +
                                "Nhấn VÁN MỚI để sang Ván " + (matchNum + 1) + " (vẫn giữ lịch sử Ván 1)",
                        "#4ade80"
                );
            } else {
                int nextPlayer = ScoreDAO.getCurrentPlayerNumber();
                if (startBtn != null) {
                    startBtn.setText("LƯỢT PLAYER " + nextPlayer);
                }
                showBanner(
                        "HẾT LƯỢT PLAYER " + finishedPlayer + " (V" + matchNum + ") — Điểm: " + finalScore + "đ\n" +
                                "Nhấn LƯỢT PLAYER " + nextPlayer + " để tiếp tục",
                        "#f87171"
                );
            }
        }
    }

    private void renderBoard() {
        if (gameGrid == null) return;
        gameGrid.setGridLinesVisible(false);
        gameGrid.getChildren().clear();
        gameGrid.setGridLinesVisible(true);

        Point food = model.getFood();
        if (food != null) {
            gameGrid.add(createFoodNode(), food.x, food.y);
        }

        List<Point> body = model.getBody();
        for (int i = 0; i < body.size(); i++) {
            Point p = body.get(i);
            Node node = (i == 0) ? createHeadNode() : createBodyNode(i);
            gameGrid.add(node, p.x, p.y);
        }
    }

    private void showBanner(String message, String textColorHex) {
        if (gameGrid == null) return;
        Label banner = new Label(message);
        banner.setStyle("-fx-text-fill: " + textColorHex + "; -fx-font-weight: bold; -fx-font-size: 16px; " +
                "-fx-background-color: rgba(15, 23, 42, 0.88); -fx-padding: 18 24; -fx-background-radius: 12; -fx-text-alignment: center;");
        banner.setAlignment(Pos.CENTER);
        banner.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
        gameGrid.add(banner, 0, 0, SnakeModel.COLS, SnakeModel.ROWS);
    }

    private Node createHeadNode() {
        if (headImg != null) {
            ImageView iv = new ImageView(headImg);
            iv.setFitWidth(TILE_SIZE);
            iv.setFitHeight(TILE_SIZE);
            iv.setPreserveRatio(false);
            iv.setSmooth(true);
            double angle = switch (model.getDirection()) {
                case RIGHT -> 0;
                case DOWN -> 90;
                case LEFT -> 180;
                case UP -> -90;
            };
            iv.setRotate(angle);
            return iv;
        }
        Rectangle rect = new Rectangle(TILE_SIZE - 2, TILE_SIZE - 2, Color.web("#a6e3a1"));
        rect.setArcWidth(6);
        rect.setArcHeight(6);
        return rect;
    }

    private Node createBodyNode(int index) {
        if (bodyImg != null) {
            ImageView iv = new ImageView(bodyImg);
            iv.setFitWidth(TILE_SIZE);
            iv.setFitHeight(TILE_SIZE);
            iv.setPreserveRatio(false);
            iv.setSmooth(true);
            iv.setRotate(getSegmentAngle(index));
            return iv;
        }
        Rectangle rect = new Rectangle(TILE_SIZE - 2, TILE_SIZE - 2, Color.web("#74c7ec"));
        rect.setArcWidth(6);
        rect.setArcHeight(6);
        return rect;
    }

    private double getSegmentAngle(int index) {
        List<Point> body = model.getBody();
        Point curr = body.get(index);
        Point prev = body.get(index - 1);

        int dx = prev.x - curr.x;
        int dy = prev.y - curr.y;

        if (dx == 1 || dx < -1) return 0;
        if (dx == -1 || dx > 1) return 180;
        if (dy == 1 || dy < -1) return 90;
        if (dy == -1 || dy > 1) return -90;
        return 0;
    }

    private Node createFoodNode() {
        if (foodImg != null) {
            ImageView iv = new ImageView(foodImg);
            iv.setFitWidth(TILE_SIZE);
            iv.setFitHeight(TILE_SIZE);
            iv.setPreserveRatio(false);
            iv.setSmooth(true);
            return iv;
        }
        return new Circle(TILE_SIZE / 2.0 - 3, Color.web("#f38ba8"));
    }

    private void updateScoreUI() {
        if (scoreLabel != null) {
            int matchNum = ScoreDAO.getCurrentMatchNumber();
            int playerNum = ScoreDAO.getCurrentPlayerNumber();
            scoreLabel.setText("V" + matchNum + " - Player " + playerNum + " | Điểm: " + model.getScore());
        }
    }

    private void showPlusTenEffect(Point pos) {
        if (gameGrid == null) return;
        Label floatingText = new Label("+10");
        floatingText.setStyle("-fx-text-fill: #facc15; -fx-font-weight: bold; -fx-font-size: 13px;");
        floatingText.setMouseTransparent(true);
        int col = Math.min(pos.x, SnakeModel.COLS - 2);
        gameGrid.add(floatingText, col, pos.y, 2, 1);

        FadeTransition gridFade = new FadeTransition(Duration.millis(600), floatingText);
        gridFade.setFromValue(1.0);
        gridFade.setToValue(0.0);

        TranslateTransition gridMove = new TranslateTransition(Duration.millis(600), floatingText);
        gridMove.setByY(-20);

        ParallelTransition anim = new ParallelTransition(gridFade, gridMove);
        anim.setOnFinished(e -> gameGrid.getChildren().remove(floatingText));
        anim.play();
    }

    private void hideLeaderboard() {
        if (leaderboardList != null) {
            leaderboardList.getItems().clear();
            leaderboardList.setVisible(false);
        }
    }

    private void showLeaderboardAfterGame() {
        if (leaderboardList == null) return;
        List<ScoreDAO.LeaderboardEntry> top = ScoreDAO.getTopScores(ScoreDAO.MAX_PLAYERS);
        leaderboardList.getItems().clear();
        for (ScoreDAO.LeaderboardEntry entry : top) {
            String badge = (entry.rank() == 1) ? " ★" : "";
            leaderboardList.getItems().add(
                    entry.rank() + ". " + entry.playerName() + " : " + entry.score() + "đ" + badge
            );
        }
        leaderboardList.setVisible(true);
    }

    public void stopGame() {
        if (timeline != null) {
            timeline.stop();
        }
    }
}