package microarch.delivery.adapters.out.postgres;

import microarch.delivery.core.domain.model.Order.Order;
import microarch.delivery.core.domain.model.Order.OrderStatus;
import microarch.delivery.core.ports.OrderRepository;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class OrderRepositoryImpl implements OrderRepository {
    private final OrderJpaRepository jpa;

    public OrderRepositoryImpl(OrderJpaRepository jpa) {
        this.jpa = jpa;
    }

    public void save(Order order) {
        jpa.save(order);
    }

    public Optional<Order> findById(UUID orderId) {
        return jpa.findById(orderId);
    }

    public List<Order> findAllByIds(Collection<UUID> ids) {
        if (ids == null || ids.isEmpty()) {
            return List.of();
        }

        return jpa.findAllById(ids);
    }

    public Optional<Order> findAnyNewlyCreated() {
        return jpa.findSingleByStatus(OrderStatus.CREATED);
    }

    public List<Order> findAllAssigned(UUID userId) {
        return jpa.findAllByStatus(OrderStatus.ASSIGNED);
    }
}