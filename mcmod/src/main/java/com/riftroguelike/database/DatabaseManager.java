package com.riftroguelike.database;

import com.riftroguelike.RiftRoguelike;
import org.bukkit.Bukkit;

import java.io.File;
import java.sql.*;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

public class DatabaseManager {

    private final RiftRoguelike plugin;
    private Connection connection;

    private static final String TABLE_NAME = "player_backup_data";
    private static final String CREATE_TABLE_SQL =
            "CREATE TABLE IF NOT EXISTS " + TABLE_NAME + " (" +
            "  uuid VARCHAR(36) PRIMARY KEY, " +
            "  vanilla_inventory TEXT, " +
            "  pixelmon_party TEXT, " +
            "  is_in_rift BOOLEAN NOT NULL DEFAULT 0 " +
            ")";

    private static final String UPSERT_SQL =
            "INSERT OR REPLACE INTO " + TABLE_NAME +
            " (uuid, vanilla_inventory, pixelmon_party, is_in_rift) VALUES (?, ?, ?, ?)";

    private static final String SELECT_BY_UUID_SQL =
            "SELECT * FROM " + TABLE_NAME + " WHERE uuid = ?";

    private static final String DELETE_BY_UUID_SQL =
            "DELETE FROM " + TABLE_NAME + " WHERE uuid = ?";

    private static final String UPDATE_RIFT_STATUS_SQL =
            "UPDATE " + TABLE_NAME + " SET is_in_rift = ? WHERE uuid = ?";

    public DatabaseManager(RiftRoguelike plugin) {
        this.plugin = plugin;
    }

    public void initialize() {
        try {
            Class.forName("org.sqlite.JDBC");
            connection = createNewConnection();
            try (Statement stmt = connection.createStatement()) {
                stmt.execute(CREATE_TABLE_SQL);
            }
            plugin.getLogger().info("Database initialized successfully.");
        } catch (Exception e) {
            plugin.getLogger().severe("Failed to initialize database: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private Connection createNewConnection() throws SQLException {
        File dataFolder = plugin.getDataFolder();
        if (!dataFolder.exists()) {
            dataFolder.mkdirs();
        }
        String url = "jdbc:sqlite:" + new File(dataFolder, "rift_data.db").getAbsolutePath();
        return DriverManager.getConnection(url);
    }

    private Connection getConnection() throws SQLException {
        if (connection == null || connection.isClosed()) {
            connection = createNewConnection();
        }
        return connection;
    }

    public void close() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
            }
        } catch (SQLException e) {
            plugin.getLogger().warning("Error closing database connection: " + e.getMessage());
        }
    }

    public CompletableFuture<Void> savePlayerData(PlayerBackupData data) {
        return CompletableFuture.runAsync(() -> {
            try (PreparedStatement ps = getConnection().prepareStatement(UPSERT_SQL)) {
                ps.setString(1, data.getUuid().toString());
                ps.setString(2, data.getVanillaInventory());
                ps.setString(3, data.getPixelmonParty());
                ps.setBoolean(4, data.isInRift());
                ps.executeUpdate();
            } catch (SQLException e) {
                throw new RuntimeException("Failed to save player data for " + data.getUuid(), e);
            }
        });
    }

    public CompletableFuture<Optional<PlayerBackupData>> getPlayerData(UUID uuid) {
        return CompletableFuture.supplyAsync(() -> {
            try (PreparedStatement ps = getConnection().prepareStatement(SELECT_BY_UUID_SQL)) {
                ps.setString(1, uuid.toString());
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        return Optional.of(new PlayerBackupData(
                                UUID.fromString(rs.getString("uuid")),
                                rs.getString("vanilla_inventory"),
                                rs.getString("pixelmon_party"),
                                rs.getBoolean("is_in_rift")
                        ));
                    }
                }
            } catch (SQLException e) {
                throw new RuntimeException("Failed to query player data for " + uuid, e);
            }
            return Optional.empty();
        });
    }

    public CompletableFuture<Void> removePlayerData(UUID uuid) {
        return CompletableFuture.runAsync(() -> {
            try (PreparedStatement ps = getConnection().prepareStatement(DELETE_BY_UUID_SQL)) {
                ps.setString(1, uuid.toString());
                ps.executeUpdate();
            } catch (SQLException e) {
                throw new RuntimeException("Failed to delete player data for " + uuid, e);
            }
        });
    }

    public CompletableFuture<Boolean> isPlayerInRift(UUID uuid) {
        return CompletableFuture.supplyAsync(() -> {
            try (PreparedStatement ps = getConnection().prepareStatement(SELECT_BY_UUID_SQL)) {
                ps.setString(1, uuid.toString());
                try (ResultSet rs = ps.executeQuery()) {
                    return rs.next() && rs.getBoolean("is_in_rift");
                }
            } catch (SQLException e) {
                throw new RuntimeException("Failed to check rift status for " + uuid, e);
            }
        });
    }

    public CompletableFuture<Void> setPlayerInRift(UUID uuid, boolean inRift) {
        return CompletableFuture.runAsync(() -> {
            try (PreparedStatement ps = getConnection().prepareStatement(UPDATE_RIFT_STATUS_SQL)) {
                ps.setBoolean(1, inRift);
                ps.setString(2, uuid.toString());
                ps.executeUpdate();
            } catch (SQLException e) {
                throw new RuntimeException("Failed to update rift status for " + uuid, e);
            }
        });
    }

    public boolean hasPlayerData(UUID uuid) {
        try (PreparedStatement ps = getConnection().prepareStatement(SELECT_BY_UUID_SQL)) {
            ps.setString(1, uuid.toString());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to check player data for " + uuid, e);
        }
    }
}
