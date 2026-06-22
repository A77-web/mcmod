package com.riftroguelike.player;

import com.pixelmonmod.pixelmon.api.pokemon.Pokemon;
import com.pixelmonmod.pixelmon.api.pokemon.PokemonFactory;
import com.pixelmonmod.pixelmon.api.storage.PlayerPartyStorage;
import com.pixelmonmod.pixelmon.api.storage.StorageProxy;
import com.riftroguelike.RiftRoguelike;
import com.riftroguelike.database.DatabaseManager;
import com.riftroguelike.database.PlayerBackupData;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.nbt.CompressedStreamTools;
import net.minecraft.nbt.ListNBT;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.util.io.BukkitObjectInputStream;
import org.bukkit.util.io.BukkitObjectOutputStream;

import java.io.*;
import java.util.Base64;
import java.util.concurrent.CompletableFuture;

public class PlayerStateManager {

    private final RiftRoguelike plugin;
    private final DatabaseManager dbManager;

    public PlayerStateManager(RiftRoguelike plugin, DatabaseManager dbManager) {
        this.plugin = plugin;
        this.dbManager = dbManager;
    }

    // ============================================================
    //  Public API — join / leave the rift
    // ============================================================

    public CompletableFuture<Void> joinRift(Player player) {
        CompletableFuture<Void> future = new CompletableFuture<>();

        String invBase64 = serializeInventory(player.getInventory().getContents());
        String partyBase64 = serializePixelmonParty(player);

        PlayerBackupData data = new PlayerBackupData(player.getUniqueId(), invBase64, partyBase64, true);

        dbManager.savePlayerData(data).whenComplete((v, ex) -> {
            if (ex != null) {
                plugin.getLogger().severe("Failed to save backup for " + player.getName() + ": " + ex.getMessage());
                future.completeExceptionally(ex);
                return;
            }
            Bukkit.getScheduler().runTask(plugin, () -> {
                player.getInventory().clear();
                clearPixelmonParty(player);
                future.complete(null);
            });
        });

        return future;
    }

    public CompletableFuture<Void> leaveRift(Player player) {
        CompletableFuture<Void> future = new CompletableFuture<>();

        dbManager.getPlayerData(player.getUniqueId()).whenComplete((opt, ex) -> {
            if (ex != null || !opt.isPresent()) {
                plugin.getLogger().severe("Failed to load backup for " + player.getName()
                        + (ex != null ? ": " + ex.getMessage() : " — no data found"));
                future.completeExceptionally(ex != null ? ex : new RuntimeException("No backup data found"));
                return;
            }

            PlayerBackupData data = opt.get();
            Bukkit.getScheduler().runTask(plugin, () -> {
                player.getInventory().clear();
                ItemStack[] savedInv = deserializeInventory(data.getVanillaInventory());
                player.getInventory().setContents(savedInv);
                restorePixelmonParty(player, data.getPixelmonParty());
                dbManager.setPlayerInRift(player.getUniqueId(), false);
                future.complete(null);
            });
        });

        return future;
    }

    // ============================================================
    //  Vanilla inventory serialization
    // ============================================================

    public static String serializeInventory(ItemStack[] contents) {
        try {
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            BukkitObjectOutputStream boos = new BukkitObjectOutputStream(baos);
            boos.writeObject(contents);
            boos.close();
            return Base64.getEncoder().encodeToString(baos.toByteArray());
        } catch (IOException e) {
            throw new RuntimeException("Failed to serialize inventory", e);
        }
    }

    public static ItemStack[] deserializeInventory(String data) {
        try {
            ByteArrayInputStream bais = new ByteArrayInputStream(Base64.getDecoder().decode(data));
            BukkitObjectInputStream bois = new BukkitObjectInputStream(bais);
            ItemStack[] contents = (ItemStack[]) bois.readObject();
            bois.close();
            return contents;
        } catch (IOException | ClassNotFoundException e) {
            throw new RuntimeException("Failed to deserialize inventory", e);
        }
    }

    // ============================================================
    //  Pixelmon party serialization  (NBT → Base64)
    // ============================================================

    public static String serializePixelmonParty(Player player) {
        PlayerPartyStorage party = StorageProxy.getParty(player.getUniqueId());
        ListNBT partyList = new ListNBT();
        for (int i = 0; i < 6; i++) {
            CompoundNBT pokeNbt = new CompoundNBT();
            Pokemon pokemon = party.get(i);
            if (pokemon != null) {
                pokemon.writeToNBT(pokeNbt);
            }
            partyList.add(pokeNbt);
        }
        CompoundNBT root = new CompoundNBT();
        root.put("party", partyList);
        return nbtToBase64(root);
    }

    public static void restorePixelmonParty(Player player, String data) {
        CompoundNBT root = nbtFromBase64(data);
        ListNBT partyList = root.getList("party", 10);
        PlayerPartyStorage party = StorageProxy.getParty(player.getUniqueId());
        int slots = Math.min(partyList.size(), 6);
        for (int i = 0; i < slots; i++) {
            CompoundNBT pokeNbt = (CompoundNBT) partyList.get(i);
            if (pokeNbt.isEmpty()) {
                party.set(i, null);
            } else {
                Pokemon pokemon = PokemonFactory.create(pokeNbt);
                if (pokemon != null) {
                    party.set(i, pokemon);
                }
            }
        }
    }

    private static void clearPixelmonParty(Player player) {
        PlayerPartyStorage party = StorageProxy.getParty(player.getUniqueId());
        for (int i = 0; i < 6; i++) {
            party.set(i, null);
        }
    }

    // ============================================================
    //  NBT ↔ Base64 helpers
    // ============================================================

    private static String nbtToBase64(CompoundNBT nbt) {
        try {
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            CompressedStreamTools.writeCompressed(nbt, baos);
            return Base64.getEncoder().encodeToString(baos.toByteArray());
        } catch (IOException e) {
            throw new RuntimeException("Failed to encode NBT to Base64", e);
        }
    }

    private static CompoundNBT nbtFromBase64(String data) {
        try {
            byte[] bytes = Base64.getDecoder().decode(data);
            ByteArrayInputStream bais = new ByteArrayInputStream(bytes);
            return CompressedStreamTools.readCompressed(bais);
        } catch (IOException e) {
            throw new RuntimeException("Failed to decode Base64 to NBT", e);
        }
    }
}
