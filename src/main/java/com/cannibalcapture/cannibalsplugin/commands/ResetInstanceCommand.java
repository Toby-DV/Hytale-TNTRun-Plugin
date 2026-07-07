package com.cannibalcapture.cannibalsplugin.commands;

import com.cannibalcapture.cannibalsplugin.ArenaBoundsRegistry;
import com.cannibalcapture.cannibalsplugin.InstanceHandler;
import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.server.core.command.system.CommandContext;
import com.hypixel.hytale.server.core.command.system.arguments.system.RequiredArg;
import com.hypixel.hytale.server.core.command.system.arguments.types.ArgTypes;
import com.hypixel.hytale.server.core.command.system.basecommands.CommandBase;
import com.hypixel.hytale.server.core.universe.world.World;
import org.jspecify.annotations.NonNull;

public class ResetInstanceCommand extends CommandBase {
    private final RequiredArg<String> idArg;

    public ResetInstanceCommand() {
        super("resetInstance", "Restores an instance's arena floor to its map's configured state");
        this.idArg = this.withRequiredArg("id", "The identifier of the instance", ArgTypes.STRING);
    }

    @Override
    protected void executeSync(@NonNull CommandContext ctx) {
        String id = idArg.get(ctx);
        World instanceWorld = InstanceHandler.get().getInstance(id);

        if (instanceWorld == null) {
            ctx.sender().sendMessage(Message.raw("No instance found with id " + id));
            return;
        }

        String mapName = InstanceHandler.get().getFileName(id);
        if (ArenaBoundsRegistry.get().getBounds(mapName) == null) {
            ctx.sender().sendMessage(Message.raw("No reset area configured for map " + mapName + " - use /setResetArea first"));
            return;
        }

        ArenaBoundsRegistry.get().resetArena(instanceWorld, mapName);
        ctx.sender().sendMessage(Message.raw("Reset arena floor for " + id));
    }
}
