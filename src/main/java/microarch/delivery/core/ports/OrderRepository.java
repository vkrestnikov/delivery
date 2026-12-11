package microarch.delivery.core.ports;

import microarch.delivery.core.domain.model.Order.Order;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface OrderRepository {
    void save(Order order);

    Optional<Order> findById(UUID orderId);

    List<Order> findAllByIds(Collection<UUID> ids);

    Optional<Order> findAnyNewlyCreated();

    List<Order> findAllAssigned(UUID userId);
}
