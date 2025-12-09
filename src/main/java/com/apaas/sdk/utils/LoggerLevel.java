package com.apaas.sdk.utils;

public enum LoggerLevel {
    FATAL(0),
    ERROR(1),
    WARN(2),
    INFO(3),
    DEBUG(4),
    TRACE(5);

    private final int level;

    LoggerLevel(int level) {
        this.level = level;
    }

    public int getLevel() {
        return level;
    }

    public boolean isEnabled(LoggerLevel threshold) {
        return this.level <= threshold.level;
    }
}
