package microarch.delivery.core.domain.model.Order;

import jakarta.persistence.*;
import libs.ddd.Aggregate;
import libs.errs.Error;
import libs.errs.Guard;
import libs.errs.Result;
import libs.errs.UnitResult;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import microarch.delivery.core.domain.model.Location;
import microarch.delivery.core.domain.model.Volume;

import java.util.Objects;
import java.util.UUID;

@Entity
@Table(name = "orders")
@Getter
@NoArgsConstructor(force = true, access = AccessLevel.PROTECTED)
public final class Order extends Aggregate<UUID> {
    @Column(name = "location")
    private Location location;

    @Column(name = "volume")
    private Volume volume;

    @Enumerated(EnumType.STRING)
    @Column(name = "status")
    private OrderStatus status;

    private Order(UUID id, Location location, Volume volume, OrderStatus status) {
        this.id = id;
        this.location = location;
        this.volume = volume;
        this.status = status;
    }

    public static Result<Order, Error> create(UUID id, Location location, Volume volume) {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(location, "location");
        Objects.requireNonNull(volume, "volume");
        var err = Guard.againstNullOrEmpty(id, "id");
        if (err != null)
            return Result.failure(err);

        OrderStatus status = OrderStatus.CREATED;
        var good = new Order(id, location, volume, status);
        return Result.success(good);
    }

    public static Order mustCreate(UUID id, Location location, Volume volume) {
        return create(id, location, volume).getValueOrThrow();
    }

    public UnitResult<Error> assign() {
        if (this.status != OrderStatus.CREATED) {
            return UnitResult.failure(Errors.notCreatedState());
        }
        this.status = OrderStatus.ASSIGNED;
        return UnitResult.success();
    }

    public UnitResult<Error> complete() {
        if (this.status != OrderStatus.ASSIGNED) {
            return UnitResult.failure(Errors.notAssignedState());
        }
        this.status = OrderStatus.COMPLETED;
        return UnitResult.success();
    }

    public static final class Errors {
        public static Error notCreatedState() {
            return Error.of(
                    "order.is.not.created.state",
                    "Заказ не в статусе CREATED"
            );
        }
        public static Error notAssignedState() {
            return Error.of(
                    "order.is.not.assigned.state",
                    "Заказ не в статусе ASSIGNED"
            );
        }
    }
}