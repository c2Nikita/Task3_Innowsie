package org.example.task3.ferry;

import org.example.task3.manager.FerryManager;
import org.example.task3.exception.CustomException;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.concurrent.TimeUnit;

public class UnloadingState implements FerryState {
    private static final Logger logger = LogManager.getLogger(UnloadingState.class);

    @Override
    public void handle(Ferry ferry) throws CustomException {
        FerryManager manager = ferry.getManager();
        logger.info("Unloading vehicles...");

        manager.unloadAll();

        try {
            TimeUnit.SECONDS.sleep(ferry.getCfg().getUnloadTimeSeconds());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new CustomException(e);
        }

        ferry.setState(new ReturningState());
    }

    @Override
    public String getName() {
        return "UNLOADING";
    }
}
