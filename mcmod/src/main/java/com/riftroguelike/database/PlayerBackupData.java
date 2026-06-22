package com.riftroguelike.database;

import java.util.UUID;

public class PlayerBackupData {

    private final UUID uuid;
    private String vanillaInventory;
    private String pixelmonParty;
    private boolean inRift;

    public PlayerBackupData(UUID uuid, String vanillaInventory, String pixelmonParty, boolean inRift) {
        this.uuid = uuid;
        this.vanillaInventory = vanillaInventory;
        this.pixelmonParty = pixelmonParty;
        this.inRift = inRift;
    }

    public UUID getUuid() {
        return uuid;
    }

    public String getVanillaInventory() {
        return vanillaInventory;
    }

    public void setVanillaInventory(String vanillaInventory) {
        this.vanillaInventory = vanillaInventory;
    }

    public String getPixelmonParty() {
        return pixelmonParty;
    }

    public void setPixelmonParty(String pixelmonParty) {
        this.pixelmonParty = pixelmonParty;
    }

    public boolean isInRift() {
        return inRift;
    }

    public void setInRift(boolean inRift) {
        this.inRift = inRift;
    }
}
