package raka.stallguard;

import java.util.Arrays;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageTypes;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.level.ChunkEvent;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Protects the player after a skipped move, and writes the numbers needed to judge a play session into latest.log. */
@Mod("raka_stallguard")
public class StallGuard {
    static final Logger LOG = LoggerFactory.getLogger("stallguard");
    private final Health health = new Health();
    private volatile long lastTickEnd;
    private volatile Thread server;
    private int ticks, newChunks, stalls;
    private long windowStart, worstGap;

    public StallGuard() {
        NeoForge.EVENT_BUS.addListener((LivingIncomingDamageEvent e) -> {
            if (!(e.getEntity() instanceof ServerPlayer p)) return;
            var type = e.getSource();
            if (!type.is(DamageTypes.IN_WALL) && !type.is(DamageTypes.FLY_INTO_WALL)) return;
            long marked = p.getPersistentData().getLong("raka_stallguard"), now = p.serverLevel().getGameTime();
            if (marked != 0 && now >= marked && now - marked < 100) e.setCanceled(true);
        });
        NeoForge.EVENT_BUS.addListener((ChunkEvent.Load e) -> {
            if (e.isNewChunk() && !e.getLevel().isClientSide()) {
                newChunks++;
                health.chunk();
            }
        });
        NeoForge.EVENT_BUS.addListener((ServerStartedEvent e) -> start(Thread.currentThread()));
        NeoForge.EVENT_BUS.addListener((ServerStoppingEvent e) -> server = null);
        NeoForge.EVENT_BUS.addListener((ServerTickEvent.Pre e) -> health.begin());
        NeoForge.EVENT_BUS.addListener((ServerTickEvent.Post e) -> {
            tick();
            health.end(e.getServer());
        });
    }

    private void start(Thread thread) {
        LOG.info("active; hooks: move={} tick={} vehicle={} nowait={} heightcache={}",
                applied(net.minecraft.server.network.ServerGamePacketListenerImpl.class),
                applied(net.minecraft.world.entity.player.Player.class),
                applied(net.minecraft.server.level.ServerLevel.class),
                applied(net.minecraft.world.entity.Entity.class),
                applied("com.faboslav.structurify.common.world.level.chunk.ChunkGeneratorHeightCache$1"));
        lastTickEnd = 0;
        windowStart = System.currentTimeMillis();
        ticks = newChunks = stalls = 0;
        worstGap = 0;
        Guard.skippedMoves = Guard.skippedTicks = 0;
        health.reset();
        server = thread;
        Thread watch = new Thread(() -> watch(thread), "stallguard-watch");
        watch.setDaemon(true);
        watch.start();
    }

    private static boolean applied(String name) {
        try {
            return applied(Class.forName(name, true, StallGuard.class.getClassLoader()));
        } catch (Throwable t) {
            return false;
        }
    }

    private static boolean applied(Class<?> type) {
        try {
            return Arrays.stream(type.getDeclaredMethods()).anyMatch(m -> m.getName().contains("stallguard"));
        } catch (Throwable t) {
            return false;
        }
    }

    private void tick() {
        long now = System.currentTimeMillis();
        if (lastTickEnd != 0) worstGap = Math.max(worstGap, now - lastTickEnd);
        lastTickEnd = now;
        if (++ticks % 600 != 0) return;
        if (newChunks > 0 || Guard.skippedMoves > 0 || Guard.skippedTicks > 0 || stalls > 0)
            LOG.info("last {} s: new chunks {}, moves handled without waiting {}, player ticks skipped {}, worst tick gap {} ms, stalls {}",
                    (now - windowStart) / 1000, newChunks, Guard.skippedMoves, Guard.skippedTicks, worstGap, stalls);
        windowStart = now;
        newChunks = stalls = 0;
        worstGap = 0;
        Guard.skippedMoves = Guard.skippedTicks = 0;
    }

    /** Logs where the server thread is stuck when no tick has finished for 2 s. Silent while the game is paused. */
    private void watch(Thread thread) {
        long reported = 0;
        while (server == thread && thread.isAlive()) {
            try {
                Thread.sleep(500);
            } catch (InterruptedException e) {
                return;
            }
            long last = lastTickEnd, gap = System.currentTimeMillis() - last;
            if (last == 0 || last == reported || gap < 2000) continue;
            StackTraceElement[] stack = thread.getStackTrace();
            boolean loading = Arrays.stream(stack).anyMatch(f -> f.getMethodName().contains("getChunk"));
            if (!loading && Arrays.stream(stack).anyMatch(f -> f.getMethodName().contains("waitUntilNextTick"))) continue;
            if (Arrays.stream(stack).anyMatch(f -> f.getMethodName().contains("tickPaused"))) continue;
            reported = last;
            stalls++;
            StringBuilder text = new StringBuilder();
            for (int i = 0; i < Math.min(45, stack.length); i++) text.append("\n\tat ").append(stack[i]);
            LOG.warn("server stalled for {} ms{}", gap, text);
        }
    }
}
