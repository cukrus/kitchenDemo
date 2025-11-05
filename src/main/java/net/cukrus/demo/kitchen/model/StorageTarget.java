package net.cukrus.demo.kitchen.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.Getter;

@Getter
public enum StorageTarget {
    HEATER("heater"),
    COOLER("cooler"),
    SHELF("shelf");

    final String label;

    StorageTarget(String label) {
        this.label = label;
    }

    @JsonValue
    public String toJson() {
        return label;
    }

    @JsonCreator
    public static StorageTarget fromJson(String label) {
        for (StorageTarget val : values()) {
            if (val.label.equalsIgnoreCase(label)) {
                return val;
            }
        }
        throw new IllegalArgumentException("Unknown StorageTarget label: " + label);
    }
}
