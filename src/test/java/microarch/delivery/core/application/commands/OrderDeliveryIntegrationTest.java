package microarch.delivery.core.application.commands;

import microarch.delivery.adapters.out.postgres.PostgresIntegrationTestBase;
import microarch.delivery.core.domain.model.Location;
import microarch.delivery.core.domain.model.Order.OrderStatus;
import microarch.delivery.core.domain.model.Status;
import microarch.delivery.core.ports.CourierRepository;
import microarch.delivery.core.ports.OrderRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@DirtiesContext
class OrderDeliveryIntegrationTest extends PostgresIntegrationTestBase {

    @Autowired
    CreateOrderCommandHandler createOrder;

    @Autowired
    CreateCourierCommandHandler createCourier;

    @Autowired
    AssignOrderCommandHandler assignOrder;

    @Autowired
    MoveCourierCommandHandler moveCourier;

    @Autowired
    CompleteOrderCommandHandler completeOrder;

    @Autowired
    CourierRepository courierRepository;

    @Autowired
    OrderRepository orderRepository;

    @Test
    void testDeliverOrder() {
        var orderId = UUID.randomUUID();
        var createOrderCommand = CreateOrderCommand.create(orderId, "Россия", "Воронеж", "Моисеева", "2", "2", 1)
                .getValue();
        assertThat(createOrder.handle(createOrderCommand).isSuccess()).isTrue();
        var courierId = createCourier.handle(CreateCourierCommand.create("Ася").getValue()).getValue();

        assertThat(assignOrder.handle(AssignOrderCommand.create().getValue()).isSuccess()).isTrue();
        var order = orderRepository.findById(orderId).orElseThrow();
        assertThat(order.getStatus()).isEqualTo(OrderStatus.ASSIGNED);

        var destination = order.getLocation();
        for (int x = 2; x <= destination.getX(); x++) {
            assertThat(moveCourier.handle(MoveCourierCommand.create(courierId, Location.mustCreate(x, 1)).getValue())
                    .isSuccess()).isTrue();
        }
        for (int y = 2; y <= destination.getY(); y++) {
            assertThat(moveCourier
                    .handle(MoveCourierCommand.create(courierId, Location.mustCreate(destination.getX(), y)).getValue())
                    .isSuccess()).isTrue();
        }

        var completeOrderCommand = CompleteOrderCommand.create(courierId, orderId).getValue();
        assertThat(completeOrder.handle(completeOrderCommand).isSuccess()).isTrue();
        assertThat(orderRepository.findById(orderId).orElseThrow().getStatus()).isEqualTo(OrderStatus.COMPLETED);
        var courier = courierRepository.findById(courierId).orElseThrow();
        assertThat(courier.getAssignments()).singleElement().satisfies(assignment -> {
            assertThat(assignment.getOrderId()).isEqualTo(orderId);
            assertThat(assignment.getStatus()).isEqualTo(Status.COMPLETED);
        });
    }
}
