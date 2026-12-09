package com.gamehub.snakegame;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class ScoreDAO {
    public static final int MAX_PLAYERS = 5;

    public record LeaderboardEntry(int rank, String playerName, int score) {}

    // Lưu toàn bộ lịch sử qua tất cả các ván (không bị xóa khi sang ván mới)
    private static final List<LeaderboardEntry> allMatchesHistory = new ArrayList<>();
    // Lưu riêng 5 lượt của ván hiện tại để tìm người cao điểm nhất ván đó
    private static final List<LeaderboardEntry> currentMatchHistory = new ArrayList<>();

    private static int matchCounter = 1;
    private static int turnCounter = 0;

    public static void startNextMatch() {
        if (turnCounter > 0) {
            matchCounter++;
        }
        turnCounter = 0;
        currentMatchHistory.clear();
        // Không xóa allMatchesHistory để giữ nguyên lịch sử Ván 1, Ván 2...
    }

    public static boolean isSessionComplete() {
        return turnCounter >= MAX_PLAYERS;
    }

    public static int getCurrentMatchNumber() {
        return matchCounter;
    }

    public static int getCurrentPlayerNumber() {
        return (turnCounter >= MAX_PLAYERS) ? MAX_PLAYERS : (turnCounter + 1);
    }

    public static void saveScore(int userId, String gameCode, int score) {
        if (turnCounter >= MAX_PLAYERS) return;

        turnCounter++;
        String playerLabel = "Player " + turnCounter + " (V" + matchCounter + ")";
        LeaderboardEntry entry = new LeaderboardEntry(0, playerLabel, score);

        allMatchesHistory.add(entry);
        currentMatchHistory.add(entry);

        String sql = "INSERT INTO scores (user_id, game_code, score) VALUES (?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            stmt.setString(2, gameCode);
            stmt.setInt(3, score);
            stmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Chạy chế độ offline (chưa kết nối MySQL): " + e.getMessage());
        }
    }

    // Lấy Top 5 cao điểm nhất tính trên toàn bộ lịch sử từ Ván 1 đến hiện tại
    public static List<LeaderboardEntry> getTopScores(int limit) {
        List<LeaderboardEntry> sorted = new ArrayList<>(allMatchesHistory);
        sorted.sort(Comparator.comparingInt(LeaderboardEntry::score).reversed());
        if (sorted.size() > limit) {
            sorted = new ArrayList<>(sorted.subList(0, limit));
        }

        List<LeaderboardEntry> result = new ArrayList<>();
        int rank = 1;
        for (LeaderboardEntry entry : sorted) {
            result.add(new LeaderboardEntry(rank++, entry.playerName(), entry.score()));
        }
        return result;
    }

    // Lấy người vô địch riêng của ván vừa kết thúc
    public static LeaderboardEntry getCurrentMatchWinner() {
        if (currentMatchHistory.isEmpty()) return null;
        return currentMatchHistory.stream()
                .max(Comparator.comparingInt(LeaderboardEntry::score))
                .orElse(null);
    }
}