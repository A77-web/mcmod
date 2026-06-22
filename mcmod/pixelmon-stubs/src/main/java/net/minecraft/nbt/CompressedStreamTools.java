package net.minecraft.nbt;

import java.io.*;

public class CompressedStreamTools {

    public static void writeCompressed(CompoundNBT nbt, OutputStream out) throws IOException {
    }

    public static CompoundNBT readCompressed(InputStream in) throws IOException {
        return new CompoundNBT();
    }
}
