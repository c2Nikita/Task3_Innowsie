package org.example.task3.util;

import java.util.concurrent.atomic.AtomicInteger;

public class FerryStats {
    private final AtomicInteger totalTransported = new AtomicInteger(0);

    private FerryStats() {}

    private static class Holder {
        static final FerryStats INSTANCE = new FerryStats();
    }

    public static FerryStats getInstance() {
        return Holder.INSTANCE;
    }

    public void incrementTransported() {
        totalTransported.incrementAndGet();
    }

    public int getTotalTransported() {
        return totalTransported.get();
    }
}
