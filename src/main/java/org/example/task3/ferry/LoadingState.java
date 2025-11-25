package org.example.task3.ferry;

import org.example.task3.manager.FerryManager;
import org.example.task3.util.Config;
import org.example.task3.exception.CustomException;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.concurrent.TimeUnit;

public class LoadingState implements FerryState {
    private static final Logger logger = LogManager.getLogger(LoadingState.class);

    public LoadingState(Ferry ferry) {}

    @Override
    public void handle(Ferry ferry) throws CustomException {
        FerryManager manager = ferry.getManager();
        Config config = ferry.getCfg();

        logger.info("Starting loading (available area={}, available weight={})",
                manager.getAvailableArea(), manager.getAvailableWeight());

        long startMillis = System.currentTimeMillis();
        long timeoutMillis = config.getLoadTimeSeconds() * 1000L;
        boolean loadedSomething = false;

        while (System.currentTimeMillis() - startMillis < timeoutMillis) {
            boolean loadedNow = manager.tryLoadAvailable();
            if (loadedNow) loadedSomething = true;

            try {
                TimeUnit.MILLISECONDS.sleep(200);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new CustomException(e);
            }
        }

        logger.info("Loading finished. Vehicles onboard: {}", manager.onboardCount());
        ferry.setState(new CrossingState());
    }

    @Override
    public String getName() {
        return "LOADING";
    }
}
