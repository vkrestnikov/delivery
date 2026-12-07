package microarch.delivery.core.domain.model.Order;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import microarch.delivery.core.domain.model.Status;

public enum OrderStatus {
    CREATED,
    ASSIGNED,
    COMPLETED;

    @JsonCreator
    public static Status fromValue(String value) {
        return Status.valueOf(value.toUpperCase());
    }

    @JsonValue
    public String toValue() {
        return name().toLowerCase();
    }
}
