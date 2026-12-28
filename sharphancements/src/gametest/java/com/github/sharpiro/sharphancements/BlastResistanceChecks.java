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

        check(level, calculator, explosion, 3.0F, Blocks.COBBLESTONE, Blocks.COBBLED_DEEPSLATE,
                Blocks.COBBLESTONE_STAIRS, Blocks.COBBLESTONE_SLAB, Blocks.COBBLESTONE_WALL,
                Blocks.COBBLED_DEEPSLATE_STAIRS, Blocks.COBBLED_DEEPSLATE_SLAB, Blocks.COBBLED_DEEPSLATE_WALL);
        check(level, calculator, explosion, 9.0F,
                Blocks.BRICKS, Blocks.STONE_BRICKS, Blocks.MOSSY_STONE_BRICKS,
                Blocks.CRACKED_STONE_BRICKS, Blocks.CHISELED_STONE_BRICKS,
                Blocks.DEEPSLATE_BRICKS, Blocks.CRACKED_DEEPSLATE_BRICKS,
                Blocks.POLISHED_BLACKSTONE_BRICKS, Blocks.CRACKED_POLISHED_BLACKSTONE_BRICKS,
                Blocks.NETHER_BRICKS, Blocks.RED_NETHER_BRICKS, Blocks.CRACKED_NETHER_BRICKS,
                Blocks.CHISELED_NETHER_BRICKS, Blocks.END_STONE_BRICKS, Blocks.DEEPSLATE_TILES,
                Blocks.CRACKED_DEEPSLATE_TILES, Blocks.CHISELED_DEEPSLATE, Blocks.END_STONE,
                Blocks.BRICK_STAIRS, Blocks.BRICK_SLAB, Blocks.BRICK_WALL,
                Blocks.STONE_BRICK_STAIRS, Blocks.STONE_BRICK_SLAB, Blocks.STONE_BRICK_WALL,
                Blocks.MOSSY_STONE_BRICK_STAIRS, Blocks.MOSSY_STONE_BRICK_SLAB, Blocks.MOSSY_STONE_BRICK_WALL,
                Blocks.DEEPSLATE_BRICK_STAIRS, Blocks.DEEPSLATE_BRICK_SLAB, Blocks.DEEPSLATE_BRICK_WALL,
                Blocks.POLISHED_BLACKSTONE_BRICK_STAIRS, Blocks.POLISHED_BLACKSTONE_BRICK_SLAB, Blocks.POLISHED_BLACKSTONE_BRICK_WALL,
                Blocks.NETHER_BRICK_STAIRS, Blocks.NETHER_BRICK_SLAB, Blocks.NETHER_BRICK_WALL,
                Blocks.RED_NETHER_BRICK_STAIRS, Blocks.RED_NETHER_BRICK_SLAB, Blocks.RED_NETHER_BRICK_WALL,
                Blocks.END_STONE_BRICK_STAIRS, Blocks.END_STONE_BRICK_SLAB, Blocks.END_STONE_BRICK_WALL,
                Blocks.DEEPSLATE_TILE_STAIRS, Blocks.DEEPSLATE_TILE_SLAB, Blocks.DEEPSLATE_TILE_WALL);
        check(level, calculator, explosion, 12.0F, Blocks.IRON_BLOCK);

        // Unchanged materials retain their vanilla resistance.
        check(level, calculator, explosion, 0.5F, Blocks.DIRT);
        check(level, calculator, explosion, 6.0F,
                Blocks.STONE, Blocks.DEEPSLATE, Blocks.SMOOTH_STONE,
                Blocks.POLISHED_ANDESITE, Blocks.POLISHED_GRANITE, Blocks.POLISHED_DIORITE,
                Blocks.POLISHED_DEEPSLATE, Blocks.POLISHED_BLACKSTONE, Blocks.MOSSY_COBBLESTONE);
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
