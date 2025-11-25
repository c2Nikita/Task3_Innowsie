package org.example.task3.ferry;

import org.example.task3.exception.CustomException;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.concurrent.TimeUnit;

public class ReturningState implements FerryState {
    private static final Logger logger = LogManager.getLogger(ReturningState.class);

    @Override
    public void handle(Ferry ferry) throws CustomException {
        logger.info("Ferry returning to the start ({} seconds)...", ferry.getCfg().getReturnTimeSeconds());

        try {
            TimeUnit.SECONDS.sleep(ferry.getCfg().getReturnTimeSeconds());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new CustomException(e);
        }

        ferry.setState(new LoadingState(ferry));
    }

    @Override
    public String getName() {
        return "RETURNING";
    }
}
