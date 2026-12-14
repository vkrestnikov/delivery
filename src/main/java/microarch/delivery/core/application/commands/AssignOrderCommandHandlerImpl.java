package microarch.delivery.core.application.commands;

import libs.errs.Error;
import libs.errs.UnitResult;
import microarch.delivery.core.domain.services.CourierAssignDomainService;
import microarch.delivery.core.ports.CourierRepository;
import microarch.delivery.core.ports.OrderRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AssignOrderCommandHandlerImpl implements AssignOrderCommandHandler {
    private final OrderRepository orderRepository;
    private final CourierRepository courierRepository;
    private final CourierAssignDomainService courierAssignDomainService;

    public AssignOrderCommandHandlerImpl(OrderRepository orderRepository, CourierRepository courierRepository,
            CourierAssignDomainService courierAssignDomainService) {
        this.orderRepository = orderRepository;
        this.courierRepository = courierRepository;
        this.courierAssignDomainService = courierAssignDomainService;
    }

    @Override
    @Transactional
    public UnitResult<Error> handle(AssignOrderCommand command) {
        var orderOpt = orderRepository.findAnyNewlyCreated();
        if (orderOpt.isEmpty())
            return UnitResult.success();
        var order = orderOpt.get();

        var assignResult = courierAssignDomainService.assignOrder(order, courierRepository.findAll());
        if (assignResult.isFailure())
            return UnitResult.failure(assignResult.getError());

        courierRepository.save(assignResult.getValue());
        orderRepository.save(order);

        return UnitResult.success();
    }
}
