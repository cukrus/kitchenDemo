package net.cukrus.demo.kitchen.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

/**
 * @param id A short identifier (e.g., e6bc2) used to identify the correct order at pick up.
 * @param name The name of food (e.g., Cheese Pizza).
 * @param temp Ideal storage temperature: hot, cold or room.
 * @param price Order price in dollars.
 * @param freshness Duration (in seconds) the food remains fresh at its ideal temperature.
 */
public record OrderDto(@NotBlank String id, String name, @NotNull Temperature temp, Integer price, @NotNull @Positive Long freshness) {
    /**
     * @param freshness new freshness value
     * @return copy of this OrderDto with new freshness
     */
    public OrderDto copyWithFreshness(long freshness) {
        return new OrderDto(id, name, temp, price, freshness);
    }
}
