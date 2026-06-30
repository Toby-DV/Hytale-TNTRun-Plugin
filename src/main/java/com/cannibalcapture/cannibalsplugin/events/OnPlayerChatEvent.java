package com.cannibalcapture.cannibalsplugin.events;
import com.hypixel.hytale.server.core.event.events.player.PlayerChatEvent;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.entity.entities.player.HiddenPlayersManager;

public class OnPlayerChatEvent {
    public static void onPlayerChat (PlayerChatEvent event) {
        PlayerRef sender = event.getSender();
        HiddenPlayersManager hpm = sender.getHiddenPlayersManager();
//        sender.sendMessage(Message.raw(sender.getUsername() + " has their game in " + sender.getLanguage()));
    }

}
