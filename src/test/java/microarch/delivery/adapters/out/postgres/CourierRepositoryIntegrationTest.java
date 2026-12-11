package microarch.delivery.adapters.out.postgres;

import microarch.delivery.core.domain.model.Courier.Courier;
import microarch.delivery.core.domain.model.Location;
import microarch.delivery.core.domain.model.Volume;
import microarch.delivery.core.ports.CourierRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.annotation.DirtiesContext;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class CourierRepositoryIntegrationTest extends PostgresIntegrationTestBase {

    @Autowired
    CourierRepository repository;

    @Autowired
    JdbcTemplate jdbcTemplate;

    @BeforeEach
    void clearCouriers() {
        // assignment.courier_id references couriers, so truncate both tables together.
        jdbcTemplate.execute("TRUNCATE TABLE assignment, couriers");
    }

    @Test
    void CanAddCourier() {
        // Arrange
        var location = Location.mustCreate(2, 3);
        var courier = Courier.mustCreate("North courier", location);

        // Act
        repository.save(courier);
        var loaded = repository.findById(courier.getId());

        // Assert
        assertThat(loaded).hasValueSatisfying(saved -> {
            assertThat(saved.getId()).isEqualTo(courier.getId());
            assertThat(saved.getName()).isEqualTo("North courier");
            assertThat(saved.getLocation()).isEqualTo(location);
            assertThat(saved.getTotalVolume()).isEqualTo(Volume.mustCreate(0));
            assertThat(saved.getAssignments()).isEmpty();
        });
    }

    @Test
    void FindByIdReturnsEmptyForUnknownCourier() {
        // Act
        var loaded = repository.findById(UUID.randomUUID());

        // Assert
        assertThat(loaded).isEmpty();
    }

    @Test
    void FindAllReturnsAllCouriers() {
        // Arrange
        var first = Courier.mustCreate("North courier", Location.mustCreate(2, 3));
        var second = Courier.mustCreate("South courier", Location.mustCreate(7, 8));
        repository.save(first);
        repository.save(second);

        // Act
        var loaded = repository.findAll();

        // Assert
        assertThat(loaded).extracting(Courier::getId).containsExactlyInAnyOrder(first.getId(), second.getId());
    }

    @Test
    void FindAllReturnsEmptyWhenNoCouriersExist() {
        // Act
        var loaded = repository.findAll();

        // Assert
        assertThat(loaded).isEmpty();
    }

    @Test
    void CanUpdateCourierLocation() {
        // Arrange
        var courier = Courier.mustCreate("North courier", Location.mustCreate(2, 3));
        repository.save(courier);
        var newLocation = Location.mustCreate(2, 4);
        assertThat(courier.changeLocation(newLocation).isFailure()).isFalse();

        // Act
        repository.save(courier);
        var loaded = repository.findById(courier.getId());

        // Assert
        assertThat(loaded).hasValueSatisfying(saved -> assertThat(saved.getLocation()).isEqualTo(newLocation));
        assertThat(repository.findAll()).extracting(Courier::getId).containsExactly(courier.getId());
    }
}
