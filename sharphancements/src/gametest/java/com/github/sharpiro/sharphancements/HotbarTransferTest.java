package com.github.sharpiro.sharphancements;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestServerContext;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Items;

@SuppressWarnings("UnstableApiUsage")
public class HotbarTransferTest implements FabricClientGameTest {
    @Override
    public void runTest(ClientGameTestContext context) {
        context.runOnClient(client -> {
            var binding = java.util.Arrays.stream(client.options.keyMappings)
                    .filter(key -> key.getName().equals("key.sharphancements.store_item"))
                    .findFirst().orElseThrow();
            if (!binding.isUnbound()) {
                throw new AssertionError("Store Held Item must default to unbound");
            }
            binding.setKey(InputConstants.getKey("key.keyboard.g"));
            KeyMapping.resetMapping();
        });
        try (var world = context.worldBuilder().create()) {
            var server = world.getServer();
            server.runOnServer(s -> BlastResistanceChecks.verify(s.overworld()));
            server.runCommand("gamemode survival @p");
            server.runCommand("clear @p");
            server.runCommand("item replace entity @p hotbar.2 with minecraft:diamond 17");
            server.runCommand("item replace entity @p inventory.0 with minecraft:stone 64");
            context.waitFor(client -> client.player != null && client.mouseHandler.isMouseGrabbed()
                    && client.player.getInventory().getItem(2).getCount() == 17
                    && client.player.getInventory().getItem(9).is(Items.STONE));
            context.getInput().pressKey(InputConstants.KEY_3);
            context.waitFor(client -> client.player.getInventory().getSelectedSlot() == 2);

            // The first main-inventory slot is occupied, so the whole stack goes to the second.
            context.getInput().pressKey(InputConstants.KEY_G);
            context.waitFor(client -> client.player.getInventory().getItem(2).isEmpty()
                    && client.player.getInventory().getItem(10).is(Items.DIAMOND));
            context.waitTicks(5);
            check(server, inv -> inv.getSelectedSlot() == 2 && inv.getItem(2).isEmpty()
                    && inv.getItem(9).is(Items.STONE)
                    && inv.getItem(10).is(Items.DIAMOND) && inv.getItem(10).getCount() == 17,
                    "whole stack moves to first empty main slot on server");

            // Empty selected hotbar slot is a no-op.
            context.getInput().pressKey(InputConstants.KEY_G);
            context.waitTicks(3);
            check(server, inv -> inv.getItem(2).isEmpty() && inv.getItem(10).getCount() == 17
                    && inv.getItem(11).isEmpty(), "empty hotbar does nothing");

            // Main inventory full, but other hotbar slots free: don't move or drop anything.
            for (int slot = 0; slot < 27; slot++) {
                server.runCommand("item replace entity @p inventory." + slot + " with minecraft:stone 64");
            }
            server.runCommand("item replace entity @p hotbar.2 with minecraft:diamond 7");
            context.waitFor(client -> client.player.getInventory().getItem(35).is(Items.STONE)
                    && client.player.getInventory().getItem(2).getCount() == 7);
            context.getInput().pressKey(InputConstants.KEY_G);
            context.waitTicks(5);
            check(server, inv -> inv.getItem(2).is(Items.DIAMOND) && inv.getItem(2).getCount() == 7
                    && inv.getItem(0).isEmpty(), "full main inventory leaves held stack intact");

            // No transfer while an inventory screen is open.
            server.runCommand("item replace entity @p inventory.0 with minecraft:air");
            context.waitFor(client -> client.player.getInventory().getItem(9).isEmpty());
            context.getInput().pressKey(InputConstants.KEY_E);
            context.waitForScreen(InventoryScreen.class);
            context.getInput().pressKey(InputConstants.KEY_G);
            context.waitTicks(3);
            check(server, inv -> inv.getItem(2).getCount() == 7 && inv.getItem(9).isEmpty(),
                    "open inventory screen does not transfer");
            context.getInput().pressKey(InputConstants.KEY_ESCAPE);
            context.waitForScreen(null);
        }
    }

    private static void check(TestServerContext server, java.util.function.Predicate<Inventory> predicate, String label) {
        if (!server.computeOnServer(s -> predicate.test(s.getPlayerList().getPlayers().getFirst().getInventory()))) {
            throw new AssertionError(label);
        }
    }
}
