package microarch.delivery.core.application.commands;

import microarch.delivery.core.domain.model.Location;
import microarch.delivery.core.domain.model.Order.Order;
import microarch.delivery.core.domain.model.Order.OrderStatus;
import microarch.delivery.core.domain.model.Volume;
import microarch.delivery.core.ports.GeoClient;
import microarch.delivery.core.ports.OrderRepository;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class CreateOrderCommandHandlerTest {
    private final OrderRepository orderRepository = mock(OrderRepository.class);
    private final GeoClient geoClient = mock(GeoClient.class);

    @Test
    void CreateOrderCommandHandler_ShouldSaveCreatedOrder_WhenOrderIsNew() {
        var orderId = UUID.randomUUID();
        when(orderRepository.findById(orderId)).thenReturn(Optional.empty());
        when(geoClient.getLocation("Country, City, Street, 1, 2")).thenReturn(Location.mustCreate(4, 5));
        var handler = new CreateOrderCommandHandlerImpl(orderRepository, geoClient);
        var command = CreateOrderCommand.create(orderId, "Country", "City", "Street", "1", "2", 3).getValue();

        var result = handler.handle(command);

        assertTrue(result.isSuccess());
        var savedOrder = ArgumentCaptor.forClass(Order.class);
        verify(orderRepository).save(savedOrder.capture());
        assertEquals(orderId, savedOrder.getValue().getId());
        assertEquals(Location.mustCreate(4, 5), savedOrder.getValue().getLocation());
        assertEquals(Volume.mustCreate(3), savedOrder.getValue().getVolume());
        assertEquals(OrderStatus.CREATED, savedOrder.getValue().getStatus());
    }

    @Test
    void CreateOrderCommandHandler_ShouldNotSaveAgain_WhenOrderAlreadyExists() {
        var order = Order.mustCreate(UUID.randomUUID(), Location.mustCreate(3, 3), Volume.mustCreate(2));
        when(orderRepository.findById(order.getId())).thenReturn(Optional.of(order));
        var handler = new CreateOrderCommandHandlerImpl(orderRepository, geoClient);
        var command = CreateOrderCommand.create(order.getId(), "Country", "City", "Street", "1", "2", 3).getValue();

        var result = handler.handle(command);

        assertTrue(result.isSuccess());
        verify(orderRepository).findById(order.getId());
        verify(orderRepository, never()).save(any());
    }
}
