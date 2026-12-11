package microarch.delivery.adapters.out.postgres;

import microarch.delivery.core.domain.model.Location;
import microarch.delivery.core.domain.model.Order.Order;
import microarch.delivery.core.domain.model.Order.OrderStatus;
import microarch.delivery.core.domain.model.Volume;
import microarch.delivery.core.ports.OrderRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.annotation.DirtiesContext;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class OrderRepositoryIntegrationTest extends PostgresIntegrationTestBase {

    @Autowired
    OrderRepository repository;

    @Autowired
    JdbcTemplate jdbcTemplate;

    @BeforeEach
    void clearOrders() {
        jdbcTemplate.execute("TRUNCATE TABLE orders");
    }

    @Test
    void CanAddOrder() {
        // Arrange
        var order = newOrder();

        // Act
        repository.save(order);
        var loaded = repository.findById(order.getId());

        // Assert
        assertThat(loaded).isPresent();
        assertThat(loaded.get().getStatus()).isEqualTo(OrderStatus.CREATED);
        assertThat(loaded.get().getId()).isEqualTo(order.getId());
    }

    @Test
    void FindByIdReturnsEmptyForUnknownOrder() {
        // Act
        var loaded = repository.findById(UUID.randomUUID());

        // Assert
        assertThat(loaded).isEmpty();
    }

    @Test
    void FindAllByIdsReturnsMatchingOrdersAndOmitsMissingIds() {
        // Arrange
        var first = newOrder();
        var second = newOrder();
        repository.save(first);
        repository.save(second);

        // Act
        var loaded = repository.findAllByIds(List.of(first.getId(), UUID.randomUUID(), second.getId()));

        // Assert
        assertThat(loaded).extracting(Order::getId).containsExactlyInAnyOrder(first.getId(), second.getId());
        assertThat(loaded).allMatch(order -> order.getStatus() == OrderStatus.CREATED);
    }

    @Test
    void FindAllByIdsReturnsEmptyForEmptyIds() {
        // Act
        var loaded = repository.findAllByIds(List.of());

        // Assert
        assertThat(loaded).isEmpty();
    }

    @Test
    void FindAnyNewlyCreatedReturnsCreatedOrderOnly() {
        // Arrange
        var created = newOrder();
        repository.save(created);

        // Act
        var loaded = repository.findAnyNewlyCreated();

        // Assert
        assertThat(loaded).isPresent();
        assertThat(loaded.get().getId()).isEqualTo(created.getId());
        assertThat(loaded.get().getStatus()).isEqualTo(OrderStatus.CREATED);
    }

    @Test
    void FindAnyNewlyCreatedReturnsEmptyWhenNoCreatedOrdersExist() {
        // Arrange
        var assigned = newOrder();
        assigned.assign();
        repository.save(assigned);

        // Act
        var loaded = repository.findAnyNewlyCreated();

        // Assert
        assertThat(loaded).isEmpty();
    }

    @Test
    void FindAllAssignedReturnsAssignedOrdersAndExcludesOtherStatuses() {
        // Arrange
        var first = newOrder();
        var second = newOrder();
        var created = newOrder();
        first.assign();
        second.assign();
        repository.save(first);
        repository.save(second);
        repository.save(created);

        // Act
        var loaded = repository.findAllAssigned(UUID.randomUUID());

        // Assert
        assertThat(loaded).extracting(Order::getId).containsExactlyInAnyOrder(first.getId(), second.getId());
        assertThat(loaded).allMatch(order -> order.getStatus() == OrderStatus.ASSIGNED);
    }

    @Test
    void FindAllAssignedReturnsEmptyWhenNoOrdersAreAssigned() {
        // Arrange
        repository.save(newOrder());

        // Act
        var loaded = repository.findAllAssigned(UUID.randomUUID());

        // Assert
        assertThat(loaded).isEmpty();
    }

    private Order newOrder() {
        return Order.mustCreate(UUID.randomUUID(), Location.mustCreate(1, 1), Volume.mustCreate(1));
    }
}