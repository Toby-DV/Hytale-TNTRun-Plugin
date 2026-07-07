package com.cannibalcapture.cannibalsplugin;

import com.hypixel.hytale.server.core.universe.world.World;
import org.joml.Vector3i;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;
import java.util.Random;

// Remembers a snapshot of every block inside each map's arena-floor box, and
// knows how to put that snapshot back on request. Bounds are saved to a small
// text file on disk so they survive server restarts.
public class ArenaBoundsRegistry {
    // Used to build a classic TNT Run floor when /setResetArea isn't told to use
    // one specific block: every existing floor block gets randomly replaced with
    // one of these, so the floor looks like a mix of different "trap" blocks.
    private static final String[] DEFAULT_BLOCK_TYPE_IDS = {
        "Soil_Sand_White", "Soil_Sand", "Soil_Gravel", "Soil_Sand_Red", "Cloth_Block_Wool_Red"
    };
    private static final String EMPTY_BLOCK_TYPE_ID = "Empty";
    private static final Random RANDOM = new Random();

    private static ArenaBoundsRegistry single_instance = null;
    private HashMap<String, ArenaBounds> boundsByMapName;
    private Path saveFile;

    private ArenaBoundsRegistry() {
        this.boundsByMapName = new HashMap<String, ArenaBounds>();
    }

    public static ArenaBoundsRegistry get() {
        if (single_instance == null) {
            single_instance = new ArenaBoundsRegistry();
        }
        return single_instance;
    }

    // Call once, from CannibalsPlugin.setup(), before any instances start.
    // Points this registry at a save file and loads whatever was saved there
    // last time the server ran (if anything).
    public void configure(Path saveFile) {
        this.saveFile = saveFile;
        boundsByMapName.clear();

        if (!Files.exists(saveFile)) {
            return; // First run - nothing saved yet, that's fine.
        }

        Properties properties = new Properties();
        try (InputStream in = Files.newInputStream(saveFile)) {
            properties.load(in);
        } catch (IOException e) {
            throw new RuntimeException("Failed to load arena bounds from " + saveFile, e);
        }

        for (String mapName : properties.stringPropertyNames()) {
            boundsByMapName.put(mapName, parseBounds(properties.getProperty(mapName)));
        }
    }

    // Looks at every block currently between corner1 and corner2 in `world`.
    // Anywhere that already has a real block (not empty air), it decides what
    // that position should be reset back to: `explicitBlockTypeId` if one was
    // given, otherwise a random pick from DEFAULT_BLOCK_TYPE_IDS each time, so
    // the floor ends up as a mix of different block types. Empty air positions
    // are left as empty air, so the floor's actual shape is preserved. The
    // result is remembered as the "reset" state for `mapName` and saved to disk.
    // Runs on the world's own thread, since it needs to read live block data.
    public void setBounds(String mapName, Vector3i corner1, Vector3i corner2, World world, String explicitBlockTypeId) {
        world.execute(() -> {
            Vector3i min = new Vector3i(
                Math.min(corner1.x, corner2.x),
                Math.min(corner1.y, corner2.y),
                Math.min(corner1.z, corner2.z)
            );
            Vector3i max = new Vector3i(
                Math.max(corner1.x, corner2.x),
                Math.max(corner1.y, corner2.y),
                Math.max(corner1.z, corner2.z)
            );

            String[] blockTypeIds = new String[(max.x - min.x + 1) * (max.y - min.y + 1) * (max.z - min.z + 1)];
            int i = 0;
            for (int x = min.x; x <= max.x; x++) {
                for (int y = min.y; y <= max.y; y++) {
                    for (int z = min.z; z <= max.z; z++) {
                        var currentBlockType = world.getBlockType(x, y, z);
                        boolean isEmpty = currentBlockType == null || currentBlockType.getId().equals(EMPTY_BLOCK_TYPE_ID);

                        if (isEmpty) {
                            blockTypeIds[i] = EMPTY_BLOCK_TYPE_ID;
                        } else if (explicitBlockTypeId != null) {
                            blockTypeIds[i] = explicitBlockTypeId;
                        } else {
                            blockTypeIds[i] = DEFAULT_BLOCK_TYPE_IDS[RANDOM.nextInt(DEFAULT_BLOCK_TYPE_IDS.length)];
                        }
                        i++;
                    }
                }
            }

            boundsByMapName.put(mapName, new ArenaBounds(min, max, blockTypeIds));
            save();
        });
    }

    public ArenaBounds getBounds(String mapName) {
        return boundsByMapName.get(mapName);
    }

    // Puts every block in the configured box back to what it was when
    // /setResetArea was run. Does nothing if no snapshot has been configured
    // for this map yet.
    public void resetArena(World world, String mapName) {
        ArenaBounds bounds = boundsByMapName.get(mapName);
        if (bounds == null) {
            return;
        }

        world.execute(() -> {
            for (int x = bounds.min.x; x <= bounds.max.x; x++) {
                for (int y = bounds.min.y; y <= bounds.max.y; y++) {
                    for (int z = bounds.min.z; z <= bounds.max.z; z++) {
                        String blockTypeId = bounds.blockTypeIds[bounds.indexOf(x, y, z)];
                        world.setBlock(x, y, z, blockTypeId);
                    }
                }
            }
        });
    }

    // Turns "10,64,10,30,64,30;Sand,Sand,Air,..." back into an ArenaBounds.
    // Everything before the ";" is the box corners; everything after is the
    // block type recorded at every position in the box, in x,y,z order.
    private ArenaBounds parseBounds(String value) {
        String[] sections = value.split(";", 2);

        String[] corners = sections[0].split(",");
        Vector3i min = new Vector3i(
            Integer.parseInt(corners[0]), Integer.parseInt(corners[1]), Integer.parseInt(corners[2])
        );
        Vector3i max = new Vector3i(
            Integer.parseInt(corners[3]), Integer.parseInt(corners[4]), Integer.parseInt(corners[5])
        );

        String[] blockTypeIds = sections[1].split(",");
        return new ArenaBounds(min, max, blockTypeIds);
    }

    // Writes every configured map's snapshot out to the save file as one
    // "mapName=minX,minY,minZ,maxX,maxY,maxZ;block1,block2,..." line each.
    private void save() {
        Properties properties = new Properties();
        for (Map.Entry<String, ArenaBounds> entry : boundsByMapName.entrySet()) {
            ArenaBounds bounds = entry.getValue();
            String corners = bounds.min.x + "," + bounds.min.y + "," + bounds.min.z + ","
                + bounds.max.x + "," + bounds.max.y + "," + bounds.max.z;
            String blockList = String.join(",", bounds.blockTypeIds);
            properties.setProperty(entry.getKey(), corners + ";" + blockList);
        }

        try {
            Files.createDirectories(saveFile.getParent());
            try (OutputStream out = Files.newOutputStream(saveFile)) {
                properties.store(out, "TNT Run arena reset bounds, keyed by map/prefab file name");
            }
        } catch (IOException e) {
            throw new RuntimeException("Failed to save arena bounds to " + saveFile, e);
        }
    }
}
