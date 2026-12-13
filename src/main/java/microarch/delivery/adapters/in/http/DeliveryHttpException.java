package microarch.delivery.adapters.in.http;

import libs.errs.Error;
import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
final class DeliveryHttpException extends RuntimeException {
    private final HttpStatus status;

    private DeliveryHttpException(HttpStatus status, Error error) {
        super(error.getMessage());
        this.status = status;
    }

    static DeliveryHttpException badRequest(Error error) {
        return new DeliveryHttpException(HttpStatus.BAD_REQUEST, error);
    }

    static DeliveryHttpException conflict(Error error) {
        return new DeliveryHttpException(HttpStatus.CONFLICT, error);
    }

    static DeliveryHttpException internalError(Error error) {
        return new DeliveryHttpException(HttpStatus.INTERNAL_SERVER_ERROR, error);
    }
}
