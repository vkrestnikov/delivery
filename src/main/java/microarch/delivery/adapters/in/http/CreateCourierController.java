package microarch.delivery.adapters.in.http;

import lombok.RequiredArgsConstructor;
import microarch.delivery.adapters.in.http.api.CreateCourierApi;
import microarch.delivery.adapters.in.http.model.CreateCourierResponse;
import microarch.delivery.adapters.in.http.model.NewCourier;
import microarch.delivery.core.application.commands.CreateCourierCommand;
import microarch.delivery.core.application.commands.CreateCourierCommandHandler;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class CreateCourierController implements CreateCourierApi {
    private final CreateCourierCommandHandler createCourierCommandHandler;

    @Override
    public ResponseEntity<CreateCourierResponse> createCourier(NewCourier newCourier) {
        // Формируем команду
        var createCommandResult = CreateCourierCommand.create(newCourier.getName());
        if (createCommandResult.isFailure())
            throw DeliveryHttpException.badRequest(createCommandResult.getError());
        var command = createCommandResult.getValue();

        // Обрабатываем команду
        var handleCommandResult = this.createCourierCommandHandler.handle(command);
        if (handleCommandResult.isFailure())
            throw DeliveryHttpException.conflict(handleCommandResult.getError());

        // Формируем ответ
        var response = new CreateCourierResponse();
        response.setCourierId(handleCommandResult.getValue());
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}
