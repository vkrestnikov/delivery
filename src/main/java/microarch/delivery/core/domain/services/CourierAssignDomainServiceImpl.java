package microarch.delivery.core.domain.services;

import libs.errs.Error;
import libs.errs.Result;
import microarch.delivery.core.domain.model.Courier.Assignment;
import microarch.delivery.core.domain.model.Courier.Courier;
import microarch.delivery.core.domain.model.Location;
import microarch.delivery.core.domain.model.Order.Order;
import microarch.delivery.core.domain.model.Order.OrderStatus;
import microarch.delivery.core.domain.model.Volume;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.Objects;

@Service
public final class CourierAssignDomainServiceImpl implements CourierAssignDomainService {

    @Override
    public Result<Courier, Error> assignOrder(Order order, List<Courier> courierList) {
        Objects.requireNonNull(order, "order");
        Objects.requireNonNull(courierList, "courierList");
        if (order.getStatus() != OrderStatus.CREATED) {
            return Result.failure(Errors.OrderMustHaveCreatedState());
        }
        Volume orderVolume = order.getVolume();
        Location orderLocation = order.getLocation();

//        Comparator<Courier> comparator =
//                (courier1, courier2) -> orderLocation.distance(courier1.getLocation());
        Comparator<Courier> byDistance = Comparator.comparingInt(
                courier -> orderLocation.distance(courier.getLocation())
        );
        var nearestCourier = courierList
                .stream()
                .filter(courier -> courier.getFreeVolume().compareTo(orderVolume) >= 0)
                .min(byDistance);
        if (nearestCourier.isPresent()) {
            var courierAssignmentResult = nearestCourier
                    .get()
                    .assign(order.getId(), order.getVolume(), order.getLocation());
            if (courierAssignmentResult.isFailure()) {
                return Result.failure(courierAssignmentResult.getError());
            }
            var orderAssignmentResult = order.assign();
            if (orderAssignmentResult.isFailure()) {
                return Result.failure(orderAssignmentResult.getError());
            }
            return Result.success(nearestCourier.get());
        } else {
            return Result.failure(Errors.courierForOrderNotFound());
        }
    }

    public static class Errors {
        public static Error OrderMustHaveCreatedState() {
            return Error.of("order.must.have.created.state",
                    "Order must have created state");
        }

        public static Error courierForOrderNotFound() {
            return Error.of("courier.for.order.not.found",
                    "Cannot find suitable courier for the order");
        }
    }

}
