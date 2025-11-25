package org.example.task3.manager;

import org.example.task3.entity.Vehicle;
import org.example.task3.exception.CustomException;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.*;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.ReentrantLock;

public class FerryManager {
    private static final Logger logger = LogManager.getLogger(FerryManager.class);

    private final ReentrantLock lock = new ReentrantLock(true);
    private final LinkedList<Waiter> waiting = new LinkedList<>();
    private double availableArea;
    private double availableWeight;
    private final List<Vehicle> onboard = new ArrayList<>();

    private static class Waiter {
        final Vehicle vehicle;
        final Condition condition;
        boolean boarded = false;
        boolean finished = false;

        Waiter(Vehicle vehicle, Condition condition) {
            this.vehicle = vehicle;
            this.condition = condition;
        }
    }

    public FerryManager(double platformArea, double maxWeight) {
        this.availableArea = platformArea;
        this.availableWeight = maxWeight;
    }

    public void arriveAndWait(Vehicle vehicle) throws CustomException {
        lock.lock();
        Waiter meWaiter = null;
        try {
            meWaiter = new Waiter(vehicle, lock.newCondition());
            waiting.addLast(meWaiter);

            while (!meWaiter.boarded) {
                try {
                    meWaiter.condition.await();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    throw new CustomException(e);
                }
            }

            while (!meWaiter.finished) {
                try {
                    meWaiter.condition.await();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    throw new CustomException(e);
                }
            }

            waiting.remove(meWaiter);
        } finally {
            lock.unlock();
        }
    }

    public boolean tryLoadAvailable() {
        lock.lock();
        try {
            boolean loadedAny = false;
            for (Waiter waiter : waiting) {
                if (waiter.boarded) continue;

                Vehicle vehicle = waiter.vehicle;
                if (vehicle.getArea() <= availableArea && vehicle.getWeight() <= availableWeight) {
                    availableArea -= vehicle.getArea();
                    availableWeight -= vehicle.getWeight();
                    onboard.add(vehicle);
                    waiter.boarded = true;
                    waiter.condition.signal();
                    loadedAny = true;
                    logger.info("Vehicle loaded: {}", vehicle);
                }
            }
            return loadedAny;
        } finally {
            lock.unlock();
        }
    }

    public void unloadAll() {
        lock.lock();
        try {
            if (onboard.isEmpty()) return;

            logger.info("Unloading {} vehicles", onboard.size());
            for (Vehicle vehicle : new ArrayList<>(onboard)) {
                for (Waiter waiter : waiting) {
                    if (waiter.vehicle == vehicle) {
                        availableArea += vehicle.getArea();
                        availableWeight += vehicle.getWeight();
                        waiter.finished = true;
                        waiter.condition.signal();
                        break;
                    }
                }
            }
            onboard.clear();
        } finally {
            lock.unlock();
        }
    }

    public int waitingCount() {
        lock.lock();
        try {
            return waiting.size();
        } finally {
            lock.unlock();
        }
    }

    public int onboardCount() {
        lock.lock();
        try {
            return onboard.size();
        } finally {
            lock.unlock();
        }
    }

    public double getAvailableArea() {
        lock.lock();
        try {
            return availableArea;
        } finally {
            lock.unlock();
        }
    }

    public double getAvailableWeight() {
        lock.lock();
        try {
            return availableWeight;
        } finally {
            lock.unlock();
        }
    }
}
