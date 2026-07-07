package com.cannibalcapture.cannibalsplugin;

import com.hypixel.hytale.builtin.instances.InstancesPlugin;
import com.hypixel.hytale.math.vector.Transform;
import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.server.core.command.system.arguments.system.RequiredArg;
import com.hypixel.hytale.server.core.universe.Universe;
import com.hypixel.hytale.server.core.universe.world.World;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class InstanceHandler {
    private static InstanceHandler single_instance = null;
    private HashMap<String, World> instancesMap;
    private HashMap<String, String> instanceFileNames;
    private InstanceHandler() {
        this.instancesMap = new HashMap<String, World>();
        this.instanceFileNames = new HashMap<String, String>();
    }

    public static InstanceHandler get() {
        if(single_instance == null) {
            single_instance = new InstanceHandler();
        }
        return single_instance;
    }

    public World getInstance(String s) {
        return instancesMap.get(s);
    }

    // Which map/prefab file the given running instance id was started from,
    // or null if that id isn't a currently-running instance.
    public String getFileName(String id) {
        return instanceFileNames.get(id);
    }

    public void startWorld(World world, Transform returnPoint, String id, String fileName) {

        world.execute(() -> {
            World instanceWorld = InstancesPlugin.get().spawnInstance(fileName, world, returnPoint).join();
            Universe.get().sendMessage(Message.raw("Instance of" + instanceWorld.getName() + "has been started"));
            instancesMap.put(id, instanceWorld);
            instanceFileNames.put(id, fileName);
            ArenaBoundsRegistry.get().resetArena(instanceWorld, fileName);
        });
    }

}
