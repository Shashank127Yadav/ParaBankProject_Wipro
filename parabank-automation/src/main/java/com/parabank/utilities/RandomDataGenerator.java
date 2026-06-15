package com.parabank.utilities;

import java.util.concurrent.ThreadLocalRandom;

/**
 * Generates unique / random test data so each execution registers a brand-new
 * user. The username combines a fixed prefix with the current epoch millis,
 * which guarantees uniqueness across runs.
 */
public final class RandomDataGenerator {

    private RandomDataGenerator() {
    }

    /** e.g. {@code user_1717862400123} - unique for every execution. */
    public static String generateUsername() {
        return "user_" + System.currentTimeMillis();
    }

    /** A reasonably strong, fixed-format password good enough for the demo app. */
    public static String generatePassword() {
        return "Pass@" + ThreadLocalRandom.current().nextInt(1000, 9999);
    }

    public static String randomFirstName() {
        String[] names = {"John", "Jane", "Alex", "Sara", "Mike", "Emma", "Liam", "Olivia"};
        return names[ThreadLocalRandom.current().nextInt(names.length)];
    }

    public static String randomLastName() {
        String[] names = {"Smith", "Brown", "Taylor", "Wilson", "Davis", "Clark", "Lewis", "Walker"};
        return names[ThreadLocalRandom.current().nextInt(names.length)];
    }

    public static String randomCity() {
        String[] cities = {"Chicago", "Austin", "Denver", "Seattle", "Boston", "Dallas", "Phoenix"};
        return cities[ThreadLocalRandom.current().nextInt(cities.length)];
    }

    public static String randomState() {
        String[] states = {"IL", "TX", "CO", "WA", "MA", "AZ", "CA", "NY"};
        return states[ThreadLocalRandom.current().nextInt(states.length)];
    }

    public static String randomStreetAddress() {
        return ThreadLocalRandom.current().nextInt(100, 9999) + " Main Street";
    }

    /** 5-digit US-style zip code. */
    public static String randomZipCode() {
        return String.valueOf(ThreadLocalRandom.current().nextInt(10000, 99999));
    }

    /** 10-digit phone number. */
    public static String randomPhoneNumber() {
        return String.valueOf(ThreadLocalRandom.current().nextLong(1_000_000_000L, 9_999_999_999L));
    }

    /** 9-digit SSN. */
    public static String randomSsn() {
        return String.valueOf(ThreadLocalRandom.current().nextInt(100_000_000, 999_999_999));
    }
}
