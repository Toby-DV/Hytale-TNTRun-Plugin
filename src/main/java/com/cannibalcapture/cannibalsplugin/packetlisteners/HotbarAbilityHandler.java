package com.cannibalcapture.cannibalsplugin.packetlisteners;

import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.protocol.InteractionType;
import com.hypixel.hytale.protocol.Packet;
import com.hypixel.hytale.protocol.packets.interaction.SyncInteractionChain;
import com.hypixel.hytale.protocol.packets.interaction.SyncInteractionChains;
import com.hypixel.hytale.protocol.packets.inventory.SetActiveSlot;
import com.hypixel.hytale.protocol.packets.inventory.UpdatePlayerInventory;
import com.hypixel.hytale.server.core.command.system.CommandManager;
import com.hypixel.hytale.server.core.entity.entities.Player;
import com.hypixel.hytale.server.core.inventory.Inventory;
import com.hypixel.hytale.server.core.io.adapter.PlayerPacketFilter;
import com.hypixel.hytale.server.core.io.adapter.PlayerPacketWatcher;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.world.World;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;

public class HotbarAbilityHandler implements PlayerPacketFilter {
    private static final int ABILITY_SLOT = 8;

    @Override
    public boolean test(PlayerRef playerRef, Packet packet) {
        // filter for relevant packets
        if (!(packet instanceof SyncInteractionChains syncPacket)) {
            return false;
        }
        //
        for (SyncInteractionChain chain : syncPacket.updates) {
            if (chain.interactionType == InteractionType.SwapFrom
                    && chain.data != null
                    && chain.data.targetSlot == ABILITY_SLOT
                    && chain.initial
            ) {
                int originalSlot = chain.activeHotbarSlot;
                handleAbilityTrigger(playerRef, originalSlot);
                return true;
            }
        }
        return false;
    }

    private void handleAbilityTrigger(PlayerRef playerRef, int originalSlot) {
        Ref<EntityStore> entityRef = playerRef.getReference();
        if (entityRef == null || !entityRef.isValid()) {
            return;
        }

        Store<EntityStore> store = entityRef.getStore();
        World world = store.getExternalData().getWorld();

        world.execute(() -> {
            Player playerComponent = store.getComponent(entityRef, Player.getComponentType());
            // Update server-side state
            playerComponent.getInventory().setActiveHotbarSlot((byte) originalSlot);
            // Send packet to force client to the correct slot
            SetActiveSlot setActiveSlotPacket = new SetActiveSlot(
                    Inventory.HOTBAR_SECTION_ID,  // -1 indicates the hotbar
                    originalSlot                   // The slot index to select
            );
            playerRef.getPacketHandler().write(setActiveSlotPacket);


            if (playerComponent == null) {
                return;
            }

            CommandManager.get().handleCommand(playerRef, "vanish");

        });

    }
}
