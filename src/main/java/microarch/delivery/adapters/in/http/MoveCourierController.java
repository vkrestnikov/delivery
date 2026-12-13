package microarch.delivery.adapters.in.http;

import lombok.RequiredArgsConstructor;
import microarch.delivery.adapters.in.http.api.MoveCourierApi;
import microarch.delivery.adapters.in.http.model.Location;
import microarch.delivery.core.application.commands.MoveCourierCommand;
import microarch.delivery.core.application.commands.MoveCourierCommandHandler;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequiredArgsConstructor
public class MoveCourierController implements MoveCourierApi {
    private final MoveCourierCommandHandler moveCourierCommandHandler;

    @Override
    public ResponseEntity<Void> moveCourier(UUID courierId, Location location) {
        // Формируем команду
        var createLocationResult = microarch.delivery.core.domain.model.Location.create(location.getX(),
                location.getY());
        if (createLocationResult.isFailure())
            throw DeliveryHttpException.badRequest(createLocationResult.getError());
        var createCommandResult = MoveCourierCommand.create(courierId, createLocationResult.getValue());
        if (createCommandResult.isFailure())
            throw DeliveryHttpException.badRequest(createCommandResult.getError());
        var command = createCommandResult.getValue();

        // Обрабатываем команду
        var handleCommandResult = this.moveCourierCommandHandler.handle(command);
        if (handleCommandResult.isFailure())
            throw DeliveryHttpException.conflict(handleCommandResult.getError());
        return ResponseEntity.ok().build();
    }
}
