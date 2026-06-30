package com.cannibalcapture.cannibalsplugin.pages;

import com.cannibalcapture.cannibalsplugin.events.GreetEventData;
import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.protocol.packets.interface_.CustomPageLifetime;
import com.hypixel.hytale.protocol.packets.interface_.CustomUIEventBindingType;
import com.hypixel.hytale.protocol.packets.interface_.Page;
import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.server.core.entity.entities.Player;
import com.hypixel.hytale.server.core.entity.entities.player.pages.BasicCustomUIPage;
import com.hypixel.hytale.server.core.entity.entities.player.pages.InteractiveCustomUIPage;
import com.hypixel.hytale.server.core.ui.builder.EventData;
import com.hypixel.hytale.server.core.ui.builder.UICommandBuilder;
import com.hypixel.hytale.server.core.ui.builder.UIEventBuilder;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;

public class TestUIPage extends InteractiveCustomUIPage<GreetEventData> {
    public TestUIPage(PlayerRef playerRef) {
        super(playerRef, CustomPageLifetime.CanDismiss, GreetEventData.CODEC);
    }

    @Override
    public void build(Ref<EntityStore> ref, UICommandBuilder cmd, UIEventBuilder evt, Store<EntityStore> store) {
        cmd.append("Pages/TestUI.ui");

//        cmd.set("StatValue1.Text", String.valueOf(playersOnline));

        evt.addEventBinding(
                CustomUIEventBindingType.Activating,
                "#GreetButton",
                new EventData().append("@PlayerName", "#NameInput.Value")
        );

    }

    @Override
    public void handleDataEvent(Ref<EntityStore> ref, Store<EntityStore> store, GreetEventData data) {
        Player player = store.getComponent(ref, Player.getComponentType());
        String name = data.playerName != null ? data.playerName : "Stranger";

        playerRef.sendMessage(Message.raw("Hello " + name + "!"));

        player.getPageManager().setPage(ref, store, Page.None);
    }
}
