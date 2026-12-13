package microarch.delivery.adapters.in.http;

import libs.errs.Error;
import libs.errs.Result;
import microarch.delivery.core.application.queries.GetAllCouriersQuery;
import microarch.delivery.core.application.queries.GetAllCouriersQueryHandler;
import microarch.delivery.core.application.queries.GetAllCouriersResponse;
import microarch.delivery.core.application.queries.dto.CourierDto;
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

class GetCouriersControllerTest {

    private GetAllCouriersQueryHandler getAllCouriersQueryHandler;
    private GetCouriersController controller;
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        getAllCouriersQueryHandler = mock(GetAllCouriersQueryHandler.class);
        controller = new GetCouriersController(getAllCouriersQueryHandler);
        mockMvc = MockMvcBuilders.standaloneSetup(controller).setControllerAdvice(new DeliveryExceptionHandler())
                .build();
    }

    @Test
    void getCouriers_ShouldReturnCouriers_WhenHandlerSucceeds() {
        // Arrange
        var courierId = UUID.randomUUID();
        var courier = new CourierDto(courierId, "Ivan", 2, 3);
        when(getAllCouriersQueryHandler.handle(any(GetAllCouriersQuery.class)))
                .thenReturn(Result.success(new GetAllCouriersResponse(List.of(courier))));

        // Act
        var response = controller.getCouriers();

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).singleElement().satisfies(model -> {
            assertThat(model.getId()).isEqualTo(courierId);
            assertThat(model.getName()).isEqualTo("Ivan");
            assertThat(model.getLocation().getX()).isEqualTo(2);
            assertThat(model.getLocation().getY()).isEqualTo(3);
        });
        verify(getAllCouriersQueryHandler).handle(any(GetAllCouriersQuery.class));
    }

    @Test
    void getCouriers_ShouldReturnInternalServerError_WhenHandlerFails() throws Exception {
        // Arrange
        when(getAllCouriersQueryHandler.handle(any(GetAllCouriersQuery.class)))
                .thenReturn(Result.failure(Error.of("couriers.read", "Cannot read couriers")));

        // Act & Assert
        mockMvc.perform(get("/api/v1/couriers"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.code").value(500))
                .andExpect(jsonPath("$.message").isNotEmpty());
        verify(getAllCouriersQueryHandler).handle(any(GetAllCouriersQuery.class));
    }
}
