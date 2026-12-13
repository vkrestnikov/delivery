package microarch.delivery.adapters.in.http;

import lombok.RequiredArgsConstructor;
import microarch.delivery.adapters.in.http.api.GetCouriersApi;
import microarch.delivery.adapters.in.http.mappers.DeliveryMapper;
import microarch.delivery.adapters.in.http.model.Courier;
import microarch.delivery.core.application.queries.GetAllCouriersQuery;
import microarch.delivery.core.application.queries.GetAllCouriersQueryHandler;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class GetCouriersController implements GetCouriersApi {
    private final GetAllCouriersQueryHandler getAllCouriersQueryHandler;

    @Override
    public ResponseEntity<List<Courier>> getCouriers() {
        // Формируем запрос
        var query = new GetAllCouriersQuery();

        // Обрабатываем запрос
        var handleQueryResult = this.getAllCouriersQueryHandler.handle(query);
        if (handleQueryResult.isFailure())
            throw DeliveryHttpException.internalError(handleQueryResult.getError());

        // Формируем ответ
        var model = DeliveryMapper.INSTANCE.toCouriers(handleQueryResult.getValue().couriers());
        return ResponseEntity.ok(model);
    }
}
