package com.cannibalcapture.cannibalsplugin.commands;

import com.cannibalcapture.cannibalsplugin.ArenaBoundsRegistry;
import com.cannibalcapture.cannibalsplugin.InstanceHandler;
import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.server.core.command.system.CommandContext;
import com.hypixel.hytale.server.core.command.system.arguments.system.OptionalArg;
import com.hypixel.hytale.server.core.command.system.arguments.system.RequiredArg;
import com.hypixel.hytale.server.core.command.system.arguments.types.ArgTypes;
import com.hypixel.hytale.server.core.command.system.basecommands.CommandBase;
import com.hypixel.hytale.server.core.universe.world.World;
import org.joml.Vector3i;
import org.jspecify.annotations.NonNull;

public class SetResetAreaCommand extends CommandBase {
    private final RequiredArg<String> idArg;
    private final RequiredArg<Integer> x1Arg;
    private final RequiredArg<Integer> y1Arg;
    private final RequiredArg<Integer> z1Arg;
    private final RequiredArg<Integer> x2Arg;
    private final RequiredArg<Integer> y2Arg;
    private final RequiredArg<Integer> z2Arg;
    private final OptionalArg<String> blockTypeIdArg;

    public SetResetAreaCommand() {
        super("setResetArea", "Remembers the floor blocks in a box as the reset state for this instance's map");
        this.idArg = this.withRequiredArg("id", "The identifier of a running instance using the target map", ArgTypes.STRING);
        this.x1Arg = this.withRequiredArg("x1", "First corner X", ArgTypes.INTEGER);
        this.y1Arg = this.withRequiredArg("y1", "First corner Y", ArgTypes.INTEGER);
        this.z1Arg = this.withRequiredArg("z1", "First corner Z", ArgTypes.INTEGER);
        this.x2Arg = this.withRequiredArg("x2", "Second corner X", ArgTypes.INTEGER);
        this.y2Arg = this.withRequiredArg("y2", "Second corner Y", ArgTypes.INTEGER);
        this.z2Arg = this.withRequiredArg("z2", "Second corner Z", ArgTypes.INTEGER);
        this.blockTypeIdArg = this.withOptionalArg("blockTypeId", "Fill every floor block with this one type instead of keeping the blocks as they currently are", ArgTypes.STRING);
    }

    @Override
    protected void executeSync(@NonNull CommandContext ctx) {
        String id = idArg.get(ctx);
        String mapName = InstanceHandler.get().getFileName(id);
        World instanceWorld = InstanceHandler.get().getInstance(id);

        if (mapName == null || instanceWorld == null) {
            ctx.sender().sendMessage(Message.raw("No instance found with id " + id));
            return;
        }

        Vector3i corner1 = new Vector3i(x1Arg.get(ctx), y1Arg.get(ctx), z1Arg.get(ctx));
        Vector3i corner2 = new Vector3i(x2Arg.get(ctx), y2Arg.get(ctx), z2Arg.get(ctx));
        String explicitBlockTypeId = blockTypeIdArg.provided(ctx) ? blockTypeIdArg.get(ctx) : null;

        ArenaBoundsRegistry.get().setBounds(mapName, corner1, corner2, instanceWorld, explicitBlockTypeId);
        ctx.sender().sendMessage(Message.raw("Reset area for map " + mapName + " configured"));
    }
}
