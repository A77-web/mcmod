package com.pixelmonmod.pixelmon.api.storage;

import java.util.UUID;

public class StorageProxy {

    public static PlayerPartyStorage getParty(UUID uuid) {
        return new PlayerPartyStorage();
    }
}
