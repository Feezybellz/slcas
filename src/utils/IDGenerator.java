package utils;

import java.util.UUID;

public class IDGenerator {
    public static String generateID() {
        return "ID-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }
}
