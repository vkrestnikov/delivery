package microarch.delivery.adapters.in.kafka;

import libs.errs.Error;
import libs.errs.UnitResult;
import microarch.delivery.core.application.commands.CreateOrderCommand;
import microarch.delivery.core.application.commands.CreateOrderCommandHandler;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import queues.basket.events.BasketEventsProto;

import java.nio.charset.StandardCharsets;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class BasketEventsConsumerTest {
    private CreateOrderCommandHandler handler;
    private BasketEventsConsumer consumer;

    @BeforeEach
    void setUp() {
        handler = mock(CreateOrderCommandHandler.class);
        consumer = new BasketEventsConsumer(handler);
    }

    @Test
    void listen_ValidEvent_DelegatesCommand() {
        when(handler.handle(any(CreateOrderCommand.class))).thenReturn(UnitResult.success());

        consumer.listen(validEvent().toByteArray());

        verify(handler).handle(any(CreateOrderCommand.class));
    }

    @Test
    void listen_MalformedProtobuf_DiscardsRecord() {
        consumer.listen("not protobuf".getBytes(StandardCharsets.UTF_8));

        verifyNoInteractions(handler);
    }

    @Test
    void listen_InvalidBasketId_DiscardsRecord() {
        var event = validEvent().toBuilder().setBasketId("invalid").build();

        consumer.listen(event.toByteArray());

        verifyNoInteractions(handler);
    }

    @Test
    void listen_MissingAddressFields_PropagatesCommandValidationFailure() {
        var event = validEvent().toBuilder()
                .setAddress(BasketEventsProto.Address.newBuilder().setCountry("country").build()).build();

        assertThatThrownBy(() -> consumer.listen(event.toByteArray())).isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Invalid command");
        verifyNoInteractions(handler);
    }

    @Test
    void listen_HandlerFailure_PropagatesFailure() {
        when(handler.handle(any(CreateOrderCommand.class)))
                .thenReturn(UnitResult.failure(Error.of("order.failed", "cannot create order")));

        assertThatThrownBy(() -> consumer.listen(validEvent().toByteArray()))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Failed to handle command");
        verify(handler).handle(any(CreateOrderCommand.class));
    }

    private BasketEventsProto.BasketConfirmedIntegrationEvent validEvent() {
        return BasketEventsProto.BasketConfirmedIntegrationEvent.newBuilder().setBasketId(UUID.randomUUID().toString())
                .setAddress(BasketEventsProto.Address.newBuilder().setCountry("country").setCity("city")
                        .setStreet("street").setHouse("1").setApartment("1"))
                .setVolume(1).build();
    }
}
