package org.example.task3.ferry;

import org.example.task3.exception.CustomException;
import org.example.task3.util.Config;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.concurrent.TimeUnit;

public class CrossingState implements FerryState {
    private static final Logger logger = LogManager.getLogger(CrossingState.class);

    @Override
    public void handle(Ferry ferry) throws CustomException {
        Config config = ferry.getCfg();
        logger.info("Ferry is crossing ({} seconds)...", config.getCrossingTimeSeconds());

        try {
            TimeUnit.SECONDS.sleep(config.getCrossingTimeSeconds());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new CustomException(e);
        }

        ferry.setState(new UnloadingState());
    }

    @Override
    public String getName() {
        return "CROSSING";
    }
}
