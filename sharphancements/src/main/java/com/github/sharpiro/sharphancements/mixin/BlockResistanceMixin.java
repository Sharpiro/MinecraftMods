package com.github.sharpiro.sharphancements.mixin;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Block.class)
public abstract class BlockResistanceMixin {
    @Inject(method = "getExplosionResistance", at = @At("HEAD"), cancellable = true)
    private void adjustExplosionResistance(CallbackInfoReturnable<Float> cir) {
        Block block = (Block) (Object) this;

        // Stairs inherit their base block's resistance; slabs and walls do not.

        if (block == Blocks.COBBLESTONE || block == Blocks.COBBLED_DEEPSLATE
                || block == Blocks.COBBLESTONE_SLAB || block == Blocks.COBBLESTONE_WALL
                || block == Blocks.COBBLED_DEEPSLATE_SLAB || block == Blocks.COBBLED_DEEPSLATE_WALL) {
            cir.setReturnValue(3.0F);
        } else if (block == Blocks.BRICKS
                || block == Blocks.STONE_BRICKS || block == Blocks.MOSSY_STONE_BRICKS
                || block == Blocks.CRACKED_STONE_BRICKS || block == Blocks.CHISELED_STONE_BRICKS
                || block == Blocks.DEEPSLATE_BRICKS || block == Blocks.CRACKED_DEEPSLATE_BRICKS
                || block == Blocks.POLISHED_BLACKSTONE_BRICKS || block == Blocks.CRACKED_POLISHED_BLACKSTONE_BRICKS
                || block == Blocks.NETHER_BRICKS || block == Blocks.RED_NETHER_BRICKS
                || block == Blocks.CRACKED_NETHER_BRICKS || block == Blocks.CHISELED_NETHER_BRICKS
                || block == Blocks.END_STONE_BRICKS
                || block == Blocks.DEEPSLATE_TILES || block == Blocks.CRACKED_DEEPSLATE_TILES
                || block == Blocks.CHISELED_DEEPSLATE
                || block == Blocks.BRICK_SLAB || block == Blocks.BRICK_WALL
                || block == Blocks.STONE_BRICK_SLAB || block == Blocks.STONE_BRICK_WALL
                || block == Blocks.MOSSY_STONE_BRICK_SLAB || block == Blocks.MOSSY_STONE_BRICK_WALL
                || block == Blocks.DEEPSLATE_BRICK_SLAB || block == Blocks.DEEPSLATE_BRICK_WALL
                || block == Blocks.POLISHED_BLACKSTONE_BRICK_SLAB || block == Blocks.POLISHED_BLACKSTONE_BRICK_WALL
                || block == Blocks.NETHER_BRICK_SLAB || block == Blocks.NETHER_BRICK_WALL
                || block == Blocks.RED_NETHER_BRICK_SLAB || block == Blocks.RED_NETHER_BRICK_WALL
                || block == Blocks.END_STONE_BRICK_SLAB || block == Blocks.END_STONE_BRICK_WALL
                || block == Blocks.DEEPSLATE_TILE_SLAB || block == Blocks.DEEPSLATE_TILE_WALL) {
            cir.setReturnValue(9.0F);
        } else if (block == Blocks.IRON_BLOCK) {
            cir.setReturnValue(12.0F);
        }
    }
}
