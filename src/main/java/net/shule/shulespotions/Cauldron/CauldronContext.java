package net.shule.shulespotions.Cauldron;

import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;


public record CauldronContext(
        Level level,
        BlockPos pos,
        CauldronConfig config,
        @Nullable Player player,
        RandomSource random
        ) {
}
