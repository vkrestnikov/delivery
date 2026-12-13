package microarch.delivery.adapters.in.http;

import libs.errs.GeneralErrors;
import libs.errs.UnitResult;
import microarch.delivery.adapters.in.http.model.Location;
import microarch.delivery.core.application.commands.MoveCourierCommand;
import microarch.delivery.core.application.commands.MoveCourierCommandHandler;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class MoveCourierControllerTest {

    private MoveCourierCommandHandler moveCourierCommandHandler;
    private MoveCourierController controller;
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        moveCourierCommandHandler = mock(MoveCourierCommandHandler.class);
        controller = new MoveCourierController(moveCourierCommandHandler);
        mockMvc = MockMvcBuilders.standaloneSetup(controller).setControllerAdvice(new DeliveryExceptionHandler())
                .build();
    }

    @Test
    void moveCourier_ShouldReturnOk_WhenHandlerSucceeds() {
        // Arrange
        var courierId = UUID.randomUUID();
        var location = new Location().x(2).y(3);
        when(moveCourierCommandHandler.handle(any(MoveCourierCommand.class))).thenReturn(UnitResult.success());

        // Act
        ResponseEntity<Void> response = controller.moveCourier(courierId, location);

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        verify(moveCourierCommandHandler).handle(argThat(command -> courierId.equals(command.getCourierId())
                && command.getLocation().getX() == 2 && command.getLocation().getY() == 3));
    }

    @Test
    void moveCourier_ShouldReturnConflict_WhenHandlerFails() throws Exception {
        // Arrange
        var courierId = UUID.randomUUID();
        when(moveCourierCommandHandler.handle(any(MoveCourierCommand.class)))
                .thenReturn(UnitResult.failure(GeneralErrors.notFound("courier", courierId)));

        // Act & Assert
        mockMvc.perform(post("/api/v1/couriers/{courierId}/move", courierId).contentType(MediaType.APPLICATION_JSON)
                .content("{\"x\":2,\"y\":3}")).andExpect(status().isConflict()).andExpect(jsonPath("$.code").value(409))
                .andExpect(jsonPath("$.message").isNotEmpty());
        verify(moveCourierCommandHandler).handle(any(MoveCourierCommand.class));
    }

    @Test
    void moveCourier_ShouldReturnBadRequest_WhenRequiredCoordinateIsMissing() throws Exception {
        // Arrange
        var courierId = UUID.randomUUID();

        // Act & Assert
        mockMvc.perform(post("/api/v1/couriers/{courierId}/move", courierId).contentType(MediaType.APPLICATION_JSON)
                .content("{\"x\":2}")).andExpect(status().isBadRequest()).andExpect(jsonPath("$.code").value(400))
                .andExpect(jsonPath("$.message").isNotEmpty());
        verifyNoInteractions(moveCourierCommandHandler);
    }

    @Test
    void moveCourier_ShouldReturnBadRequest_WhenLocationCreationFails() throws Exception {
        // Arrange
        var courierId = UUID.randomUUID();

        // Act & Assert
        mockMvc.perform(post("/api/v1/couriers/{courierId}/move", courierId).contentType(MediaType.APPLICATION_JSON)
                .content("{\"x\":11,\"y\":3}")).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(400)).andExpect(jsonPath("$.message").isNotEmpty());
        verifyNoInteractions(moveCourierCommandHandler);
    }
}
