package microarch.delivery.core.domain.model.Order;

import microarch.delivery.core.domain.model.Location;
import microarch.delivery.core.domain.model.Volume;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class OrderTest {

    @Test
    void shouldBeCorrectWhenParamsAreCorrectOnCreated() {
        // Arrange
        var location = Location.mustCreate(1, 1);
        var volume = Volume.mustCreate(1);
        var orderResult = Order.create(UUID.randomUUID(), location, volume);

        // Assert
        assertThat(orderResult.isSuccess()).isTrue();
        var order = orderResult.getValue();

        assertThat(order.getStatus()).isEqualTo(OrderStatus.CREATED);
        assertThat(orderResult.isSuccess()).isTrue();

        var result1 = order.canComplete();
        assertThat(result1.isSuccess()).isFalse();

        var result2 = order.complete();
        assertThat(result2.isSuccess()).isFalse();

        var result3 = order.assign();
        assertThat(result3.isSuccess()).isTrue();
        assertThat(order.canComplete().isSuccess()).isTrue();

        var result4 = order.complete();
        assertThat(result4.isSuccess()).isTrue();

        var result5 = order.assign();
        assertThat(result5.isSuccess()).isFalse();
    }
}
