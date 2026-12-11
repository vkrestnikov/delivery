package microarch.delivery.core.ports;

import microarch.delivery.core.domain.model.Courier.Courier;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CourierRepository {
    void save(Courier courier);

    List<Courier> findAll();

    Optional<Courier> findById(UUID courierId);
}
