package microarch.delivery.core.application.queries;

import microarch.delivery.adapters.out.postgres.PostgresIntegrationTestBase;
import microarch.delivery.core.application.queries.dto.LocationDto;
import microarch.delivery.core.application.queries.dto.OrderDto;
import microarch.delivery.core.domain.model.Location;
import microarch.delivery.core.domain.model.Order.Order;
import microarch.delivery.core.domain.model.Volume;
import microarch.delivery.core.ports.OrderRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class GetNotCompletedOrdersQueryHandlerIntegrationTest extends PostgresIntegrationTestBase {

    @Autowired
    OrderRepository orderRepository;

    @Autowired
    GetNotCompletedOrdersQueryHandler handler;

    @Test
    void testGetNotCompletedOrders() {
        var created = Order.mustCreate(UUID.randomUUID(), Location.mustCreate(2, 3), Volume.mustCreate(1));
        var assigned = Order.mustCreate(UUID.randomUUID(), Location.mustCreate(4, 5), Volume.mustCreate(1));
        var completed = Order.mustCreate(UUID.randomUUID(), Location.mustCreate(6, 7), Volume.mustCreate(1));
        assigned.assign();
        completed.assign();
        completed.complete();
        orderRepository.save(created);
        orderRepository.save(assigned);
        orderRepository.save(completed);

        var query = new GetNotCompletedOrdersQuery();
        var result = handler.handle(query);

        assertThat(result.isSuccess()).isTrue();
        var response = result.getValue();
        assertThat(response.orders()).containsExactlyInAnyOrder(new OrderDto(created.getId(), new LocationDto(2, 3)),
                new OrderDto(assigned.getId(), new LocationDto(4, 5)));
    }
}
