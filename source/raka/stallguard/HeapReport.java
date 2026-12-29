package raka.stallguard;

import java.lang.management.ManagementFactory;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import javax.management.ObjectName;

/** Lists what fills the memory, once per level of fullness, so a leak can be named from a normal play session. */
final class HeapReport {
    private static final int[] LEVELS = {75, 85};
    private static int next;
    private static long previous;

    static void check(long liveMb, long maxMb) {
        long lasting = Math.min(liveMb, previous); // full in two readings a minute apart: a single spike is only garbage
        previous = liveMb;
        if (next >= LEVELS.length || lasting * 100 < maxMb * LEVELS[next]) return;
        int level = LEVELS[next];
        while (next < LEVELS.length && lasting * 100 >= maxMb * LEVELS[next]) next++;
        try {
            var bean = ManagementFactory.getPlatformMBeanServer();
            String table = (String) bean.invoke(new ObjectName("com.sun.management:type=DiagnosticCommand"), "gcClassHistogram",
                    new Object[]{new String[0]}, new String[]{String[].class.getName()});
            String time = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss"));
            Path file = Path.of("logs", "raka_heap_" + time + "_" + level + "pct.txt");
            Files.writeString(file, table.lines().limit(80).reduce("", (a, b) -> a + b + "\n"));
            StallGuard.LOG.warn("memory {} percent full after cleanup; contents written to {}", level, file);
        } catch (Throwable t) {
            StallGuard.LOG.warn("heap report failed", t);
        }
    }
}
