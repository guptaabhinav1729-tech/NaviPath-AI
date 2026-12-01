package com.navipath.ai.auth.entity;

public enum RevocationReason {
    LOGOUT,
    ROTATED,
    REUSE_DETECTED,
    EXPIRED,
    PASSWORD_CHANGE,
    ACCOUNT_DELETED
}
