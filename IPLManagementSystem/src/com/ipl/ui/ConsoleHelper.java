package com.ipl.ui;

import java.util.List;
import java.util.Scanner;

/**
 * Provides safe, validated console I/O and formatting helpers.
 */
public class ConsoleHelper {
    private final Scanner scanner;

    public ConsoleHelper(Scanner scanner) {
        this.scanner = scanner;
    }

    public void printHeader(String title) {
        String bar = "=".repeat(82);
        System.out.println();
        System.out.println(bar);
        System.out.println("  " + title);
        System.out.println(bar);
    }

    public void printSubHeader(String title) {
        System.out.println();
        System.out.println("--- " + title + " " + "-".repeat(Math.max(4, 76 - title.length())));
    }

    public String readLine(String prompt) {
        System.out.print(prompt);
        return scanner.hasNextLine() ? scanner.nextLine().trim() : "";
    }

    public String readNonEmptyLine(String prompt) {
        while (true) {
            String input = readLine(prompt);
            if (!input.isEmpty()) {
                return input;
            }
            System.out.println("  [!] Input cannot be empty. Please try again.");
        }
    }

    public int readInt(String prompt, int min, int max) {
        while (true) {
            String raw = readLine(prompt);
            try {
                int val = Integer.parseInt(raw);
                if (val >= min && val <= max) {
                    return val;
                }
                System.out.printf("  [!] Please enter a number between %d and %d.%n", min, max);
            } catch (NumberFormatException e) {
                System.out.println("  [!] Invalid number. Please try again.");
            }
        }
    }

    public int readIntOrDefault(String prompt, int defaultVal) {
        String raw = readLine(prompt);
        if (raw.isEmpty()) {
            return defaultVal;
        }
        try {
            return Integer.parseInt(raw);
        } catch (NumberFormatException e) {
            System.out.println("  [!] Invalid number; using default: " + defaultVal);
            return defaultVal;
        }
    }

    public void pause() {
        System.out.print("\nPress [Enter] to continue...");
        if (scanner.hasNextLine()) {
            scanner.nextLine();
        }
    }

    public <T> void printPaginated(List<T> items, int pageSize, java.util.function.Function<T, String> formatter) {
        if (items == null || items.isEmpty()) {
            System.out.println("  (No records found.)");
            return;
        }
        int total = items.size();
        int startIdx = 0;
        while (startIdx < total) {
            int end = Math.min(startIdx + pageSize, total);
            for (int i = startIdx; i < end; i++) {
                System.out.println("  " + formatter.apply(items.get(i)));
            }
            if (end < total) {
                String ans = readLine(String.format("%nShowing %d-%d of %d. Press [Enter] for more, or 'q' to stop: ",
                        startIdx + 1, end, total));
                if (ans.equalsIgnoreCase("q")) {
                    break;
                }
            }
            startIdx = end;
        }
    }
}
