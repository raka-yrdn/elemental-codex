package raka.stallguard;

import java.io.IOException;
import java.lang.management.ManagementFactory;
import java.lang.management.MemoryPoolMXBean;
import java.lang.management.MemoryType;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.item.ItemEntity;
import raka.stallguard.mixin.LevelAccessor;

/** One line per minute of play in logs/raka_health.csv. The file is appended to forever, so trends over weeks show up. */
final class Health {
    private static final Path FILE = Path.of("logs", "raka_health.csv");
    private static final String HEADER = "time,world,day,players,tps,tick_ms_avg,tick_ms_max,worst_gap_ms,new_chunks,loaded_chunks,"
            + "entities,mobs,dropped_items,ticking_block_entities,heap_after_gc_mb,heap_max_mb,gc_ms,top_entities\n";
    private long windowStart, gcBefore, tickStart, busy, longest, gap, lastEnd;
    private int ticks, chunks;

    void reset() {
        windowStart = System.currentTimeMillis();
        gcBefore = gcMillis();
        busy = longest = gap = lastEnd = 0;
        ticks = chunks = 0;
    }

    void chunk() {
        chunks++;
    }

    void begin() {
        tickStart = System.nanoTime();
    }

    void end(MinecraftServer server) {
        long nanos = System.nanoTime() - tickStart, now = System.currentTimeMillis();
        busy += nanos;
        longest = Math.max(longest, nanos);
        if (lastEnd != 0) gap = Math.max(gap, now - lastEnd);
        lastEnd = now;
        if (++ticks < 1200) return;
        double seconds = (now - windowStart) / 1000.0;
        // a paused game stretches the window; such a line would report a false low TPS, so it is dropped
        if (gap < 30_000) {
            try {
                write(server, ticks / seconds);
            } catch (Throwable t) { // a diagnostic line is never worth a crash
                StallGuard.LOG.warn("health line skipped", t);
            }
        }
        reset();
        lastEnd = now;
    }

    private void write(MinecraftServer server, double tps) {
        int loaded = 0, entities = 0, mobs = 0, items = 0, tickers = 0;
        Map<String, Integer> types = new HashMap<>();
        for (ServerLevel level : server.getAllLevels()) {
            loaded += level.getChunkSource().getLoadedChunksCount();
            tickers += ((LevelAccessor) level).raka_stallguard$tickers().size();
            for (Entity e : level.getAllEntities()) {
                entities++;
                if (e instanceof Mob) mobs++;
                if (e instanceof ItemEntity) items++;
                types.merge(BuiltInRegistries.ENTITY_TYPE.getKey(e.getType()).toString(), 1, Integer::sum);
            }
        }
        String top = types.entrySet().stream().sorted(Map.Entry.<String, Integer>comparingByValue().reversed()).limit(5)
                .map(x -> x.getKey() + "=" + x.getValue()).collect(Collectors.joining(" "));
        long live = 0;
        for (MemoryPoolMXBean pool : ManagementFactory.getMemoryPoolMXBeans())
            if (pool.getType() == MemoryType.HEAP && pool.getName().contains("Old") && pool.getCollectionUsage() != null)
                live += pool.getCollectionUsage().getUsed();
        HeapReport.check(live >> 20, Runtime.getRuntime().maxMemory() >> 20);
        String row = String.format(Locale.ROOT, "%s,%s,%d,%d,%.1f,%.1f,%.0f,%d,%d,%d,%d,%d,%d,%d,%d,%d,%d,%s%n",
                LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")),
                server.getWorldData().getLevelName().replace(',', ' '), server.overworld().getDayTime() / 24000,
                server.getPlayerCount(), tps, busy / 1e6 / ticks, longest / 1e6, gap, chunks, loaded, entities, mobs, items, tickers,
                live >> 20, Runtime.getRuntime().maxMemory() >> 20, gcMillis() - gcBefore, top);
        try {
            if (!Files.exists(FILE)) Files.writeString(FILE, HEADER);
            Files.writeString(FILE, row, StandardOpenOption.APPEND);
        } catch (IOException e) {
            StallGuard.LOG.warn("cannot write {}", FILE, e);
        }
    }

    private static long gcMillis() {
        return ManagementFactory.getGarbageCollectorMXBeans().stream().mapToLong(b -> Math.max(0, b.getCollectionTime())).sum();
    }
}
