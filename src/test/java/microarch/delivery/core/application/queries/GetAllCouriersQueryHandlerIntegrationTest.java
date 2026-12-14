package microarch.delivery.core.application.queries;

import microarch.delivery.adapters.out.postgres.PostgresIntegrationTestBase;
import microarch.delivery.core.application.queries.dto.CourierDto;
import microarch.delivery.core.application.queries.dto.LocationDto;
import microarch.delivery.core.domain.model.Courier.Courier;
import microarch.delivery.core.domain.model.Location;
import microarch.delivery.core.ports.CourierRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class GetAllCouriersQueryHandlerIntegrationTest extends PostgresIntegrationTestBase {

    @Autowired
    CourierRepository courierRepository;

    @Autowired
    GetAllCouriersQueryHandler handler;

    @Test
    void testGetAllCouriers() {
        var first = Courier.mustCreate("Aiagul", Location.mustCreate(2, 3));
        var second = Courier.mustCreate("Ivan", Location.mustCreate(4, 5));
        courierRepository.save(first);
        courierRepository.save(second);

        var query = new GetAllCouriersQuery();
        var result = handler.handle(query);

        assertThat(result.isSuccess()).isTrue();
        var response = result.getValue();
        assertThat(response.couriers()).containsExactlyInAnyOrder(
                new CourierDto(first.getId(), "Aiagul", new LocationDto(2, 3)),
                new CourierDto(second.getId(), "Ivan", new LocationDto(4, 5)));
    }
}
