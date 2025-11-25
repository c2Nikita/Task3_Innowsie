package org.example.task3.entity;

import org.example.task3.manager.FerryManager;
import org.example.task3.util.FerryStats;
import org.example.task3.exception.CustomException;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.concurrent.Callable;
import java.util.concurrent.TimeUnit;

public class Vehicle implements Callable<Void> {
    private static final Logger logger = LogManager.getLogger(Vehicle.class);

    private final String id;
    private final VehicleType type;
    private final double area;
    private final double weight;
    private final FerryManager ferryManager;
    private final long arrivalDelaySeconds;

    public Vehicle(String id, VehicleType type, double area, double weight, FerryManager ferryManager, long arrivalDelaySeconds) {
        this.id = id;
        this.type = type;
        this.area = area;
        this.weight = weight;
        this.ferryManager = ferryManager;
        this.arrivalDelaySeconds = arrivalDelaySeconds;
    }

    public String getId() { return id; }
    public double getArea() { return area; }
    public double getWeight() { return weight; }
    public VehicleType getType() { return type; }

    @Override
    public Void call() throws CustomException {
        if (arrivalDelaySeconds > 0) {
            logger.info("{} will arrive in {} seconds", id, arrivalDelaySeconds);
            try {
                TimeUnit.SECONDS.sleep(arrivalDelaySeconds);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new CustomException(e);
            }
        } else {
            logger.info("{} arrives immediately", id);
        }

        logger.info("{} [{}] queued for ferry", id, type);
        ferryManager.arriveAndWait(this);

        FerryStats.getInstance().incrementTransported();
        logger.info("{} [{}] completed crossing", id, type);

        return null;
    }

    @Override
    public String toString() {
        return id + "(" + type + ", area=" + area + ", weight=" + weight + ")";
    }
}
