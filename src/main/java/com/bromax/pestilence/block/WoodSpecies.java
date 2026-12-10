package com.bromax.pestilence.block;

import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import javax.annotation.Nullable;

/** Which vanilla log an infested log came from, so cleansing gives the same wood back. */
public enum WoodSpecies implements StringRepresentable {
    OAK(Blocks.OAK_LOG), SPRUCE(Blocks.SPRUCE_LOG), BIRCH(Blocks.BIRCH_LOG), JUNGLE(Blocks.JUNGLE_LOG), ACACIA(Blocks.ACACIA_LOG),
    DARK_OAK(Blocks.DARK_OAK_LOG), MANGROVE(Blocks.MANGROVE_LOG), CHERRY(Blocks.CHERRY_LOG);

    public final Block log;

    WoodSpecies(Block log) {
        this.log = log;
    }

    @Nullable
    public static WoodSpecies of(Block block) {
        for (WoodSpecies s : values()) if (s.log == block) return s;
        return null;
    }

    @Override
    public String getSerializedName() {
        return name().toLowerCase(java.util.Locale.ROOT);
    }
}
