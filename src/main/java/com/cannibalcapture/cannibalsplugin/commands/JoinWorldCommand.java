package com.cannibalcapture.cannibalsplugin.commands;

import com.cannibalcapture.cannibalsplugin.InstanceHandler;
import com.hypixel.hytale.builtin.instances.InstancesPlugin;
import com.hypixel.hytale.protocol.packets.player.JoinWorld;
import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.server.core.command.system.CommandContext;
import com.hypixel.hytale.server.core.command.system.arguments.system.RequiredArg;
import com.hypixel.hytale.server.core.command.system.arguments.types.ArgTypes;
import com.hypixel.hytale.server.core.command.system.basecommands.CommandBase;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.Universe;
import com.hypixel.hytale.server.core.universe.world.World;
import org.jspecify.annotations.NonNull;

import java.util.Map;
import java.util.UUID;

public class JoinWorldCommand extends CommandBase {
    private final RequiredArg<String> worldName;
    public JoinWorldCommand() {
        super("joinInstance", "Join an instance");
        this.worldName = this.withRequiredArg("name", "The name of the instance", ArgTypes.STRING);
    }

    @Override
    protected void executeSync(@NonNull CommandContext ctx) {
        Map<String, World> worldsMap = Universe.get().getWorlds();
        UUID playerUUID = ctx.sender().getUuid();
        PlayerRef playerRef = Universe.get().getPlayer(playerUUID);
        World world = Universe.get().getWorld(playerRef.getWorldUuid());
        World instanceWorld = InstanceHandler.get().getInstance(worldName.get(ctx));

        world.execute(() -> {
            InstancesPlugin.teleportPlayerToInstance(playerRef.getReference(), playerRef.getReference().getStore(), instanceWorld, null);
            Universe.get().sendMessage(Message.raw("Sent player to" + instanceWorld.getName()));
        });
    }
}
