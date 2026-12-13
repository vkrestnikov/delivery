package microarch.delivery.adapters.in.http;

import lombok.RequiredArgsConstructor;
import microarch.delivery.adapters.in.http.api.GetOrdersApi;
import microarch.delivery.adapters.in.http.mappers.DeliveryMapper;
import microarch.delivery.adapters.in.http.model.Order;
import microarch.delivery.core.application.queries.GetNotCompletedOrdersQuery;
import microarch.delivery.core.application.queries.GetNotCompletedOrdersQueryHandler;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class GetOrdersController implements GetOrdersApi {
    private final GetNotCompletedOrdersQueryHandler getNotCompletedOrdersQueryHandler;

    @Override
    public ResponseEntity<List<Order>> getOrders() {
        // Формируем запрос
        var query = new GetNotCompletedOrdersQuery();

        // Обрабатываем запрос
        var handleQueryResult = this.getNotCompletedOrdersQueryHandler.handle(query);
        if (handleQueryResult.isFailure())
            throw DeliveryHttpException.internalError(handleQueryResult.getError());

        // Формируем ответ
        var model = DeliveryMapper.INSTANCE.toOrders(handleQueryResult.getValue().orders());
        return ResponseEntity.ok(model);
    }
}
