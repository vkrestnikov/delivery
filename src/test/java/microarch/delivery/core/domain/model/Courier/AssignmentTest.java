package microarch.delivery.core.domain.model.Courier;

import microarch.delivery.core.domain.model.Location;
import microarch.delivery.core.domain.model.Status;
import microarch.delivery.core.domain.model.Volume;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class AssignmentTest {
    @Test
    void derivedAggregate() {
        assertThat(Assignment.class.getSuperclass().getSimpleName()).isEqualTo("BaseEntity");
    }

    @Test
    void shouldBeCorrectWhenParamsAreCorrectOnCreated() {
        Location assignmentLocation = Location.mustCreate(1, 1);
        Volume volume = Volume.mustCreate(1);
        Status status = Status.ASSIGNED;
        UUID orderId = UUID.randomUUID();

        // Act
        var result = Assignment.create(orderId, volume, status, assignmentLocation);

        // Assert
        assertThat(result.isSuccess()).isTrue();
        var assignment = result.getValue();
        assertThat(assignment.getOrderId()).isEqualTo(orderId);
        assertThat(assignment.getStatus()).isEqualTo(status);
        assertThat(assignment.getVolume()).isEqualTo(volume);
        assertThat(assignment.getAssignmentLocation()).isEqualTo(assignmentLocation);
    }

    @Test
    void canSetQuantityWhenQuantityIsCorrect() {
        Location assignmentLocation = Location.mustCreate(1, 1);
        Volume volume = Volume.mustCreate(1);
        Status status = Status.COMPLETED;
        UUID orderId = UUID.randomUUID();

        // Act
        var result = Assignment.create(orderId, volume, status, assignmentLocation);
        assertThat(result.isFailure()).isTrue();
        assertThat(result.getError().getCode().equals("assignment.must.have.assigned.state")).isTrue();
    }

    @Test
    void canCompleteCloseLocation() {
        // Arrange
        Location assignmentLocation = Location.mustCreate(1, 1);
        Location courierLocation1 = Location.mustCreate(2, 1);
        Location courierLocation2 = Location.mustCreate(3, 1);
        Volume volume = Volume.mustCreate(1);
        Status status = Status.ASSIGNED;
        UUID orderId = UUID.randomUUID();

        // Act
        var assignment1 = Assignment.mustCreate(orderId, volume, status, assignmentLocation);
        var assignment2 = Assignment.mustCreate(orderId, volume, status, assignmentLocation);

        var result1 = assignment1.complete(courierLocation1);
        var result2 = assignment2.complete(courierLocation2);

        // Assert
        assertThat(result1.isSuccess()).isTrue();
        assertThat(assignment1.getStatus().equals(Status.COMPLETED)).isTrue();
        assertThat(result2.isFailure()).isTrue();
    }
}