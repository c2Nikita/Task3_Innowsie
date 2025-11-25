package org.example.task3.ferry;

import org.example.task3.manager.FerryManager;
import org.example.task3.util.Config;
import org.example.task3.exception.CustomException;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.concurrent.Callable;
import java.util.concurrent.atomic.AtomicBoolean;

public class Ferry implements Callable<Void> {
    private static final Logger logger = LogManager.getLogger(Ferry.class);

    private final FerryManager manager;
    private final Config cfg;
    private final AtomicBoolean shutdownRequested = new AtomicBoolean(false);
    private FerryState state;

    public Ferry(FerryManager manager, Config cfg) {
        this.manager = manager;
        this.cfg = cfg;
        this.state = new LoadingState(this);
    }

    public FerryManager getManager() {
        return manager;
    }

    public Config getCfg() {
        return cfg;
    }

    public void setState(FerryState s) {
        logger.info("Ferry state -> {}", s.getName());
        this.state = s;
    }

    public void requestShutdown() {
        shutdownRequested.set(true);
    }

    public boolean isShutdownRequested() {
        return shutdownRequested.get();
    }

    @Override
    public Void call() throws CustomException {
        while (!shutdownRequested.get()) {
            state.handle(this);
        }
        logger.info("Ferry shutting down.");
        return null;
    }
}
