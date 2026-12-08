package microarch.delivery.core.domain.model.Courier;

import microarch.delivery.core.domain.model.Location;
import microarch.delivery.core.domain.model.Volume;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class CourierTest {

    @Test
    void derivedAggregate() {
        // Arrange

        // Act

        // Assert
        assertThat(Courier.class.getSuperclass().getSimpleName())
                .isEqualTo("Aggregate");
    }

    @Test
    void shouldBeCorrectWhenParamsAreCorrect() {
        // Arrange
        var name = "Courier1";
        var location = Location.mustCreate(1, 1);

        // Act
        var result = Courier.create(name, location);

        // Assert
        assertThat(result.isSuccess()).isTrue();
        var courier = result.getValue();
        assertThat(courier.getTotalVolume()).isEqualTo(Volume.mustCreate(0));
        assertThat(courier.getAssignments().size()).isEqualTo(0);
    }

    @Test
    void shouldAssignNoMoreMaxVolume() {
        // Arrange
        var name = "Courier1";
        var order1 = UUID.randomUUID();
        var order2 = UUID.randomUUID();
        var order3 = UUID.randomUUID();
        var volume1 = Volume.mustCreate(1);
        var volume2 = Volume.mustCreate(19);
        var volume3 = Volume.mustCreate(1);
        var courierLocation1 = Location.mustCreate(1, 1);
        var assignmentLocation1 = Location.mustCreate(2, 1);

        // Act
        var courier1 = Courier.mustCreate(name, courierLocation1);
        var result1 = courier1.assign(order1, volume1, assignmentLocation1);
        var result2 = courier1.assign(order2, volume2, assignmentLocation1);
        var result3 = courier1.assign(order3, volume3, assignmentLocation1);

        // Assert
        assertThat(result1.isSuccess()).isTrue();
        assertThat(result2.isSuccess()).isTrue();
        assertThat(result3.isSuccess()).isFalse();
    }

    @Test
    void shouldCompleteAssignment() {
        // Arrange
        var name = "Courier1";
        var order1 = UUID.randomUUID();
        var order2 = UUID.randomUUID();
        var volume1 = Volume.mustCreate(1);
        var courierLocation1 = Location.mustCreate(1, 1);
        var assignmentLocation1 = Location.mustCreate(2, 1);
        var assignmentLocation2 = Location.mustCreate(4, 1);

        // Act
        var courier1 = Courier.mustCreate(name, courierLocation1);
        var result1 = courier1.assign(order1, volume1, assignmentLocation1);
        var result2 = courier1.assign(order2, volume1, assignmentLocation2);
        var result3 = courier1.completeAssignment(order1);
        var result4 = courier1.completeAssignment(order2);

        // Assert
        assertThat(result1.isSuccess()).isTrue();
        assertThat(result2.isSuccess()).isTrue();
        assertThat(result3.isSuccess()).isTrue();
        assertThat(result4.isSuccess()).isFalse();
    }

    @Test
    void shouldChangeLocation() {
        // Arrange
        var name = "Courier1";
        var order1 = UUID.randomUUID();
        var order2 = UUID.randomUUID();
        var volume1 = Volume.mustCreate(1);
        var courierLocation1 = Location.mustCreate(1, 1);
        var assignmentLocation1 = Location.mustCreate(2, 1);
        var assignmentLocation2 = Location.mustCreate(4, 1);

        // Act
        var courier1 = Courier.mustCreate(name, courierLocation1);
        var result1 = courier1.changeLocation(assignmentLocation1);
        var result2 = courier1.changeLocation(assignmentLocation2);

        // Assert
        assertThat(result1.isSuccess()).isTrue();
        assertThat(result2.isSuccess()).isFalse();
    }
}