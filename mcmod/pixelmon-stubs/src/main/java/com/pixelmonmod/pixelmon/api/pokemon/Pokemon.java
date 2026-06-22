package com.pixelmonmod.pixelmon.api.pokemon;

import net.minecraft.nbt.CompoundNBT;

public class Pokemon {

    public void writeToNBT(CompoundNBT nbt) {
    }

    public String getDisplayName() {
        return "Pokemon";
    }

    public IVs getIVs() {
        return new IVs();
    }

    public void setLevel(int level) {
    }
}
