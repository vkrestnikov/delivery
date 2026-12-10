package microarch.delivery.core.domain.services;

import microarch.delivery.core.domain.model.Courier.Courier;
import microarch.delivery.core.domain.model.Location;
import microarch.delivery.core.domain.model.Order.Order;
import microarch.delivery.core.domain.model.Order.OrderStatus;
import microarch.delivery.core.domain.model.Volume;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

class CourierAssignDomainServiceTest {

    @Test
    void shouldFindNearestCourierWithEnoughFreeVolume() {
        // Arrange
        var location = Location.mustCreate(1, 1);
        var volume = Volume.mustCreate(5);
        var order = Order.mustCreate(UUID.randomUUID(), location, volume);

        var name1 = "Courier1";
        var courierLocation1 = Location.mustCreate(8, 8);
        var volume1 = Volume.mustCreate(8);
        var courier1 = Courier.mustCreate(name1, courierLocation1);
        var assignmentLocation1 = Location.mustCreate(2, 1);
        var orderUuid1 = UUID.randomUUID();
        var orderUuid2 = UUID.randomUUID();
        courier1.assign(orderUuid1, volume1, assignmentLocation1);

        var name2 = "Courier2";
        var courierLocation2 = Location.mustCreate(1, 1);
        var volume2 = Volume.mustCreate(8);
        var courier2 = Courier.mustCreate(name2, courierLocation2);
        var assignmentLocation2 = Location.mustCreate(2, 1);
        var orderUuid3 = UUID.randomUUID();
        var orderUuid4 = UUID.randomUUID();
        courier2.assign(orderUuid3, volume2, assignmentLocation2);
        courier2.assign(orderUuid4, volume2, assignmentLocation2);

        var name3 = "Courier3";
        var courierLocation3 = Location.mustCreate(1, 1);
        var volume3 = Volume.mustCreate(8);
        var courier3 = Courier.mustCreate(name3, courierLocation3);
        var assignmentLocation3 = Location.mustCreate(2, 1);
        var orderUuid5 = UUID.randomUUID();
        var orderUuid6 = UUID.randomUUID();
        courier3.assign(orderUuid5, volume3, assignmentLocation3);

        // Act
        var courierList = List.of(courier1, courier2, courier3);
        var courierAssignDomainService = new CourierAssignDomainServiceImpl();
        var result = courierAssignDomainService.assignOrder(order, courierList);

        // Assert
        assertThat(result.isSuccess()).isTrue();
        assertThat(result.getValue().getName()).isEqualTo("Courier3");
    }

    @Test
    void shouldReturnCourierNotFoundWhenCourierListIsEmpty() {
        // Arrange
        var order = Order.mustCreate(UUID.randomUUID(), Location.mustCreate(1, 1), Volume.mustCreate(5));
        var courierAssignDomainService = new CourierAssignDomainServiceImpl();

        // Act
        var result = courierAssignDomainService.assignOrder(order, List.of());

        // Assert
        assertThat(result.isFailure()).isTrue();
        assertThat(result.getError().getCode()).isEqualTo("courier.for.order.not.found");
        assertThat(order.getStatus()).isEqualTo(OrderStatus.CREATED);
    }

    @Test
    void shouldReturnCourierNotFoundWhenAllCouriersHaveInsufficientFreeVolume() {
        // Arrange
        var location = Location.mustCreate(1, 1);
        var order = Order.mustCreate(UUID.randomUUID(), location, Volume.mustCreate(5));
        var courier1 = Courier.mustCreate("Courier1", location);
        var courier2 = Courier.mustCreate("Courier2", Location.mustCreate(2, 1));
        assertThat(courier1.assign(UUID.randomUUID(), Volume.mustCreate(16), location).isSuccess()).isTrue();
        assertThat(courier2.assign(UUID.randomUUID(), Volume.mustCreate(17), location).isSuccess()).isTrue();
        var courierAssignDomainService = new CourierAssignDomainServiceImpl();

        // Act
        var result = courierAssignDomainService.assignOrder(order, List.of(courier1, courier2));

        // Assert
        assertThat(result.isFailure()).isTrue();
        assertThat(result.getError().getCode()).isEqualTo("courier.for.order.not.found");
        assertThat(order.getStatus()).isEqualTo(OrderStatus.CREATED);
    }

    @Test
    void shouldAssignCourierWithExactlyEnoughFreeVolume() {
        // Arrange
        var location = Location.mustCreate(1, 1);
        var order = Order.mustCreate(UUID.randomUUID(), location, Volume.mustCreate(5));
        var courier = Courier.mustCreate("Courier", location);
        assertThat(courier.assign(UUID.randomUUID(), Volume.mustCreate(15), location).isSuccess()).isTrue();
        var courierAssignDomainService = new CourierAssignDomainServiceImpl();

        // Act
        var result = courierAssignDomainService.assignOrder(order, List.of(courier));

        // Assert
        assertThat(result.isSuccess()).isTrue();
        assertThat(result.getValue()).isSameAs(courier);
        assertThat(courier.getAssignments()
                        .stream()
                        .filter(assignment -> assignment.getOrderId().equals(order.getId())).count())
                .isEqualTo(1);
        assertThat(courier.getFreeVolume()).isEqualTo(Volume.mustCreate(0));
        assertThat(order.getStatus()).isEqualTo(OrderStatus.ASSIGNED);
    }

    @Test
    void shouldRejectAlreadyAssignedOrder() {
        // Arrange
        var location = Location.mustCreate(1, 1);
        var order = Order.mustCreate(UUID.randomUUID(), location, Volume.mustCreate(5));
        assertThat(order.assign().isSuccess()).isTrue();
        var courier = Courier.mustCreate("Courier", location);
        var courierAssignDomainService = new CourierAssignDomainServiceImpl();

        // Act
        var result = courierAssignDomainService.assignOrder(order, List.of(courier));

        // Assert
        assertThat(result.isFailure()).isTrue();
        assertThat(result.getError().getCode()).isEqualTo("order.must.have.created.state");
        assertThat(courier.getAssignments().isEmpty()).isTrue();
    }

    @Test
    void shouldChooseNearestCourierEvenWhenFartherCouriersFollowIt() {
        // Arrange
        var order = Order.mustCreate(UUID.randomUUID(), Location.mustCreate(1, 1), Volume.mustCreate(5));
        var nearer = Courier.mustCreate("Nearer courier", Location.mustCreate(2, 1));
        var farther = Courier.mustCreate("Farther courier", Location.mustCreate(4, 1));
        var farthest = Courier.mustCreate("Farthest courier", Location.mustCreate(8, 8));
        var courierAssignDomainService = new CourierAssignDomainServiceImpl();

        // Act
        var result = courierAssignDomainService.assignOrder(order, List.of(nearer, farther, farthest));

        // Assert
        assertThat(result.isSuccess()).isTrue();
        assertThat(result.getValue()).isSameAs(nearer);
    }
}
