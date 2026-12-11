package edu.regis.msds640.logprivacy;

public record CheckoutRequest(String cardNumber, String cvv, double amount) {
}
