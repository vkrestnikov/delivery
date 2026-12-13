package microarch.delivery.adapters.in.http;

import com.fasterxml.jackson.databind.ObjectMapper;
import libs.errs.Error;
import libs.errs.UnitResult;
import microarch.delivery.adapters.in.http.model.Address;
import microarch.delivery.adapters.in.http.model.NewOrder;
import microarch.delivery.core.application.commands.CreateOrderCommand;
import microarch.delivery.core.application.commands.CreateOrderCommandHandler;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class CreateOrderControllerTest {

    private CreateOrderCommandHandler createOrderCommandHandler;
    private CreateOrderController controller;
    private MockMvc mockMvc;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @BeforeEach
    void setUp() {
        createOrderCommandHandler = mock(CreateOrderCommandHandler.class);
        controller = new CreateOrderController(createOrderCommandHandler);
        mockMvc = MockMvcBuilders.standaloneSetup(controller).setControllerAdvice(new DeliveryExceptionHandler())
                .build();
    }

    @Test
    void createOrder_ShouldReturnCreated_WhenHandlerSucceeds() {
        // Arrange
        var orderId = UUID.randomUUID();
        var order = newOrder(orderId);
        when(createOrderCommandHandler.handle(any(CreateOrderCommand.class))).thenReturn(UnitResult.success());

        // Act
        var response = controller.createOrder(order);

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getOrderId()).isEqualTo(orderId);
        verify(createOrderCommandHandler).handle(argThat(command -> orderId.equals(command.getOrderId())
                && "RU".equals(command.getCountry()) && "Moscow".equals(command.getCity())
                && "Tverskaya".equals(command.getStreet()) && "1".equals(command.getHouse())
                && "2".equals(command.getApartment()) && command.getVolume().getVolume() == 3));
    }

    @Test
    void createOrder_ShouldReturnConflict_WhenHandlerFails() throws Exception {
        // Arrange
        var orderId = UUID.randomUUID();
        var order = newOrder(orderId);
        when(createOrderCommandHandler.handle(any(CreateOrderCommand.class)))
                .thenReturn(UnitResult.failure(Error.of("order.conflict", "Cannot create order")));

        // Act & Assert
        mockMvc.perform(post("/api/v1/orders").contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(order))).andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value(409)).andExpect(jsonPath("$.message").isNotEmpty());
        verify(createOrderCommandHandler).handle(any(CreateOrderCommand.class));
    }

    @Test
    void createOrder_ShouldReturnBadRequest_WhenVolumeIsInvalid() throws Exception {
        // Arrange
        var order = newOrder(UUID.randomUUID()).volume(-1);

        // Act & Assert
        mockMvc.perform(post("/api/v1/orders").contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(order))).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(400)).andExpect(jsonPath("$.message").isNotEmpty());
        verifyNoInteractions(createOrderCommandHandler);
    }

    private static NewOrder newOrder(UUID orderId) {
        var address = new Address().country("RU").city("Moscow").street("Tverskaya").house("1").apartment("2");
        return new NewOrder().id(orderId).address(address).volume(3);
    }
}
