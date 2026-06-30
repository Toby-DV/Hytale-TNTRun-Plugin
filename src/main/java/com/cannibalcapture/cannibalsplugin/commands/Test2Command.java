package com.cannibalcapture.cannibalsplugin.commands;

import com.hypixel.hytale.builtin.buildertools.utils.PasteToolUtil;
import com.hypixel.hytale.server.core.command.system.CommandContext;
import com.hypixel.hytale.server.core.command.system.basecommands.CommandBase;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.Universe;

import java.util.UUID;

public class Test2Command extends CommandBase {
    public Test2Command() {
        super("test2", "test command 2");

    }

    public void executeSync(CommandContext ctx) {
        UUID playerUUID = ctx.sender().getUuid();
        PlayerRef playerRef = Universe.get().getPlayer(playerUUID);
        String worldName = Universe.get().getWorld(playerRef.getWorldUuid()).getName();
        
        Universe.get().loadWorld(worldName);
    }
}
