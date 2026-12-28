package com.github.sharpiro.sharphancements;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.ExplosionDamageCalculator;
import net.minecraft.world.level.ServerExplosion;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

final class BlastResistanceChecks {
    static void verify(ServerLevel level) {
        var calculator = new ExplosionDamageCalculator();
        var explosion = new ServerExplosion(level, null, null, calculator, Vec3.ZERO,
                3.0F, false, Explosion.BlockInteraction.DESTROY);

        check(level, calculator, explosion, 3.0F, Blocks.COBBLESTONE, Blocks.COBBLED_DEEPSLATE);
        check(level, calculator, explosion, 9.0F,
                Blocks.BRICKS, Blocks.STONE_BRICKS, Blocks.MOSSY_STONE_BRICKS,
                Blocks.CRACKED_STONE_BRICKS, Blocks.CHISELED_STONE_BRICKS,
                Blocks.DEEPSLATE_BRICKS, Blocks.CRACKED_DEEPSLATE_BRICKS,
                Blocks.POLISHED_BLACKSTONE_BRICKS, Blocks.CRACKED_POLISHED_BLACKSTONE_BRICKS,
                Blocks.NETHER_BRICKS, Blocks.RED_NETHER_BRICKS, Blocks.CRACKED_NETHER_BRICKS,
                Blocks.CHISELED_NETHER_BRICKS, Blocks.END_STONE_BRICKS, Blocks.DEEPSLATE_TILES,
                Blocks.CRACKED_DEEPSLATE_TILES, Blocks.CHISELED_DEEPSLATE, Blocks.END_STONE);
        check(level, calculator, explosion, 12.0F, Blocks.IRON_BLOCK);

        // Unchanged materials and block shapes retain their vanilla resistance.
        check(level, calculator, explosion, 0.5F, Blocks.DIRT);
        check(level, calculator, explosion, 6.0F,
                Blocks.STONE, Blocks.DEEPSLATE, Blocks.SMOOTH_STONE,
                Blocks.POLISHED_ANDESITE, Blocks.POLISHED_GRANITE, Blocks.POLISHED_DIORITE,
                Blocks.POLISHED_DEEPSLATE, Blocks.POLISHED_BLACKSTONE,
                Blocks.COBBLESTONE_SLAB, Blocks.STONE_BRICK_STAIRS);
        check(level, calculator, explosion, 1200.0F, Blocks.OBSIDIAN, Blocks.REINFORCED_DEEPSLATE);
        System.out.println("BLAST RESISTANCE CHECKS PASSED");
    }

    private static void check(ServerLevel level, ExplosionDamageCalculator calculator,
            ServerExplosion explosion, float expected, Block... blocks) {
        for (Block block : blocks) {
            var state = block.defaultBlockState();
            float actual = calculator.getBlockExplosionResistance(explosion, level,
                    BlockPos.ZERO, state, state.getFluidState()).orElseThrow();
            if (block.getExplosionResistance() != expected || actual != expected) {
                throw new AssertionError(block + ": expected " + expected + ", got " + actual);
            }
        }
    }
}
