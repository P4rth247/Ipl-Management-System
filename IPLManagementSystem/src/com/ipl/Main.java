package com.ipl;

import com.ipl.data.IPLDataLoader;
import com.ipl.exception.DataLoadException;
import com.ipl.service.IPLManager;
import com.ipl.ui.IPLConsoleApp;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Entry point for the IPL Management System Using Java (OOP).
 * Automatically locates matches.csv and deliveries.csv in ./data or ~/Downloads,
 * loads tournament records, and launches the interactive console application.
 */
public class Main {
    public static void main(String[] args) {
        Path matchesPath = resolveDatasetPath(args.length > 0 ? args[0] : null, "matches.csv");
        Path deliveriesPath = resolveDatasetPath(args.length > 1 ? args[1] : null, "deliveries.csv");

        System.out.println("Initializing IPL Management System...");
        if (matchesPath != null) {
            System.out.println("  Matches CSV    : " + matchesPath.toAbsolutePath());
        }
        if (deliveriesPath != null) {
            System.out.println("  Deliveries CSV : " + deliveriesPath.toAbsolutePath());
        }

        IPLManager manager = new IPLManager();
        IPLDataLoader loader = new IPLDataLoader();
        long start = System.currentTimeMillis();

        try {
            loader.loadAll(manager, matchesPath, deliveriesPath);
            long elapsed = System.currentTimeMillis() - start;
            System.out.printf("Loaded %d teams, %d players, %d matches, %,d deliveries in %d ms.%n",
                    manager.getAllTeams().size(),
                    manager.getAllPlayers().size(),
                    manager.getAllMatches().size(),
                    manager.getTotalDeliveriesCount(),
                    elapsed);
        } catch (DataLoadException e) {
            System.out.println("Warning: " + e.getMessage());
            System.out.println("Starting with an empty tournament repository.");
        }

        IPLConsoleApp app = new IPLConsoleApp(manager);
        app.start();
    }

    private static Path resolveDatasetPath(String explicitArg, String fileName) {
        if (explicitArg != null && !explicitArg.isBlank()) {
            Path p = Paths.get(explicitArg);
            if (Files.exists(p)) {
                return p;
            }
        }
        Path localData = Paths.get("data", fileName);
        if (Files.exists(localData)) {
            return localData;
        }
        Path currentDir = Paths.get(fileName);
        if (Files.exists(currentDir)) {
            return currentDir;
        }
        Path downloads = Paths.get(System.getProperty("user.home"), "Downloads", fileName);
        if (Files.exists(downloads)) {
            return downloads;
        }
        return null;
    }
}
