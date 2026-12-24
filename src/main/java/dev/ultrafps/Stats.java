package dev.ultrafps;

import com.sun.management.OperatingSystemMXBean;

import java.lang.management.ManagementFactory;
import java.util.Arrays;

public final class Stats {
    private final long[] frames = new long[4096];
    private int next, size;
    private long last;
    public double average, onePercentLow, cpu = -1;

    private static OperatingSystemMXBean os() {
        return ManagementFactory.getOperatingSystemMXBean() instanceof OperatingSystemMXBean b ? b : null;
    }

    public static double totalRamGb() {
        var bean = os();
        return bean == null ? 8 : bean.getTotalMemorySize() / 1073741824.0;
    }

    public void frame() {
        long now = System.nanoTime();
        if (last != 0) {
            frames[next] = now - last;
            next = (next + 1) % frames.length;
            if (size < frames.length) size++;
        }
        last = now;
    }

    public void reset() {
        next = size = 0;
        last = 0;
        average = onePercentLow = 0;
    }

    /** Saniyede bir: ortalama ve en yavaş %1 karelerin FPS karşılığı. */
    public void update() {
        var bean = os();
        cpu = bean == null ? -1 : bean.getProcessCpuLoad() * 100;
        if (size == 0) return;
        long[] sorted = Arrays.copyOf(frames, size);
        Arrays.sort(sorted);
        int worst = Math.max(1, size / 100);
        long all = 0, slow = 0;
        for (int i = 0; i < size; i++) {
            all += sorted[i];
            if (i >= size - worst) slow += sorted[i];
        }
        average = 1e9 * size / all;
        onePercentLow = 1e9 * worst / slow;
    }
}
