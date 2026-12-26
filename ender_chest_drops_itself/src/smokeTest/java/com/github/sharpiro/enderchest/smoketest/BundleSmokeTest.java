package com.github.sharpiro.enderchest.smoketest;

import com.mojang.authlib.GameProfile;
import java.util.UUID;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.minecraft.server.level.ClientInformation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.BundleContents;

/** Runs only in the disposable integration-test server, never in the shipped JAR. */
public final class BundleSmokeTest implements ModInitializer {
    @Override
    public void onInitialize() {
        ServerLifecycleEvents.SERVER_STARTED.register(server -> {
            ServerPlayer player = new ServerPlayer(
                server, server.overworld(), new GameProfile(UUID.randomUUID(), "BundleSmoke"),
                ClientInformation.createDefault()
            );

            verify(Items.ENDER_CHEST, 1, false, player);
            verify(Items.ENDER_CHEST, 64, false, player);
            verify(Items.SHULKER_BOX, 1, false, player);
            verify(Items.RED_SHULKER_BOX, 1, false, player);
            verify(Items.STONE, 64, true, player);
            verify(Items.CHEST, 1, true, player);
            verify(Items.BUNDLE, 1, true, player);
            if (!Items.ENDER_CHEST.canFitInsideContainerItems()) {
                throw new AssertionError("Ender Chest eligibility changed outside bundles");
            }

            System.out.println("BUNDLE SMOKE TESTS PASSED");
        });
    }

    private static void verify(Item item, int count, boolean fits, ServerPlayer player) {
        int expected = fits ? count : 0;
        ItemStack stack = new ItemStack(item, count);
        if (BundleContents.canItemBeInBundle(stack) != fits) {
            throw new AssertionError("Incorrect bundle eligibility: " + item);
        }

        // Cursor item inserted into a bundle.
        BundleContents.Mutable direct = new BundleContents.Mutable(BundleContents.EMPTY);
        int inserted = direct.tryInsert(stack);
        checkInsertion(item, count, expected, inserted, stack.getCount(), direct);

        // Bundle used on an inventory slot.
        SimpleContainer inventory = new SimpleContainer(new ItemStack(item, count));
        Slot slot = new Slot(inventory, 0, 0, 0);
        BundleContents.Mutable transfer = new BundleContents.Mutable(BundleContents.EMPTY);
        int moved = transfer.tryTransfer(slot, player);
        checkInsertion(item, count, expected, moved, slot.getItem().getCount(), transfer);

        System.out.println("BUNDLE PASS: " + item + " x" + count
            + " direct=" + inserted + " slot=" + moved);
    }

    private static void checkInsertion(
        Item item, int count, int expected, int inserted, int remaining,
        BundleContents.Mutable bundle
    ) {
        if (inserted != expected || remaining != count - expected
            || bundle.toImmutable().isEmpty() != (expected == 0)) {
            throw new AssertionError("Incorrect bundle insertion: " + item
                + " expected=" + expected + " inserted=" + inserted + " remaining=" + remaining);
        }
    }
}
