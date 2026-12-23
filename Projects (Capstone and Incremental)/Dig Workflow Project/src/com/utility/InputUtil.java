package com.utility;

import java.util.Arrays;
import java.util.List;
import java.util.Scanner;

/**
 * Simple console input helpers to keep controllers clean and easy to read.
 */
public class InputUtil {

    public static String readLine(Scanner sc, String prompt) {
        IO.println(prompt);
        return sc.nextLine().trim();
    }

    public static int readInt(Scanner sc, String prompt) {
        while (true) {
            IO.println(prompt);
            try {
                return Integer.parseInt(sc.nextLine().trim());
            } catch (NumberFormatException e) {
                IO.println("Invalid number, please try again.");
            }
        }
    }

    public static double readDouble(Scanner sc, String prompt) {
        while (true) {
            IO.println(prompt);
            try {
                return Double.parseDouble(sc.nextLine().trim());
            } catch (NumberFormatException e) {
                IO.println("Invalid amount, please try again.");
            }
        }
    }

    public static List<String> readCommaList(Scanner sc, String prompt) {
        IO.println(prompt);
        return Arrays.stream(sc.nextLine().split(","))
                .map(String::trim)
                .filter(s -> !s.isBlank())
                .toList();
    }
}
