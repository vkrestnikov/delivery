package microarch.delivery.core.application.commands;

import microarch.delivery.core.domain.model.Courier.Courier;
import microarch.delivery.core.domain.model.Location;
import microarch.delivery.core.ports.CourierRepository;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class MoveCourierCommandHandlerTest {

    private final CourierRepository courierRepository = mock(CourierRepository.class);

    @Test
    void MoveCourierCommandHandler_ShouldSaveCourier_WhenDestinationIsOneStepAway() {
        var courier = Courier.mustCreate("Courier", Location.mustCreate(3, 3));
        var destination = Location.mustCreate(3, 4);
        when(courierRepository.findById(courier.getId())).thenReturn(Optional.of(courier));
        var handler = new MoveCourierCommandHandlerImpl(courierRepository);
        var command = MoveCourierCommand.create(courier.getId(), destination).getValue();

        var result = handler.handle(command);

        assertTrue(result.isSuccess());
        assertEquals(destination, courier.getLocation());
        verify(courierRepository).save(courier);
    }

    @Test
    void MoveCourierCommandHandler_ShouldNotSave_WhenDestinationIsTooFarAway() {
        var origin = Location.mustCreate(3, 3);
        var courier = Courier.mustCreate("Courier", origin);
        when(courierRepository.findById(courier.getId())).thenReturn(Optional.of(courier));
        var handler = new MoveCourierCommandHandlerImpl(courierRepository);
        var command = MoveCourierCommand.create(courier.getId(), Location.mustCreate(3, 5)).getValue();

        var result = handler.handle(command);

        assertTrue(result.isFailure());
        assertEquals(Courier.Errors.courierTooFarFromCurrentLocation(), result.getError());
        assertEquals(origin, courier.getLocation());
        verify(courierRepository, never()).save(any());
    }
}
