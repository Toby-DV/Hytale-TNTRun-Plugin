package com.cannibalcapture.cannibalsplugin;

import com.cannibalcapture.cannibalsplugin.commands.*;
import com.cannibalcapture.cannibalsplugin.events.ModdedEvent;
import com.cannibalcapture.cannibalsplugin.events.OnPlayerChatEvent;
import com.cannibalcapture.cannibalsplugin.packetlisteners.HotbarAbilityHandler;
import com.hypixel.hytale.logger.HytaleLogger;
import com.hypixel.hytale.server.core.event.events.player.PlayerChatEvent;
import com.hypixel.hytale.server.core.event.events.player.PlayerReadyEvent;
import com.hypixel.hytale.server.core.io.adapter.PacketAdapters;
import com.hypixel.hytale.server.core.io.adapter.PacketFilter;
import com.hypixel.hytale.server.core.plugin.JavaPlugin;
import com.hypixel.hytale.server.core.plugin.JavaPluginInit;

public class CannibalsPlugin extends JavaPlugin {
    private PacketFilter inboundFilter;
    private PacketFilter inboundWatcher;
    private static final HytaleLogger LOGGER = HytaleLogger.forEnclosingClass();

    public CannibalsPlugin(JavaPluginInit init) {
        super(init);
        LOGGER.atInfo().log("Hello from %s version %s", this.getName(), this.getManifest().getVersion().toString());
    }

    @Override
    protected void setup() {
        ArenaBoundsRegistry.get().configure(this.getDataDirectory().resolve("arenaBounds.properties"));

        HotbarAbilityHandler hotbarAbilityHandler = new HotbarAbilityHandler();
        inboundFilter = PacketAdapters.registerInbound(hotbarAbilityHandler);

        this.getCommandRegistry().registerCommand(new ModdedCommand());
//        this.getCommandRegistry().registerCommand(new TestUICommand());
//        this.getCommandRegistry().registerCommand(new UnvanishCommand());
//        this.getCommandRegistry().registerCommand(new VanishCommand());
        this.getCommandRegistry().registerCommand(new JoinWorldCommand());
        this.getCommandRegistry().registerCommand(new StartInstanceCommand());
//        this.getCommandRegistry().registerCommand(new Test2Command());
        this.getCommandRegistry().registerCommand(new SetResetAreaCommand());
        this.getCommandRegistry().registerCommand(new ResetInstanceCommand());
        this.getEventRegistry().registerGlobal(PlayerReadyEvent.class, ModdedEvent::onPlayerReady);
        this.getEventRegistry().registerGlobal(PlayerChatEvent.class, OnPlayerChatEvent::onPlayerChat);
    }

    @Override
    protected void shutdown() {
        if (inboundFilter != null) {
            PacketAdapters.deregisterInbound(inboundFilter);
        }
        if (inboundWatcher != null) {
            PacketAdapters.deregisterInbound(inboundWatcher);
        }
    }
}
