package edu.regis.msds640.logprivacy;

public record WebhookPayload(String eventType, String customerEmail, String accountId) {
}
