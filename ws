[1mdiff --git a/build.gradle.kts b/build.gradle.kts[m
[1mindex 5b8d2ee..7e1af9d 100644[m
[1m--- a/build.gradle.kts[m
[1m+++ b/build.gradle.kts[m
[36m@@ -26,7 +26,7 @@[m [mdependencies {[m
 tasks.register<Sync>("syncMod") {[m
 //    from (layout.buildDirectory.dir(""))[m
     from ("build/libs/CannibalsPlugin-0.1.0.jar")[m
[31m-    into ("C:/Users/DELL/Desktop/DevelopmentServer/mods")[m
[32m+[m[32m    into ("C:/Users/tobyd/PC/Desktop/DevelopmentServer/Server/mods")[m
 }[m
 tasks.named("build") {finalizedBy("syncMod")}[m
 [m
[1mdiff --git a/src/main/java/com/cannibalcapture/cannibalsplugin/CannibalsPlugin.java b/src/main/java/com/cannibalcapture/cannibalsplugin/CannibalsPlugin.java[m
[1mindex 143c6b2..a9eb6e8 100644[m
[1m--- a/src/main/java/com/cannibalcapture/cannibalsplugin/CannibalsPlugin.java[m
[1m+++ b/src/main/java/com/cannibalcapture/cannibalsplugin/CannibalsPlugin.java[m
[36m@@ -1,22 +1,25 @@[m
 package com.cannibalcapture.cannibalsplugin;[m
 [m
[31m-import com.cannibalcapture.cannibalsplugin.commands.ModdedCommand;[m
[31m-import com.cannibalcapture.cannibalsplugin.commands.VanishCommand;[m
[31m-import com.cannibalcapture.cannibalsplugin.commands.TestUICommand;[m
[31m-import com.cannibalcapture.cannibalsplugin.commands.UnvanishCommand;[m
[32m+[m[32mimport com.cannibalcapture.cannibalsplugin.commands.*;[m
 import com.cannibalcapture.cannibalsplugin.events.ModdedEvent;[m
 import com.cannibalcapture.cannibalsplugin.events.OnPlayerChatEvent;[m
[32m+[m[32mimport com.cannibalcapture.cannibalsplugin.packetlisteners.ArmourAbilityHandler;[m
 import com.cannibalcapture.cannibalsplugin.packetlisteners.HotbarAbilityHandler;[m
[32m+[m[32mimport com.cannibalcapture.cannibalsplugin.packetlisteners.PlayerPacketTracker;[m
 import com.hypixel.hytale.logger.HytaleLogger;[m
[32m+[m[32mimport com.hypixel.hytale.protocol.packets.player.JoinWorld;[m
[32m+[m[32mimport com.hypixel.hytale.server.core.entity.entities.Player;[m
 import com.hypixel.hytale.server.core.event.events.player.PlayerChatEvent;[m
 import com.hypixel.hytale.server.core.event.events.player.PlayerReadyEvent;[m
 import com.hypixel.hytale.server.core.io.adapter.PacketAdapters;[m
 import com.hypixel.hytale.server.core.io.adapter.PacketFilter;[m
[32m+[m[32mimport com.hypixel.hytale.server.core.io.adapter.PacketWatcher;[m
 import com.hypixel.hytale.server.core.plugin.JavaPlugin;[m
 import com.hypixel.hytale.server.core.plugin.JavaPluginInit;[m
 [m
 public class CannibalsPlugin extends JavaPlugin {[m
     private PacketFilter inboundFilter;[m
[32m+[m[32m    private PacketFilter inboundWatcher;[m
     private static final HytaleLogger LOGGER = HytaleLogger.forEnclosingClass();[m
 [m
     public CannibalsPlugin(JavaPluginInit init) {[m
[36m@@ -33,6 +36,8 @@[m [mpublic class CannibalsPlugin extends JavaPlugin {[m
         this.getCommandRegistry().registerCommand(new TestUICommand());[m
         this.getCommandRegistry().registerCommand(new UnvanishCommand());[m
         this.getCommandRegistry().registerCommand(new VanishCommand());[m
[32m+[m[32m        this.getCommandRegistry().registerCommand(new JoinWorldCommand());[m
[32m+[m[32m        this.getCommandRegistry().registerCommand(new StartInstanceCommand());[m
         this.getEventRegistry().registerGlobal(PlayerReadyEvent.class, ModdedEvent::onPlayerReady);[m
         this.getEventRegistry().registerGlobal(PlayerChatEvent.class, OnPlayerChatEvent::onPlayerChat);[m
     }[m
[36m@@ -42,5 +47,8 @@[m [mpublic class CannibalsPlugin extends JavaPlugin {[m
         if (inboundFilter != null) {[m
             PacketAdapters.deregisterInbound(inboundFilter);[m
         }[m
[32m+[m[32m        if (inboundWatcher != null) {[m
[32m+[m[32m            PacketAdapters.deregisterInbound(inboundWatcher);[m
[32m+[m[32m        }[m
     }[m
 }[m
[1mdiff --git a/src/main/java/com/cannibalcapture/cannibalsplugin/InstanceHandler.java b/src/main/java/com/cannibalcapture/cannibalsplugin/InstanceHandler.java[m
[1mnew file mode 100644[m
[1mindex 0000000..cc673ba[m
[1m--- /dev/null[m
[1m+++ b/src/main/java/com/cannibalcapture/cannibalsplugin/InstanceHandler.java[m
[36m@@ -0,0 +1,41 @@[m
[32m+[m[32mpackage com.cannibalcapture.cannibalsplugin;[m
[32m+[m
[32m+[m[32mimport com.hypixel.hytale.builtin.instances.InstancesPlugin;[m
[32m+[m[32mimport com.hypixel.hytale.math.vector.Transform;[m
[32m+[m[32mimport com.hypixel.hytale.server.core.Message;[m
[32m+[m[32mimport com.hypixel.hytale.server.core.command.system.arguments.system.RequiredArg;[m
[32m+[m[32mimport com.hypixel.hytale.server.core.universe.Universe;[m
[32m+[m[32mimport com.hypixel.hytale.server.core.universe.world.World;[m
[32m+[m
[32m+[m[32mimport java.util.ArrayList;[m
[32m+[m[32mimport java.util.HashMap;[m
[32m+[m[32mimport java.util.Map;[m
[32m+[m
[32m+[m[32mpublic class InstanceHandler {[m
[32m+[m[32m    private static InstanceHandler single_instance = null;[m
[32m+[m[32m    private HashMap<String, World> instancesMap;[m
[32m+[m[32m    private InstanceHandler() {[m
[32m+[m[32m        this.instancesMap = new HashMap<String, World>();[m
[32m+[m[32m    }[m
[32m+[m
[32m+[m[32m    public static InstanceHandler get() {[m
[32m+[m[32m        if(single_instance == null) {[m
[32m+[m[32m            single_instance = new InstanceHandler();[m
[32m+[m[32m        }[m
[32m+[m[32m        return single_instance;[m
[32m+[m[32m    }[m
[32m+[m
[32m+[m[32m    public World getInstance(String s) {[m
[32m+[m[32m        return instancesMap.get(s);[m
[32m+[m[32m    }[m
[32m+[m
[32m+[m[32m    public void startWorld(World world, Transform returnPoint, String id, String fileName) {[m
[32m+[m
[32m+[m[32m        world.execute(() -> {[m
[32m+[m[32m            World instanceWorld = InstancesPlugin.get().spawnInstance(fileName, world, returnPoint).join();[m
[32m+[m[32m            Universe.get().sendMessage(Message.raw("Instance of" + instanceWorld.getName() + "has been started"));[m
[32m+[m[32m            instancesMap.put(id, instanceWorld);[m
[32m+[m[32m        });[m
[32m+[m[32m    }[m
[32m+[m
[32m+[m[32m}[m
[1mdiff --git a/src/main/java/com/cannibalcapture/cannibalsplugin/commands/JoinWorldCommand.java b/src/main/java/com/cannibalcapture/cannibalsplugin/commands/JoinWorldCommand.java[m
[1mnew file mode 100644[m
[1mindex 0000000..1173123[m
[1m--- /dev/null[m
[1m+++ b/src/main/java/com/cannibalcapture/cannibalsplugin/commands/JoinWorldCommand.java[m
[36m@@ -0,0 +1,39 @@[m
[32m+[m[32mpackage com.cannibalcapture.cannibalsplugin.commands;[m
[32m+[m
[32m+[m[32mimport com.cannibalcapture.cannibalsplugin.InstanceHandler;[m
[32m+[m[32mimport com.hypixel.hytale.builtin.instances.InstancesPlugin;[m
[32m+[m[32mimport com.hypixel.hytale.protocol.packets.player.JoinWorld;[m
[32m+[m[32mimport com.hypixel.hytale.server.core.Message;[m
[32m+[m[32mimport com.hypixel.hytale.server.core.command.system.CommandContext;[m
[32m+[m[32mimport com.hypixel.hytale.server.core.command.system.arguments.system.RequiredArg;[m
[32m+[m[32mimport com.hypixel.hytale.server.core.command.system.arguments.types.ArgTypes;[m
[32m+[m[32mimport com.hypixel.hytale.server.core.command.system.basecommands.CommandBase;[m
[32m+[m[32mimport com.hypixel.hytale.server.core.universe.PlayerRef;[m
[32m+[m[32mimport com.hypixel.hytale.server.core.universe.Universe;[m
[32m+[m[32mimport com.hypixel.hytale.server.core.universe.world.World;[m
[32m+[m[32mimport org.jspecify.annotations.NonNull;[m
[32m+[m
[32m+[m[32mimport java.util.Map;[m
[32m+[m[32mimport java.util.UUID;[m
[32m+[m
[32m+[m[32mpublic class JoinWorldCommand extends CommandBase {[m
[32m+[m[32m    private final RequiredArg<String> worldName;[m
[32m+[m[32m    public JoinWorldCommand() {[m
[32m+[m[32m        super("joinInstance", "Join an instance");[m
[32m+[m[32m        this.worldName = this.withRequiredArg("name", "The name of the instance", ArgTypes.STRING);[m
[32m+[m[32m    }[m
[32m+[m
[32m+[m[32m    @Override[m
[32m+[m[32m    protected void executeSync(@NonNull CommandContext ctx) {[m
[32m+[m[32m        Map<String, World> worldsMap = Universe.get().getWorlds();[m
[32m+[m[32m        UUID playerUUID = ctx.sender().getUuid();[m
[32m+[m[32m        PlayerRef playerRef = Universe.get().getPlayer(playerUUID);[m
[32m+[m[32m        World world = Universe.get().getWorld(playerRef.getWorldUuid());[m
[32m+[m[32m        World instanceWorld = InstanceHandler.get().getInstance(worldName.get(ctx));[m
[32m+[m
[32m+[m[32m        world.execute(() -> {[m
[32m+[m[32m            InstancesPlugin.teleportPlayerToInstance(playerRef.getReference(), playerRef.getReference().getStore(), instanceWorld, null);[m
[32m+[m[32m            Universe.get().sendMessage(Message.raw("Sent player to" + instanceWorld.getName()));[m
[32m+[m[32m        });[m
[32m+[m[32m    }[m
[32m+[m[32m}[m
[1mdiff --git a/src/main/java/com/cannibalcapture/cannibalsplugin/commands/ModdedCommand.java b/src/main/java/com/cannibalcapture/cannibalsplugin/commands/ModdedCommand.java[m
[1mindex e451829..4b7e146 100644[m
[1m--- a/src/main/java/com/cannibalcapture/cannibalsplugin/commands/ModdedCommand.java[m
[1m+++ b/src/main/java/com/cannibalcapture/cannibalsplugin/commands/ModdedCommand.java[m
[36m@@ -1,6 +1,7 @@[m
 [m
 package com.cannibalcapture.cannibalsplugin.commands;[m
 import com.hypixel.hytale.component.Store;[m
[32m+[m[32mimport com.hypixel.hytale.logger.HytaleLogger;[m
 import com.hypixel.hytale.server.core.Message;[m
 import com.hypixel.hytale.server.core.command.system.basecommands.AbstractPlayerCommand;[m
 import com.hypixel.hytale.server.core.entity.UUIDComponent;[m
[1mdiff --git a/src/main/java/com/cannibalcapture/cannibalsplugin/commands/StartInstanceCommand.java b/src/main/java/com/cannibalcapture/cannibalsplugin/commands/StartInstanceCommand.java[m
[1mnew file mode 100644[m
[1mindex 0000000..272e315[m
[1m--- /dev/null[m
[1m+++ b/src/main/java/com/cannibalcapture/cannibalsplugin/commands/StartInstanceCommand.java[m
[36m@@ -0,0 +1,37 @@[m
[32m+[m[32mpackage com.cannibalcapture.cannibalsplugin.commands;[m
[32m+[m
[32m+[m[32mimport com.cannibalcapture.cannibalsplugin.InstanceHandler;[m
[32m+[m[32mimport com.hypixel.hytale.builtin.instances.InstancesPlugin;[m
[32m+[m[32mimport com.hypixel.hytale.math.vector.Transform;[m
[32m+[m[32mimport com.hypixel.hytale.server.core.command.system.CommandContext;[m
[32m+[m[32mimport com.hypixel.hytale.server.core.command.system.arguments.system.RequiredArg;[m
[32m+[m[32mimport com.hypixel.hytale.server.core.command.system.arguments.types.ArgTypes;[m
[32m+[m[32mimport com.hypixel.hytale.server.core.command.system.basecommands.CommandBase;[m
[32m+[m[32mimport com.hypixel.hytale.server.core.universe.PlayerRef;[m
[32m+[m[32mimport com.hypixel.hytale.server.core.universe.Universe;[m
[32m+[m[32mimport com.hypixel.hytale.server.core.universe.world.World;[m
[32m+[m[32mimport com.hypixel.hytale.server.core.universe.world.spawn.ISpawnProvider;[m
[32m+[m
[32m+[m[32mimport java.util.UUID;[m
[32m+[m
[32m+[m[32mpublic class StartInstanceCommand extends CommandBase {[m
[32m+[m[32m    private final RequiredArg<String> idArg;[m
[32m+[m[32m    private final RequiredArg<String> fileNameArg;[m
[32m+[m[32m    public StartInstanceCommand() {[m
[32m+[m[32m        super("startInstance", "Generates an instance with downvault loaded.");[m
[32m+[m[32m        this.fileNameArg = this.withRequiredArg("fileName", "Used to generate the instance", ArgTypes.STRING);[m
[32m+[m[32m        this.idArg = this.withRequiredArg("id", "An identifier for the instance", ArgTypes.STRING);[m
[32m+[m[32m    }[m
[32m+[m
[32m+[m[32m    public void executeSync(CommandContext ctx) {[m
[32m+[m[32m        InstancesPlugin plugin = InstancesPlugin.get();[m
[32m+[m[32m        UUID playerUUID = ctx.sender().getUuid();[m
[32m+[m[32m        PlayerRef playerRef = Universe.get().getPlayer(playerUUID);[m
[32m+[m[32m        World world = Universe.get().getWorld(playerRef.getWorldUuid());[m
[32m+[m
[32m+[m[32m        ISpawnProvider spawnProvider = world.getWorldConfig().getSpawnProvider();[m
[32m+[m[32m        Transform returnPoint = spawnProvider != null ? spawnProvider.getSpawnPoint(world, playerRef.getUuid()): new Transform();[m
[32m+[m
[32m+[m[32m        InstanceHandler.get().startWorld(world, returnPoint, idArg.get(ctx), fileNameArg.get(ctx));[m
[32m+[m[32m    }[m
[32m+[m[32m}[m
[1mdiff --git a/src/main/java/com/cannibalcapture/cannibalsplugin/packetlisteners/ArmourAbilityHandler.java b/src/main/java/com/cannibalcapture/cannibalsplugin/packetlisteners/ArmourAbilityHandler.java[m
[1mnew file mode 100644[m
[1mindex 0000000..8463d98[m
[1m--- /dev/null[m
[1m+++ b/src/main/java/com/cannibalcapture/cannibalsplugin/packetlisteners/ArmourAbilityHandler.java[m
[36m@@ -0,0 +1,40 @@[m
[32m+[m[32mpackage com.cannibalcapture.cannibalsplugin.packetlisteners;[m
[32m+[m
[32m+[m[32mimport com.hypixel.hytale.logger.HytaleLogger;[m
[32m+[m[32mimport com.hypixel.hytale.protocol.Packet;[m
[32m+[m[32mimport com.hypixel.hytale.protocol.packets.inventory.SmartMoveItemStack;[m
[32m+[m[32mimport com.hypixel.hytale.protocol.packets.inventory.UpdatePlayerInventory;[m
[32m+[m[32mimport com.hypixel.hytale.server.core.io.adapter.PlayerPacketFilter;[m
[32m+[m[32mimport com.hypixel.hytale.server.core.io.adapter.PlayerPacketWatcher;[m
[32m+[m[32mimport com.hypixel.hytale.server.core.universe.PlayerRef;[m
[32m+[m
[32m+[m[32mpublic class ArmourAbilityHandler implements PlayerPacketFilter {[m
[32m+[m[32m    private static final HytaleLogger LOGGER = HytaleLogger.forEnclosingClass();[m
[32m+[m
[32m+[m[32m    @Override[m
[32m+[m[32m    public boolean test(PlayerRef playerRef, Packet packet) {[m
[32m+[m[32m        // filter for relevant packets[m
[32m+[m[32m        if (!(packet instanceof SmartMoveItemStack moveItemStack)) {[m
[32m+[m[32m            return false;[m
[32m+[m[32m        }[m
[32m+[m
[32m+[m[32m        LOGGER.atInfo().log("toString :" + packet.toString());[m
[32m+[m[32m        LOGGER.atInfo().log(String.valueOf("moveType: " + moveItemStack.moveType + "\nquantity: " + moveItemStack.quantity +[m
[32m+[m[32m                "\nfromSlotID: " + moveItemStack.fromSlotId + "\nfromSectionID: " + moveItemStack.fromSectionId));[m
[32m+[m[32m        return false;[m
[32m+[m
[32m+[m[32m//        for (SyncInteractionChain chain : syncPacket.updates) {[m
[32m+[m[32m//            if (chain.interactionType == InteractionType.SwapFrom[m
[32m+[m[32m//                    && chain.data != null[m
[32m+[m[32m//                    && chain.data.targetSlot == ABILITY_SLOT[m
[32m+[m[32m//                    && chain.initial[m
[32m+[m[32m//            ) {[m
[32m+[m[32m//                int originalSlot = chain.activeHotbarSlot;[m
[32m+[m[32m//                handleAbilityTrigger(playerRef, originalSlot);[m
[32m+[m[32m//                return true;[m
[32m+[m[32m//            }[m
[32m+[m[32m//        }[m
[32m+[m[32m//        return false;[m
[32m+[m[32m    }[m
[32m+[m
[32m+[m[32m}[m
