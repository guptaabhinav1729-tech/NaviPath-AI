package com.navipath.ai.auth.entity;

public enum JourneyType {
    DISCOVER,
    SWITCH,
    ADVANCE;

    public static JourneyType fromNullable(String raw) {
        if (raw == null || raw.isBlank()) {
            return null;
        }
        return JourneyType.valueOf(raw.trim().toUpperCase());
    }
}
