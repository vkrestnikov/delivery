package microarch.delivery.core.application.queries;

import jakarta.persistence.EntityManager;
import libs.errs.Error;
import libs.errs.Result;
import microarch.delivery.core.application.queries.dto.OrderDto;
import microarch.delivery.core.domain.model.Order.OrderStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class GetNotCompletedOrdersQueryHandlerImpl implements GetNotCompletedOrdersQueryHandler {
    private final EntityManager em;

    public GetNotCompletedOrdersQueryHandlerImpl(EntityManager em) {
        this.em = em;
    }

    @Override
    @Transactional(readOnly = true)
    public Result<GetNotCompletedOrdersResponse, Error> handle(GetNotCompletedOrdersQuery query) {
        String jpql = """
                SELECT NEW microarch.delivery.core.application.queries.dto.OrderDto(o.id, o.location.x, o.location.y)
                FROM Order o
                WHERE o.status IN :statuses
                """;
        var orders = em.createQuery(jpql, OrderDto.class)
                .setParameter("statuses", List.of(OrderStatus.CREATED, OrderStatus.ASSIGNED)).getResultList();

        return Result.success(new GetNotCompletedOrdersResponse(orders));
    }
}
