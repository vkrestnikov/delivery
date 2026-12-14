package microarch.delivery.core.application.commands;

import microarch.delivery.core.domain.model.Courier.Courier;
import microarch.delivery.core.domain.model.Location;
import microarch.delivery.core.ports.CourierRepository;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class CreateCourierCommandHandlerTest {

    private final CourierRepository courierRepository = mock(CourierRepository.class);

    @Test
    void CreateCourierCommandHandler_ShouldSaveCourierAndReturnId_WhenNameIsValid() {
        var name = "Courier";
        var handler = new CreateCourierCommandHandlerImpl(courierRepository);
        var command = CreateCourierCommand.create(name).getValue();

        var result = handler.handle(command);

        assertTrue(result.isSuccess());
        var savedCourier = ArgumentCaptor.forClass(Courier.class);
        verify(courierRepository).save(savedCourier.capture());
        assertEquals(result.getValue(), savedCourier.getValue().getId());
        assertEquals(name, savedCourier.getValue().getName());
        assertEquals(Location.mustCreate(1, 1), savedCourier.getValue().getLocation());
    }
}
