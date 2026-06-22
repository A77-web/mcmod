package com.riftroguelike.gui;

import com.pixelmonmod.pixelmon.api.pokemon.IVs;
import com.pixelmonmod.pixelmon.api.pokemon.Pokemon;
import com.pixelmonmod.pixelmon.api.pokemon.PokemonFactory;
import com.pixelmonmod.pixelmon.api.pokemon.StatsType;
import com.pixelmonmod.pixelmon.api.pokemon.species.Species;
import com.pixelmonmod.pixelmon.api.storage.PlayerPartyStorage;
import com.pixelmonmod.pixelmon.api.storage.StorageProxy;
import com.riftroguelike.RiftRoguelike;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.*;

public class DraftGUI implements Listener {

    private static final List<String> STARTER_POOL = Arrays.asList("Charmander", "Squirtle", "Bulbasaur");
    private static final int[] CHOICE_SLOTS = {11, 13, 15};
    private static final int REFRESH_SLOT = 26;
    private static final double REFRESH_COST = 100;

    private final RiftRoguelike plugin;
    private final Map<UUID, Pokemon[]> pendingChoices = new HashMap<>();

    public DraftGUI(RiftRoguelike plugin) {
        this.plugin = plugin;
    }

    public void openDraft(Player player) {
        Pokemon[] choices = new Pokemon[3];
        List<String> pool = new ArrayList<>(STARTER_POOL);
        Collections.shuffle(pool);
        for (int i = 0; i < 3; i++) {
            choices[i] = createStarter(pool.get(i));
        }

        Inventory inv = Bukkit.createInventory(null, 27, "§c§l时空裂缝 - 选择你的初始伙伴");

        for (int i = 0; i < 27; i++) {
            inv.setItem(i, createFiller());
        }

        for (int i = 0; i < 3; i++) {
            inv.setItem(CHOICE_SLOTS[i], createDisplayItem(choices[i]));
        }

        inv.setItem(REFRESH_SLOT, createRefreshItem());

        pendingChoices.put(player.getUniqueId(), choices);
        player.openInventory(inv);
    }

    // ========== Listeners ==========

    @EventHandler
    public void onClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player)) return;
        if (!event.getView().getTitle().equals("§c§l时空裂缝 - 选择你的初始伙伴")) return;

        event.setCancelled(true);

        Player player = (Player) event.getWhoClicked();
        int slot = event.getRawSlot();

        if (slot == REFRESH_SLOT) {
            handleRefresh(player, event.getInventory());
            return;
        }

        if (slot != 11 && slot != 13 && slot != 15) return;

        int index = slot == 11 ? 0 : slot == 13 ? 1 : 2;
        Pokemon[] choices = pendingChoices.remove(player.getUniqueId());
        if (choices == null || index >= choices.length || choices[index] == null) return;

        Pokemon chosen = choices[index];
        giveStarterToPlayer(player, chosen);
        player.closeInventory();
        player.sendMessage("§a你选择了 §e§l" + chosen.getDisplayName() + " §a作为初始伙伴！准备开始副本挑战！");
    }

    @EventHandler
    public void onClose(InventoryCloseEvent event) {
        if (!(event.getPlayer() instanceof Player)) return;
        if (!event.getView().getTitle().equals("§c§l时空裂缝 - 选择你的初始伙伴")) return;
        pendingChoices.remove(event.getPlayer().getUniqueId());
    }

    // ========== Refresh logic ==========

    private void handleRefresh(Player player, Inventory inv) {
        if (player.hasPermission("rift.vip.free_refresh")) {
            refreshChoices(player, inv);
            player.sendMessage("§a已免费刷新初始宝可梦！（VIP 特权）");
            return;
        }

        var eco = plugin.getEconomyManager();
        if (!eco.isEnabled()) {
            player.sendMessage("§c经济系统未接入，无法刷新。");
            return;
        }

        if (!eco.has(player, REFRESH_COST)) {
            player.sendMessage("§c积分不足！刷新需要 " + (int) REFRESH_COST + " 积分。");
            return;
        }

        eco.withdraw(player, REFRESH_COST);
        refreshChoices(player, inv);
        player.sendMessage("§a已刷新初始宝可梦！（消耗 " + (int) REFRESH_COST + " 积分）");
    }

    private void refreshChoices(Player player, Inventory inv) {
        Pokemon[] choices = new Pokemon[3];
        List<String> pool = new ArrayList<>(STARTER_POOL);
        Collections.shuffle(pool);
        for (int i = 0; i < 3; i++) {
            choices[i] = createStarter(pool.get(i));
        }
        for (int i = 0; i < 3; i++) {
            inv.setItem(CHOICE_SLOTS[i], createDisplayItem(choices[i]));
        }
        pendingChoices.put(player.getUniqueId(), choices);
    }

    // ========== Starter generation ==========

    private Pokemon createStarter(String speciesName) {
        Species species = Species.getFromName(speciesName).orElse(null);
        if (species == null) {
            throw new IllegalArgumentException("Unknown species: " + speciesName);
        }
        Pokemon pokemon = PokemonFactory.create(species);
        pokemon.setLevel(5);

        IVs ivs = pokemon.getIVs();
        for (StatsType stat : StatsType.values()) {
            ivs.set(stat, 15);
        }
        return pokemon;
    }

    // ========== Item creation ==========

    private ItemStack createRefreshItem() {
        ItemStack item = new ItemStack(Material.EMERALD);
        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName("§a§l刷新初始宝可梦");

        List<String> lore = new ArrayList<>();
        lore.add("§7普通玩家需要消耗 §e" + (int) REFRESH_COST + " 积分");
        lore.add("§7贵族 3 以上可 §a免费刷新");
        lore.add("");
        lore.add("§e点击刷新三只初始宝可梦！");
        meta.setLore(lore);
        item.setItemMeta(meta);
        return item;
    }

    private ItemStack createDisplayItem(Pokemon pokemon) {
        ItemStack item = new ItemStack(Material.PRISMARINE_SHARD);
        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName("§e§l" + pokemon.getDisplayName());

        List<String> lore = new ArrayList<>();
        lore.add("§7等级: §f5");
        lore.add("§7个体值: §f15/15/15/15/15/15");
        lore.add("");
        lore.add("§a点击选择这只宝可梦作为初始伙伴！");
        meta.setLore(lore);
        item.setItemMeta(meta);
        return item;
    }

    private ItemStack createFiller() {
        ItemStack filler = new ItemStack(Material.BLACK_STAINED_GLASS_PANE);
        ItemMeta meta = filler.getItemMeta();
        meta.setDisplayName(" ");
        filler.setItemMeta(meta);
        return filler;
    }

    // ========== Award starter ==========

    private void giveStarterToPlayer(Player player, Pokemon pokemon) {
        PlayerPartyStorage party = StorageProxy.getParty(player.getUniqueId());
        for (int i = 0; i < 6; i++) {
            party.set(i, null);
        }
        party.set(0, pokemon);
    }
}
