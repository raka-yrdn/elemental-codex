package raka.stallguard;

import net.minecraft.core.SectionPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;

/** "Generated" means a FULL chunk can be had without waiting. hasChunk() is not enough: it only means a ticket exists. */
public final class Guard {
    public static int skippedMoves, skippedTicks;
    /** True only while a guarded move is being applied on the server thread. */
    public static boolean moving;
    private static long lastNote;

    public static boolean generated(ServerLevel level, AABB box) {
        int x0 = SectionPos.blockToSectionCoord(Mth.floor(box.minX - 1.5)), x1 = SectionPos.blockToSectionCoord(Mth.floor(box.maxX + 1.5));
        int z0 = SectionPos.blockToSectionCoord(Mth.floor(box.minZ - 1.5)), z1 = SectionPos.blockToSectionCoord(Mth.floor(box.maxZ + 1.5));
        if (x1 - x0 > 8 || z1 - z0 > 8) return true; // not a normal movement step: leave it to vanilla
        for (int x = x0; x <= x1; x++)
            for (int z = z0; z <= z1; z++)
                if (level.getChunkSource().getChunkNow(x, z) == null) return false;
        return true;
    }

    /** Remembered so that terrain appearing around the player does not suffocate them. */
    public static void mark(ServerPlayer player) {
        long now = System.currentTimeMillis();
        if (now - lastNote > 10_000) {
            lastNote = now; // so a play session shows at once that the guard really did something
            StallGuard.LOG.info("guard used at chunk {}: terrain not ready yet, did not wait for it", player.chunkPosition());
        }
        player.getPersistentData().putLong("raka_stallguard", player.serverLevel().getGameTime());
    }
}
