package com.se423l.event.model;

/**
 * Outcome status of processing a registration request.
 */
public enum RegistrationStatus {
    CONFIRMED,
    DUPLICATE_REJECTED,
    SESSION_FULL,
    SESSION_NOT_FOUND,
    FAILED
}
