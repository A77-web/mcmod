package com.pixelmonmod.pixelmon.api.pokemon;

import com.pixelmonmod.pixelmon.api.pokemon.species.Species;
import net.minecraft.nbt.CompoundNBT;

public class PokemonFactory {

    public static Pokemon create(Species species) {
        return new Pokemon();
    }

    public static Pokemon create(CompoundNBT nbt) {
        return new Pokemon();
    }
}
