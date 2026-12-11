package edu.regis.msds640.logprivacy;

/**
 * Fictional login request used only for the logging study.
 * The email and password are designated sensitive fields.
 */
public record LoginRequest(String email, String password) {
}
