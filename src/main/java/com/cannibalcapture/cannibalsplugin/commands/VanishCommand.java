
package com.cannibalcapture.cannibalsplugin.commands;

import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.server.core.command.system.CommandContext;
import com.hypixel.hytale.server.core.command.system.basecommands.AbstractPlayerCommand;
import com.hypixel.hytale.server.core.entity.UUIDComponent;
import com.hypixel.hytale.server.core.entity.entities.Player;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.world.World;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;

import javax.annotation.Nonnull;

public class VanishCommand extends AbstractPlayerCommand {
    private static boolean vanished = false;

    public VanishCommand() {
        super("vanish", "Vanishes the user");
    }

    @Override
    protected void execute(@Nonnull CommandContext commandContext, @Nonnull Store<EntityStore> store, @Nonnull Ref<EntityStore> ref, @Nonnull PlayerRef playerRef, @Nonnull World world) {
        Player player = store.getComponent(ref, Player.getComponentType());
        UUIDComponent component = store.getComponent(ref, UUIDComponent.getComponentType());

//        if(vanished) {
//            playerRef.getHiddenPlayersManager().showPlayer(component.getUuid());
//            player.sendMessage(Message.raw(player.getDisplayName() + " is now unvanished!"));
//            vanished = false;
//            return;
//        }

        playerRef.getHiddenPlayersManager().hidePlayer(component.getUuid());
        playerRef.sendMessage(Message.raw(playerRef.getUsername() + " is now vanished!"));
        vanished = true;
    }
}
