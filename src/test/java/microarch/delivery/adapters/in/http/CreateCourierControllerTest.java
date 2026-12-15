package microarch.delivery.adapters.in.http;

import libs.errs.Error;
import libs.errs.Result;
import microarch.delivery.adapters.in.http.model.NewCourier;
import microarch.delivery.core.application.commands.CreateCourierCommand;
import microarch.delivery.core.application.commands.CreateCourierCommandHandler;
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

class CreateCourierControllerTest {

    private CreateCourierCommandHandler createCourierCommandHandler;
    private CreateCourierController controller;
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        createCourierCommandHandler = mock(CreateCourierCommandHandler.class);
        controller = new CreateCourierController(createCourierCommandHandler);
        mockMvc = MockMvcBuilders.standaloneSetup(controller).setControllerAdvice(new DeliveryExceptionHandler())
                .build();
    }

    @Test
    void createCourier_ShouldReturnCreated_WhenHandlerSucceeds() {
        // Arrange
        var courierId = UUID.randomUUID();
        var courier = new NewCourier().name("Ivan");
        when(createCourierCommandHandler.handle(any(CreateCourierCommand.class))).thenReturn(Result.success(courierId));

        // Act
        var response = controller.createCourier(courier);

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getCourierId()).isEqualTo(courierId);
        verify(createCourierCommandHandler).handle(argThat(command -> "Ivan".equals(command.getName())));
    }

    @Test
    void createCourier_ShouldReturnConflict_WhenHandlerFails() throws Exception {
        // Arrange
        when(createCourierCommandHandler.handle(any(CreateCourierCommand.class)))
                .thenReturn(Result.failure(Error.of("courier.conflict", "Cannot create courier")));

        // Act & Assert
        mockMvc.perform(post("/api/v1/couriers")
                .contentType(MediaType.APPLICATION_JSON).content("{\"name\":\"Ivan\"}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value(409))
                .andExpect(jsonPath("$.message").isNotEmpty());
        verify(createCourierCommandHandler).handle(any(CreateCourierCommand.class));
    }

    @Test
    void createCourier_ShouldReturnBadRequest_WhenCommandCreationFails() throws Exception {
        // Act & Assert
        mockMvc.perform(post("/api/v1/couriers").contentType(MediaType.APPLICATION_JSON).content("{\"name\":\" \"}"))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.code").value(400))
                .andExpect(jsonPath("$.message").isNotEmpty());
        verifyNoInteractions(createCourierCommandHandler);
    }
}
