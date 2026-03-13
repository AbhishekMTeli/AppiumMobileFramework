package com.mobile.enums;

public enum Platform {
    ANDROID,
    IOS;

    public static Platform fromString(String platform) {
        for (Platform p : Platform.values()) {
            if (p.name().equalsIgnoreCase(platform)) {
                return p;
            }
        }
        throw new IllegalArgumentException("Unsupported platform: " + platform + ". Use ANDROID or IOS.");
    }
}
