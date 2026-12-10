package microarch.delivery.core.domain.services;

import libs.errs.Error;
import libs.errs.Result;
import libs.errs.UnitResult;
import microarch.delivery.core.domain.model.Courier.Courier;
import microarch.delivery.core.domain.model.Order.Order;

import java.util.List;

public interface CourierAssignDomainService {
    Result<Courier, Error> assignOrder(Order order, List<Courier> courierList);
}
