package com.riftroguelike.command;

import com.riftroguelike.RiftRoguelike;
import com.riftroguelike.gui.DraftGUI;
import com.riftroguelike.player.PlayerStateManager;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabExecutor;
import org.bukkit.entity.Player;

import java.util.Arrays;
import java.util.List;

public class RiftCommand implements TabExecutor {

    private final RiftRoguelike plugin;
    private final PlayerStateManager playerStateManager;
    private final DraftGUI draftGUI;

    private static final List<String> SUBCOMMANDS = Arrays.asList("join", "leave");

    public RiftCommand(RiftRoguelike plugin) {
        this.plugin = plugin;
        this.playerStateManager = plugin.getPlayerStateManager();
        this.draftGUI = plugin.getDraftGUI();
    }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage("§cOnly players can use this command.");
            return true;
        }

        Player player = (Player) sender;

        if (args.length < 1) {
            player.sendMessage("§6Usage: /" + label + " <join|leave>");
            return true;
        }

        switch (args[0].toLowerCase()) {
            case "join":
                handleJoin(player);
                break;
            case "leave":
                handleLeave(player);
                break;
            default:
                player.sendMessage("§6Usage: /" + label + " <join|leave>");
        }
        return true;
    }

    private void handleJoin(Player player) {
        playerStateManager.joinRift(player).thenRun(() -> {
            draftGUI.openDraft(player);
        }).exceptionally(ex -> {
            player.sendMessage("§c进入秘境失败：" + ex.getMessage());
            return null;
        });
    }

    private void handleLeave(Player player) {
        playerStateManager.leaveRift(player).thenRun(() -> {
            player.sendMessage("§a你已退出秘境，物品和宝可梦已恢复。");
        }).exceptionally(ex -> {
            player.sendMessage("§c退出秘境失败：" + ex.getMessage());
            return null;
        });
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command cmd, String alias, String[] args) {
        if (args.length == 1) {
            return SUBCOMMANDS;
        }
        return null;
    }
}
