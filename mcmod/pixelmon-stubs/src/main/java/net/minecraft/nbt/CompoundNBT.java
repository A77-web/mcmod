package net.minecraft.nbt;

import java.io.DataOutput;
import java.util.HashMap;
import java.util.Map;

public class CompoundNBT extends NBTBase {
    private final Map<String, NBTBase> map = new HashMap<>();

    public void put(String key, NBTBase value) {
        map.put(key, value);
    }

    public void put(String key, String value) {
    }

    public void putBoolean(String key, boolean value) {
    }

    public ListNBT getList(String key, int type) {
        NBTBase tag = map.get(key);
        return (tag instanceof ListNBT) ? (ListNBT) tag : new ListNBT();
    }

    public boolean isEmpty() {
        return map.isEmpty();
    }

    public String getString(String key) {
        return "";
    }

    @Override
    public String toString() {
        return map.toString();
    }
}
