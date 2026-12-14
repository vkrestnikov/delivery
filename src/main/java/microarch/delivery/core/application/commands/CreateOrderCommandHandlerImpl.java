package microarch.delivery.core.application.commands;

import libs.errs.Error;
import libs.errs.UnitResult;
import microarch.delivery.core.domain.model.Order.Order;
import microarch.delivery.core.ports.GeoClient;
import microarch.delivery.core.ports.OrderRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CreateOrderCommandHandlerImpl implements CreateOrderCommandHandler {
    private final OrderRepository orderRepository;
    private final GeoClient geoClient;

    public CreateOrderCommandHandlerImpl(OrderRepository orderRepository, GeoClient geoClient) {
        this.orderRepository = orderRepository;
        this.geoClient = geoClient;
    }

    @Override
    @Transactional
    public UnitResult<Error> handle(CreateOrderCommand command) {
        if (orderRepository.findById(command.getOrderId()).isPresent())
            return UnitResult.success();

        var address = String.join(", ", command.getCountry(), command.getCity(), command.getStreet(),
                command.getHouse(), command.getApartment());
        var location = geoClient.getLocation(address);
        var createResult = Order.create(command.getOrderId(), location, command.getVolume());
        if (createResult.isFailure())
            return UnitResult.failure(createResult.getError());

        orderRepository.save(createResult.getValue());

        return UnitResult.success();
    }
}
