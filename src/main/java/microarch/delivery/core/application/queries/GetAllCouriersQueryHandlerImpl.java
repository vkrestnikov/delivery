package microarch.delivery.core.application.queries;

import jakarta.persistence.EntityManager;
import libs.errs.Error;
import libs.errs.Result;
import microarch.delivery.core.application.queries.dto.CourierDto;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class GetAllCouriersQueryHandlerImpl implements GetAllCouriersQueryHandler {
    private final EntityManager em;

    public GetAllCouriersQueryHandlerImpl(EntityManager em) {
        this.em = em;
    }

    @Override
    @Transactional(readOnly = true)
    public Result<GetAllCouriersResponse, Error> handle(GetAllCouriersQuery query) {
        String jpql = """
                SELECT NEW microarch.delivery.core.application.queries.dto.CourierDto(c.id, c.name, c.location.x, c.location.y)
                FROM Courier c
                """;
        var couriers = em.createQuery(jpql, CourierDto.class).getResultList();

        return Result.success(new GetAllCouriersResponse(couriers));
    }
}
