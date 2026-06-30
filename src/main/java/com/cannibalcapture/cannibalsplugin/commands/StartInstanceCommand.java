package com.cannibalcapture.cannibalsplugin.commands;

import com.cannibalcapture.cannibalsplugin.InstanceHandler;
import com.hypixel.hytale.builtin.instances.InstancesPlugin;
import com.hypixel.hytale.math.vector.Transform;
import com.hypixel.hytale.server.core.command.system.CommandContext;
import com.hypixel.hytale.server.core.command.system.arguments.system.RequiredArg;
import com.hypixel.hytale.server.core.command.system.arguments.types.ArgTypes;
import com.hypixel.hytale.server.core.command.system.basecommands.CommandBase;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.Universe;
import com.hypixel.hytale.server.core.universe.world.World;
import com.hypixel.hytale.server.core.universe.world.spawn.ISpawnProvider;

import java.util.UUID;

public class StartInstanceCommand extends CommandBase {
    private final RequiredArg<String> idArg;
    private final RequiredArg<String> fileNameArg;
    public StartInstanceCommand() {
        super("startInstance", "Generates an instance with downvault loaded.");
        this.fileNameArg = this.withRequiredArg("fileName", "Used to generate the instance", ArgTypes.STRING);
        this.idArg = this.withRequiredArg("id", "An identifier for the instance", ArgTypes.STRING);
    }

    public void executeSync(CommandContext ctx) {
        InstancesPlugin plugin = InstancesPlugin.get();
        UUID playerUUID = ctx.sender().getUuid();
        PlayerRef playerRef = Universe.get().getPlayer(playerUUID);
        World world = Universe.get().getWorld(playerRef.getWorldUuid());

        ISpawnProvider spawnProvider = world.getWorldConfig().getSpawnProvider();
        Transform returnPoint = spawnProvider != null ? spawnProvider.getSpawnPoint(world, playerRef.getUuid()): new Transform();

        InstanceHandler.get().startWorld(world, returnPoint, idArg.get(ctx), fileNameArg.get(ctx));
    }
}
