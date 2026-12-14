package microarch.delivery.core.application.commands;

import microarch.delivery.core.domain.model.Courier.Assignment;
import microarch.delivery.core.domain.model.Courier.Courier;
import microarch.delivery.core.domain.model.Location;
import microarch.delivery.core.domain.model.Order.Order;
import microarch.delivery.core.domain.model.Order.OrderStatus;
import microarch.delivery.core.domain.model.Status;
import microarch.delivery.core.domain.model.Volume;
import microarch.delivery.core.ports.CourierRepository;
import microarch.delivery.core.ports.OrderRepository;
import org.junit.jupiter.api.Test;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class CompleteOrderCommandHandlerTest {

    private final OrderRepository orderRepository = mock(OrderRepository.class);
    private final CourierRepository courierRepository = mock(CourierRepository.class);

    @Test
    void CompleteOrderCommandHandler_ShouldSaveCompletedOrderAndCourier_WhenCourierIsOneStepAway() {
        var order = Order.mustCreate(UUID.randomUUID(), Location.mustCreate(3, 3), Volume.mustCreate(2));
        var courier = Courier.mustCreate("Courier", Location.mustCreate(3, 4));
        order.assign();
        courier.assign(order.getId(), order.getVolume(), order.getLocation());
        when(orderRepository.findById(order.getId())).thenReturn(Optional.of(order));
        when(courierRepository.findById(courier.getId())).thenReturn(Optional.of(courier));
        var handler = new CompleteOrderCommandHandlerImpl(courierRepository, orderRepository);
        var command = CompleteOrderCommand.create(courier.getId(), order.getId()).getValue();

        var result = handler.handle(command);

        assertTrue(result.isSuccess());
        assertEquals(OrderStatus.COMPLETED, order.getStatus());
        assertEquals(Status.COMPLETED, courier.getAssignments().getFirst().getStatus());
        assertEquals(Volume.mustCreate(0), courier.getTotalVolume());
        verify(orderRepository).save(order);
        verify(courierRepository).save(courier);
    }

    @Test
    void CompleteOrderCommandHandler_ShouldNotSave_WhenCourierIsTooFarAway() {
        var order = Order.mustCreate(UUID.randomUUID(), Location.mustCreate(3, 3), Volume.mustCreate(2));
        var courier = Courier.mustCreate("Courier", Location.mustCreate(3, 5));
        order.assign();
        courier.assign(order.getId(), order.getVolume(), order.getLocation());
        when(orderRepository.findById(order.getId())).thenReturn(Optional.of(order));
        when(courierRepository.findById(courier.getId())).thenReturn(Optional.of(courier));
        var handler = new CompleteOrderCommandHandlerImpl(courierRepository, orderRepository);
        var command = CompleteOrderCommand.create(courier.getId(), order.getId()).getValue();

        var result = handler.handle(command);

        assertTrue(result.isFailure());
        assertEquals(Assignment.Errors.courierTooFarFromAssignment(), result.getError());
        assertEquals(OrderStatus.ASSIGNED, order.getStatus());
        assertEquals(Status.ASSIGNED, courier.getAssignments().getFirst().getStatus());
        assertEquals(order.getVolume(), courier.getTotalVolume());
        verify(orderRepository, never()).save(any());
        verify(courierRepository, never()).save(any());
    }
}
