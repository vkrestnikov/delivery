package microarch.delivery.adapters.in.http;

import libs.errs.GeneralErrors;
import libs.errs.UnitResult;
import microarch.delivery.core.application.commands.CompleteOrderCommand;
import microarch.delivery.core.application.commands.CompleteOrderCommandHandler;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class CompleteOrderControllerTest {

    private CompleteOrderCommandHandler completeOrderCommandHandler;
    private CompleteOrderController controller;
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        completeOrderCommandHandler = mock(CompleteOrderCommandHandler.class);
        controller = new CompleteOrderController(completeOrderCommandHandler);
        mockMvc = MockMvcBuilders.standaloneSetup(controller).setControllerAdvice(new DeliveryExceptionHandler())
                .build();
    }

    @Test
    void completeOrder_ShouldReturnOk_WhenHandlerSucceeds() {
        // Arrange
        var courierId = UUID.randomUUID();
        var orderId = UUID.randomUUID();
        when(completeOrderCommandHandler.handle(any(CompleteOrderCommand.class))).thenReturn(UnitResult.success());

        // Act
        ResponseEntity<Void> response = controller.completeOrder(courierId, orderId);

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        verify(completeOrderCommandHandler).handle(
                argThat(command -> courierId.equals(command.getCourierId()) && orderId.equals(command.getOrderId())));
    }

    @Test
    void completeOrder_ShouldReturnConflict_WhenHandlerFails() throws Exception {
        // Arrange
        var courierId = UUID.randomUUID();
        var orderId = UUID.randomUUID();
        when(completeOrderCommandHandler.handle(any(CompleteOrderCommand.class)))
                .thenReturn(UnitResult.failure(GeneralErrors.notFound("order", orderId)));

        // Act & Assert
        mockMvc.perform(post("/api/v1/couriers/{courierId}/orders/{orderId}/complete", courierId, orderId))
                .andExpect(status().isConflict()).andExpect(jsonPath("$.code").value(409))
                .andExpect(jsonPath("$.message").isNotEmpty());
        verify(completeOrderCommandHandler).handle(any(CompleteOrderCommand.class));
    }

    @Test
    void completeOrder_ShouldReturnBadRequest_WhenCommandCreationFails() throws Exception {
        // Arrange
        var courierId = UUID.randomUUID();
        var orderId = new UUID(0, 0);

        // Act & Assert
        mockMvc.perform(post("/api/v1/couriers/{courierId}/orders/{orderId}/complete", courierId, orderId))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.code").value(400))
                .andExpect(jsonPath("$.message").isNotEmpty());
        verifyNoInteractions(completeOrderCommandHandler);
    }
}
