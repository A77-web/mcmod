package com.pixelmonmod.pixelmon.api.pokemon.species;

import java.util.Optional;

public class Species {

    public static Optional<Species> getFromName(String name) {
        return Optional.of(new Species());
    }
}
