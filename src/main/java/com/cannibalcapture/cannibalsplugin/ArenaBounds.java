package com.cannibalcapture.cannibalsplugin;

import org.joml.Vector3i;

// A rectangular box covering one map's arena floor, remembering exactly which
// block type was at every position inside it at the moment it was recorded.
// Storing every block individually (rather than one shared fill type) means
// this works for any floor shape, not just a solid rectangle - e.g. a round
// or stepped platform, with gaps left exactly where they were.
public class ArenaBounds {
    public final Vector3i min;
    public final Vector3i max;

    // One block type name per position in the box, ordered x (outer loop),
    // then y (middle loop), then z (inner loop) - see indexOf().
    public final String[] blockTypeIds;

    public ArenaBounds(Vector3i min, Vector3i max, String[] blockTypeIds) {
        this.min = min;
        this.max = max;
        this.blockTypeIds = blockTypeIds;
    }

    public int sizeX() {
        return max.x - min.x + 1;
    }

    public int sizeY() {
        return max.y - min.y + 1;
    }

    public int sizeZ() {
        return max.z - min.z + 1;
    }

    // Converts a real-world (x, y, z) position inside the box into the matching
    // index in blockTypeIds. Must use the same x/y/z nesting order everywhere
    // this array is written or read, or positions and block types will mismatch.
    public int indexOf(int x, int y, int z) {
        int localX = x - min.x;
        int localY = y - min.y;
        int localZ = z - min.z;
        return (localX * sizeY() + localY) * sizeZ() + localZ;
    }
}
