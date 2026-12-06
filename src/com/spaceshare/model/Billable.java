package com.spaceshare.model;

import java.math.BigDecimal;

public interface Billable {
    // Calculates the price for the requested number of hours.
    BigDecimal calculateCost(int durationHours);
}
