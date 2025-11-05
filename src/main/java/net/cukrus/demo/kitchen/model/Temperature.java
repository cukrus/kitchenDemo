package net.cukrus.demo.kitchen.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.Getter;

@Getter
public enum Temperature {
    COLD("cold", StorageTarget.COOLER),
    HOT("hot", StorageTarget.HEATER),
    ROOM("room", StorageTarget.SHELF);

    final String label;
    final StorageTarget target;

    Temperature(String label, StorageTarget target) {
        this.label = label;
        this.target = target;
    }

    public Temperature getOpposite() {
        if (this == HOT) {
            return COLD;
        }
        if (this == COLD) {
            return HOT;
        }
        return null;
    }

    @JsonValue
    public String toJson() {
        return label;
    }

    @JsonCreator
    public static Temperature fromJson(String label) {
        for (Temperature val : values()) {
            if (val.label.equalsIgnoreCase(label)) {
                return val;
            }
        }
        throw new IllegalArgumentException("Unknown Temperature label: " + label);
    }
}
