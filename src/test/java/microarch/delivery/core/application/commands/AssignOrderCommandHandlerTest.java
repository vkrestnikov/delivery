package microarch.delivery.core.application.commands;

import microarch.delivery.core.domain.model.Courier.Courier;
import microarch.delivery.core.domain.model.Location;
import microarch.delivery.core.domain.model.Order.Order;
import microarch.delivery.core.domain.model.Order.OrderStatus;
import microarch.delivery.core.domain.model.Status;
import microarch.delivery.core.domain.model.Volume;
import microarch.delivery.core.domain.services.CourierAssignDomainServiceImpl;
import microarch.delivery.core.ports.CourierRepository;
import microarch.delivery.core.ports.OrderRepository;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AssignOrderCommandHandlerTest {

    private final OrderRepository orderRepository = mock(OrderRepository.class);
    private final CourierRepository courierRepository = mock(CourierRepository.class);

    @Test
    void AssignOrderCommandHandler_ShouldSaveAssignedOrderAndCourier_WhenCourierIsAvailable() {
        var order = Order.mustCreate(UUID.randomUUID(), Location.mustCreate(3, 3), Volume.mustCreate(2));
        var courier = Courier.mustCreate("Courier", Location.mustCreate(3, 4));
        when(orderRepository.findAnyNewlyCreated()).thenReturn(Optional.of(order));
        when(courierRepository.findAll()).thenReturn(List.of(courier));
        var handler = new AssignOrderCommandHandlerImpl(orderRepository, courierRepository,
                new CourierAssignDomainServiceImpl());
        var command = AssignOrderCommand.create().getValue();

        var result = handler.handle(command);

        assertTrue(result.isSuccess());
        assertEquals(OrderStatus.ASSIGNED, order.getStatus());
        assertEquals(1, courier.getAssignments().size());
        var assignment = courier.getAssignments().getFirst();
        assertEquals(order.getId(), assignment.getOrderId());
        assertEquals(Status.ASSIGNED, assignment.getStatus());
        verify(orderRepository).save(order);
        verify(courierRepository).save(courier);
    }

    @Test
    void AssignOrderCommandHandler_ShouldNotSave_WhenNoCourierIsAvailable() {
        var order = Order.mustCreate(UUID.randomUUID(), Location.mustCreate(3, 3), Volume.mustCreate(2));
        when(orderRepository.findAnyNewlyCreated()).thenReturn(Optional.of(order));
        when(courierRepository.findAll()).thenReturn(List.of());
        var handler = new AssignOrderCommandHandlerImpl(orderRepository, courierRepository,
                new CourierAssignDomainServiceImpl());
        var command = AssignOrderCommand.create().getValue();

        var result = handler.handle(command);

        assertTrue(result.isFailure());
        assertEquals(CourierAssignDomainServiceImpl.Errors.courierForOrderNotFound(), result.getError());
        assertEquals(OrderStatus.CREATED, order.getStatus());
        verify(orderRepository, never()).save(any());
        verify(courierRepository, never()).save(any());
    }
}
