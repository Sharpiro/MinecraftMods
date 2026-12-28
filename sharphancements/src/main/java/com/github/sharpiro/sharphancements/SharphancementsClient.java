package com.github.sharpiro.sharphancements;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.InventoryMenu;

public class SharphancementsClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        var category = KeyMapping.Category.register(Identifier.fromNamespaceAndPath("sharphancements", "general"));
        var storeItem = KeyMappingHelper.registerKeyMapping(
                new KeyMapping("key.sharphancements.store_item", InputConstants.UNKNOWN.getValue(), category));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (storeItem.consumeClick()) {
                storeHeldItem(client);
            }
        });
    }

    private static void storeHeldItem(Minecraft client) {
        var player = client.player;
        if (player == null || client.gameMode == null || !client.mouseHandler.isMouseGrabbed()
                || player.isSpectator() || player.containerMenu != player.inventoryMenu
                || player.getInventory().getSelectedItem().isEmpty()) {
            return;
        }

        var menu = player.inventoryMenu;
        for (int slot = InventoryMenu.INV_SLOT_START; slot < InventoryMenu.INV_SLOT_END; slot++) {
            if (!menu.getSlot(slot).hasItem()) {
                client.gameMode.handleContainerInput(menu.containerId, slot,
                        player.getInventory().getSelectedSlot(), ContainerInput.SWAP, player);
                return;
            }
        }
    }
}
