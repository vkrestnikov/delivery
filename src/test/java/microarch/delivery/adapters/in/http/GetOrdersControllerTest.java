package microarch.delivery.adapters.in.http;

import libs.errs.Error;
import libs.errs.Result;
import microarch.delivery.core.application.queries.GetNotCompletedOrdersQuery;
import microarch.delivery.core.application.queries.GetNotCompletedOrdersQueryHandler;
import microarch.delivery.core.application.queries.GetNotCompletedOrdersResponse;
import microarch.delivery.core.application.queries.dto.OrderDto;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class GetOrdersControllerTest {

    private GetNotCompletedOrdersQueryHandler getNotCompletedOrdersQueryHandler;
    private GetOrdersController controller;
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        getNotCompletedOrdersQueryHandler = mock(GetNotCompletedOrdersQueryHandler.class);
        controller = new GetOrdersController(getNotCompletedOrdersQueryHandler);
        mockMvc = MockMvcBuilders.standaloneSetup(controller).setControllerAdvice(new DeliveryExceptionHandler())
                .build();
    }

    @Test
    void getOrders_ShouldReturnOrders_WhenHandlerSucceeds() {
        // Arrange
        var orderId = UUID.randomUUID();
        var order = new OrderDto(orderId, 2, 3);
        when(getNotCompletedOrdersQueryHandler.handle(any(GetNotCompletedOrdersQuery.class)))
                .thenReturn(Result.success(new GetNotCompletedOrdersResponse(List.of(order))));

        // Act
        var response = controller.getOrders();

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).singleElement().satisfies(model -> {
            assertThat(model.getId()).isEqualTo(orderId);
            assertThat(model.getLocation().getX()).isEqualTo(2);
            assertThat(model.getLocation().getY()).isEqualTo(3);
        });
        verify(getNotCompletedOrdersQueryHandler).handle(any(GetNotCompletedOrdersQuery.class));
    }

    @Test
    void getOrders_ShouldReturnInternalServerError_WhenHandlerFails() throws Exception {
        // Arrange
        when(getNotCompletedOrdersQueryHandler.handle(any(GetNotCompletedOrdersQuery.class)))
                .thenReturn(Result.failure(Error.of("orders.read", "Cannot read orders")));

        // Act & Assert
        mockMvc.perform(get("/api/v1/orders/active"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.code").value(500))
                .andExpect(jsonPath("$.message").isNotEmpty());
        verify(getNotCompletedOrdersQueryHandler).handle(any(GetNotCompletedOrdersQuery.class));
    }
}
