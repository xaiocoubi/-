package com.test.user.utils;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Random;

public class RandomDataUtil {

    private static final Random RANDOM = new Random();

    private RandomDataUtil() {
    }

    public static String randomUsername() {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmssSSS"));
        return "test_user_" + timestamp + RANDOM.nextInt(1000);
    }

    public static String randomUsername(String prefix) {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmssSSS"));
        return prefix + timestamp + RANDOM.nextInt(1000);
    }

    public static String randomPhone() {
        StringBuilder phone = new StringBuilder("138");
        for (int i = 0; i < 8; i++) {
            phone.append(RANDOM.nextInt(10));
        }
        return phone.toString();
    }

    public static String randomEmail(String username) {
        return username + "@test.com";
    }
}