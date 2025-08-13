package com.iprody.crm.product_service.model;

/**
 * Currency code by ISO 4217.
 */
public enum CurrencyCode {
    USD("US Dollar"),
    EUR("Euro"),
    GBP("British Pound Sterling"),
    JPY("Japanese Yen"),
    CHF("Swiss Franc"),
    CNY("Chinese Yuan"),
    AUD("Australian Dollar"),
    CAD("Canadian Dollar"),
    SEK("Swedish Krona"),
    NOK("Norwegian Krone"),
    DKK("Danish Krone"),
    PLN("Polish Zloty"),
    CZK("Czech Koruna"),
    HUF("Hungarian Forint"),
    RUB("Russian Ruble"),
    INR("Indian Rupee"),
    BRL("Brazilian Real"),
    ZAR("South African Rand"),
    SGD("Singapore Dollar"),
    HKD("Hong Kong Dollar");

    private final String description;

    CurrencyCode(String description) {
        this.description = description;
    }

    /**
     * Get full name of Currency
     */
    public String getDescription() {
        return description;
    }
}
