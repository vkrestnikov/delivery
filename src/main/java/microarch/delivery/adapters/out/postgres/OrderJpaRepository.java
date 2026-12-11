package microarch.delivery.adapters.out.postgres;

import microarch.delivery.core.domain.model.Order.Order;
import microarch.delivery.core.domain.model.Order.OrderStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface OrderJpaRepository extends JpaRepository<Order, UUID> {
    Optional<Order> findSingleByStatus(OrderStatus status);

    List<Order> findAllByStatus(OrderStatus status);
}
