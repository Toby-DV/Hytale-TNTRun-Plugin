package com.cannibalcapture.cannibalsplugin.packetlisteners;

import com.hypixel.hytale.logger.HytaleLogger;
import com.hypixel.hytale.protocol.Packet;
import com.hypixel.hytale.protocol.packets.inventory.SmartMoveItemStack;
import com.hypixel.hytale.protocol.packets.inventory.UpdatePlayerInventory;
import com.hypixel.hytale.server.core.io.adapter.PlayerPacketFilter;
import com.hypixel.hytale.server.core.io.adapter.PlayerPacketWatcher;
import com.hypixel.hytale.server.core.universe.PlayerRef;

public class ArmourAbilityHandler implements PlayerPacketFilter {
    private static final HytaleLogger LOGGER = HytaleLogger.forEnclosingClass();

    @Override
    public boolean test(PlayerRef playerRef, Packet packet) {
        // filter for relevant packets
        if (!(packet instanceof SmartMoveItemStack moveItemStack)) {
            return false;
        }

        LOGGER.atInfo().log("toString :" + packet.toString());
        LOGGER.atInfo().log(String.valueOf("moveType: " + moveItemStack.moveType + "\nquantity: " + moveItemStack.quantity +
                "\nfromSlotID: " + moveItemStack.fromSlotId + "\nfromSectionID: " + moveItemStack.fromSectionId));
        return false;

//        for (SyncInteractionChain chain : syncPacket.updates) {
//            if (chain.interactionType == InteractionType.SwapFrom
//                    && chain.data != null
//                    && chain.data.targetSlot == ABILITY_SLOT
//                    && chain.initial
//            ) {
//                int originalSlot = chain.activeHotbarSlot;
//                handleAbilityTrigger(playerRef, originalSlot);
//                return true;
//            }
//        }
//        return false;
    }

}
