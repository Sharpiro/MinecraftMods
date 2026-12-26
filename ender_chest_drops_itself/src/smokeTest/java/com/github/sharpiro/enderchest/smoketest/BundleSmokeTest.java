package com.github.sharpiro.enderchest.smoketest;

import com.mojang.authlib.GameProfile;
import java.util.UUID;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.minecraft.server.level.ClientInformation;
import net.minecraft.server.level.ServerPlayer;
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
            verifyLegacyColoredShulker(player);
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
        BundleContents.Mutable direct = emptyBundle();
        int inserted = direct.tryInsert(stack);
        checkInsertion(item, count, expected, inserted, stack.getCount(), direct);

        // Bundle used on an inventory slot.
        Slot slot = player.inventoryMenu.getSlot(9);
        slot.set(new ItemStack(item, count));
        BundleContents.Mutable transfer = emptyBundle();
        int moved = transfer.tryTransfer(slot, player);
        checkInsertion(item, count, expected, moved, slot.getItem().getCount(), transfer);
        slot.set(ItemStack.EMPTY);

        System.out.println("BUNDLE PASS: " + item + " x" + count
            + " direct=" + inserted + " slot=" + moved);
    }

    // 26.3 changed the empty mutable bundle constructor. This compatibility
    // code belongs to the test harness only; the shipped mixin is unchanged.
    private static BundleContents.Mutable emptyBundle() {
        try {
            return BundleContents.Mutable.class.getConstructor().newInstance();
        } catch (NoSuchMethodException legacy) {
            return new BundleContents.Mutable(BundleContents.EMPTY);
        } catch (ReflectiveOperationException e) {
            throw new AssertionError("Could not construct an empty bundle", e);
        }
    }

    // 26.2 consolidated colored shulker items. The common shulker item above
    // covers the newer versions; also check a distinct colored item on 26.1.
    private static void verifyLegacyColoredShulker(ServerPlayer player) {
        try {
            Item red = (Item) Items.class.getField("RED_SHULKER_BOX").get(null);
            verify(red, 1, false, player);
        } catch (NoSuchFieldException newer) {
            // No separate red shulker-box item on this version.
        } catch (ReflectiveOperationException e) {
            throw new AssertionError("Could not access red shulker box", e);
        }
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
