package framework.utils;

/**
 * Simple high-resolution stopwatch utility for measuring client/API latency.
 */
public final class PerformanceTimer {

    private final long startNanos;

    private PerformanceTimer() {
        this.startNanos = System.nanoTime();
    }

    public static PerformanceTimer start() {
        return new PerformanceTimer();
    }

    public long elapsedMillis() {
        return (System.nanoTime() - startNanos) / 1_000_000L;
    }
}
