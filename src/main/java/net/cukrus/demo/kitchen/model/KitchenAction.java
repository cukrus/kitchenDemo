package net.cukrus.demo.kitchen.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.Getter;

@Getter
public enum KitchenAction {
    PLACE("place"),
    MOVE("move"),
    PICKUP("pickup"),
    DISCARD("discard");

    final String label;

    KitchenAction(String label) {
        this.label = label;
    }

    @JsonValue
    public String toJson() {
        return label;
    }

    @JsonCreator
    public static KitchenAction fromJson(String label) {
        for (KitchenAction val : values()) {
            if (val.label.equalsIgnoreCase(label)) {
                return val;
            }
        }
        throw new IllegalArgumentException("Unknown KitchenAction label: " + label);
    }
}
