package net.minecraft.nbt;

import java.util.ArrayList;
import java.util.List;

public class ListNBT extends NBTBase {
    private final List<NBTBase> list = new ArrayList<>();

    public void add(NBTBase tag) {
        list.add(tag);
    }

    public NBTBase get(int index) {
        return list.get(index);
    }

    public int size() {
        return list.size();
    }
}
