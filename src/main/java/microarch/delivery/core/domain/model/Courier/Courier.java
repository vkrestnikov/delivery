package microarch.delivery.core.domain.model.Courier;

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
import microarch.delivery.core.domain.model.Status;
import microarch.delivery.core.domain.model.Volume;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

@Entity
@Table(name = "couriers")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public final class Courier extends Aggregate<UUID> {
    private static final Volume MAX_VOLUME = Volume.mustCreate(20);

    @OneToMany(
            cascade = CascadeType.ALL,
            orphanRemoval = true,
            fetch = FetchType.EAGER
    )
    @JoinColumn(name = "order_id", nullable = false)
    private final List<Assignment> assignments = new ArrayList<>();

    @Column(name = "name")
    private String name;

    @Embedded
    private Location location;

    @Embedded
    @AttributeOverride(
            name = "value",
            column = @Column(name = "total_volume", nullable = false)
    )
    private Volume totalVolume = Volume.mustCreate(0);

    private Courier(UUID id, String name, Location location) {
        super(id);
        this.name = name;
        this.location = location;
    }

    public static Result<Courier, Error> create(String name, Location location) {
        var err = Guard.againstNullOrEmpty(name, "name");
        if (err != null)
            return Result.failure(err);
        Objects.requireNonNull(location, "location");

        var courier = new Courier(UUID.randomUUID(), name, location);
        return Result.success(courier);
    }

    public static Courier mustCreate(String name, Location location) {
        return create(name, location).getValueOrThrow();
    }

    public Volume getFreeVolume() {
        var freeVolume = MAX_VOLUME.del(totalVolume);
        return freeVolume.getValue();
    }

    public UnitResult<Error> assign(UUID orderId, Volume volume, Location assignmentLocation) {
        Objects.requireNonNull(orderId, "orderId");
        Objects.requireNonNull(volume, "volume");
        Objects.requireNonNull(assignmentLocation, "assignmentLocation");

        boolean isExists = assignments
                .stream()
                .anyMatch(assignment -> assignment.getOrderId().equals(orderId));
        if (isExists) {
            return UnitResult.success();
        }

        var newVolumeResult = this.totalVolume.add(volume, MAX_VOLUME);

        if (newVolumeResult.isFailure()) {
            return UnitResult.failure(Errors.courierTooMuchVolume());
        }

        var assignmentResult = Assignment.create(orderId, volume, Status.ASSIGNED, assignmentLocation);
        if (assignmentResult.isFailure()) {
            return UnitResult.failure(assignmentResult.getError());
        }
        assignments.add(assignmentResult.getValue());

        this.totalVolume = newVolumeResult.getValue();
        return UnitResult.success();
    }

    public UnitResult<Error> completeAssignment(UUID orderId) {
        Objects.requireNonNull(orderId, "orderId");
        var assignment = assignments
                .stream()
                .filter(item -> item.getStatus().equals(Status.ASSIGNED) && item.getOrderId().equals(orderId))
                .findAny();

        if (assignment.isEmpty()) {
            return UnitResult.failure(Errors.courierCannotFindAssignment());
        }

        var completeResult = assignment.get().complete(location);
        if (completeResult.isFailure()) {
            return completeResult;
        }
        var newVolumeResult = totalVolume.del(assignment.get().getVolume());
        if (newVolumeResult.isFailure()) {
            return UnitResult.failure(newVolumeResult.getError());
        }
        totalVolume = newVolumeResult.getValue();

        return UnitResult.success();
    }

    public UnitResult<Error> changeLocation(Location newLocation) {
        Objects.requireNonNull(newLocation, "newLocation");
        if (newLocation.distance(location) > 1)
            return UnitResult.failure(Errors.courierTooFarFromCurrentLocation());

        this.location = newLocation;
        return UnitResult.success();
    }

    public static class Errors {
        public static Error courierTooMuchVolume() {
            return Error.of("courier.too.much.volume.assigned",
                    "Слишком большая нагрузка на курьера");
        }

        public static Error courierCannotFindAssignment() {
            return Error.of("courier.cannot.find.assignment",
                    "Назначение курьера не найдено");
        }

        public static Error courierTooFarFromCurrentLocation() {
            return Error.of("courier.too.far.from.current.location",
                    "Курьер слишком далеко от текущей позиции");
        }
    }
}