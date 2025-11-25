package org.example.task3.util;

import org.example.task3.entity.VehicleType;
import org.example.task3.exception.CustomException;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.BufferedReader;
import java.io.IOException;
import java.net.URISyntaxException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class Config {
    private static final Logger logger = LogManager.getLogger(Config.class);

    private static final String PART_REGEX = "\\s+";

    private static final String STARTER_IN_FILE = "#";

    private final double platformArea;
    private final double maxWeight;
    private final int loadTimeSeconds;
    private final int crossingTimeSeconds;
    private final int unloadTimeSeconds;
    private final int returnTimeSeconds;

    public static class VehicleEntry {
        public final VehicleType type;
        public final double area;
        public final double weight;
        public final long arrivalDelaySeconds;
        public final String id;

        public VehicleEntry(VehicleType type, double area, double weight, long arrivalDelaySeconds, String id) {
            this.type = type;
            this.area = area;
            this.weight = weight;
            this.arrivalDelaySeconds = arrivalDelaySeconds;
            this.id = id;
        }
    }

    private final List<VehicleEntry> vehicles;

    private Config(double platformArea, double maxWeight, int loadTimeSeconds, int crossingTimeSeconds, int unloadTimeSeconds, int returnTimeSeconds, List<VehicleEntry> vehicles) {
        this.platformArea = platformArea;
        this.maxWeight = maxWeight;
        this.loadTimeSeconds = loadTimeSeconds;
        this.crossingTimeSeconds = crossingTimeSeconds;
        this.unloadTimeSeconds = unloadTimeSeconds;
        this.returnTimeSeconds = returnTimeSeconds;
        this.vehicles = vehicles;
    }

    private static class Holder {
        static Config INSTANCE;
    }

    public static Config getInstance(String configFileName) throws CustomException {
        if (Holder.INSTANCE == null) {
            Holder.INSTANCE = loadFromResources(configFileName);
        }
        return Holder.INSTANCE;
    }

    private static Config loadFromResources(String fileName) throws CustomException {
        List<VehicleEntry> vehicles = new ArrayList<>();
        double area = 50;
        double weight = 10000;
        int load = 10;
        int cross = 20;
        int unload = 8;
        int ret = 5;

        try {
            URL resource = Config.class.getClassLoader().getResource(fileName);
            if (resource == null) {
                throw new CustomException("Config file not found in resources: " + fileName);
            }

            Path path = Path.of(resource.toURI());
            try (BufferedReader reader = Files.newBufferedReader(path)) {
                String line;
                boolean first = true;
                while ((line = reader.readLine()) != null) {
                    line = line.trim();
                    if (line.isEmpty() || line.startsWith(STARTER_IN_FILE)) {
                        continue;
                    }
                    String[] parts = line.split(PART_REGEX);
                    if (first) {
                        area = Double.parseDouble(parts[0]);
                        weight = Double.parseDouble(parts[1]);
                        load = Integer.parseInt(parts[2]);
                        cross = Integer.parseInt(parts[3]);
                        unload = Integer.parseInt(parts[4]);
                        ret = Integer.parseInt(parts[5]);
                        first = false;
                    } else {
                        VehicleType type = VehicleType.valueOf(parts[0].toUpperCase());
                        double vehicleArea = Double.parseDouble(parts[1]);
                        double vehicleWeight = Double.parseDouble(parts[2]);
                        long arrivalDelay = Long.parseLong(parts[3]);
                        String id = parts.length >= 5 ? parts[4] : null;
                        vehicles.add(new VehicleEntry(type, vehicleArea, vehicleWeight, arrivalDelay, id));
                    }
                }
            }

        } catch (IOException e) {
            throw new CustomException("IO error while reading config file: " + fileName, e);
        } catch (URISyntaxException e) {
            throw new CustomException("URI syntax error for config file: " + fileName, e);
        }

        logger.info("Config loaded successfully: platformArea={}, maxWeight={}, loadTime={}, crossingTime={}", area, weight, load, cross);
        return new Config(area, weight, load, cross, unload, ret, vehicles);
    }

    public double getPlatformArea() { return platformArea; }
    public double getMaxWeight() { return maxWeight; }
    public int getLoadTimeSeconds() { return loadTimeSeconds; }
    public int getCrossingTimeSeconds() { return crossingTimeSeconds; }
    public int getUnloadTimeSeconds() { return unloadTimeSeconds; }
    public int getReturnTimeSeconds() { return returnTimeSeconds; }
    public List<VehicleEntry> getVehicles() { return vehicles; }
}
