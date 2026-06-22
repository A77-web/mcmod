package com.riftroguelike;

import com.riftroguelike.command.RiftCommand;
import com.riftroguelike.database.DatabaseManager;
import com.riftroguelike.economy.EconomyManager;
import com.riftroguelike.gui.DraftGUI;
import com.riftroguelike.player.PlayerStateManager;
import org.bukkit.plugin.java.JavaPlugin;

public class RiftRoguelike extends JavaPlugin {

    private DatabaseManager databaseManager;
    private PlayerStateManager playerStateManager;
    private DraftGUI draftGUI;
    private EconomyManager economyManager;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        this.databaseManager = new DatabaseManager(this);
        databaseManager.initialize();
        this.playerStateManager = new PlayerStateManager(this, databaseManager);
        this.draftGUI = new DraftGUI(this);
        this.economyManager = new EconomyManager();
        getServer().getPluginManager().registerEvents(draftGUI, this);
        getCommand("rift").setExecutor(new RiftCommand(this));
        if (economyManager.isEnabled()) {
            getLogger().info("Vault economy hooked successfully.");
        } else {
            getLogger().info("Vault not found — economy features disabled.");
        }
        getLogger().info("RiftRoguelike has been enabled!");
    }

    @Override
    public void onDisable() {
        if (databaseManager != null) {
            databaseManager.close();
        }
        getLogger().info("RiftRoguelike has been disabled!");
    }

    public DatabaseManager getDatabaseManager() {
        return databaseManager;
    }

    public PlayerStateManager getPlayerStateManager() {
        return playerStateManager;
    }

    public DraftGUI getDraftGUI() {
        return draftGUI;
    }

    public EconomyManager getEconomyManager() {
        return economyManager;
    }
}
