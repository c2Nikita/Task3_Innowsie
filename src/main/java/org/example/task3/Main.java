package org.example.task3;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.example.task3.exception.CustomException;
import org.example.task3.ferry.Ferry;
import org.example.task3.manager.FerryManager;
import org.example.task3.entity.Vehicle;
import org.example.task3.entity.VehicleType;
import org.example.task3.util.Config;
import org.example.task3.util.FerryStats;

import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;

public class Main {
    private static final Logger logger = LogManager.getLogger(Main.class);

    public static void main(String[] args) throws CustomException {
        Config config = Config.getInstance("config.txt");

        logger.info("Starting ferry simulation");

        FerryManager ferryManager = new FerryManager(config.getPlatformArea(), config.getMaxWeight());

        ExecutorService executorService = Executors.newCachedThreadPool();
        Ferry ferry = new Ferry(ferryManager, config);
        Future<?> ferryFuture = executorService.submit(ferry);

        List<Future<?>> vehicleFutures = new ArrayList<>();
        int nextId = 1;
        for (Config.VehicleEntry entry : config.getVehicles()) {
            VehicleType vehicleType = entry.type;
            Vehicle vehicle = new Vehicle(
                    entry.id != null ? entry.id : ("V" + nextId++),
                    vehicleType,
                    entry.area,
                    entry.weight,
                    ferryManager,
                    entry.arrivalDelaySeconds
            );
            vehicleFutures.add(executorService.submit(vehicle));
        }

        for (Future<?> future : vehicleFutures) {
            try {
                future.get();
            } catch (ExecutionException e) {
                logger.error("Vehicle task failed", e.getCause());
                throw new CustomException(e.getCause());
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new CustomException(e);
            }
        }

        try {
            TimeUnit.SECONDS.sleep(10);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new CustomException(e);
        }

        ferry.requestShutdown();
        try {
            ferryFuture.get();
        } catch (ExecutionException e) {
            throw new CustomException(e.getCause());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new CustomException(e);
        }

        FerryStats stats = FerryStats.getInstance();
        logger.info("Simulation finished. Total transported vehicles: {}", stats.getTotalTransported());

        executorService.shutdownNow();
    }
}
