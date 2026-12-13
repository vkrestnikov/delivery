package microarch.delivery.adapters.in.http;

import jakarta.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j;
import microarch.delivery.adapters.in.http.model.Error;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

@Slf4j
@Order(Ordered.HIGHEST_PRECEDENCE)
@RestControllerAdvice(basePackageClasses = CreateOrderController.class)
public class DeliveryExceptionHandler extends ResponseEntityExceptionHandler {

    @ExceptionHandler(DeliveryHttpException.class)
    public ResponseEntity<Error> handleDeliveryError(DeliveryHttpException exception) {
        if (exception.getStatus().is5xxServerError())
            return handleUnexpectedError(exception);
        return errorResponse(exception.getStatus(), exception.getMessage());
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<Error> handleConstraintViolation(ConstraintViolationException exception) {
        return errorResponse(HttpStatus.BAD_REQUEST, "Некорректные параметры запроса");
    }

    @ExceptionHandler(OptimisticLockingFailureException.class)
    public ResponseEntity<Error> handleOptimisticLock(OptimisticLockingFailureException exception) {
        return errorResponse(HttpStatus.CONFLICT, "Данные уже изменены другим запросом");
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Error> handleUnexpectedError(Exception exception) {
        log.error("Ошибка при обработке HTTP-запроса", exception);
        return errorResponse(HttpStatus.INTERNAL_SERVER_ERROR, "Внутренняя ошибка сервиса");
    }

    @Override
    protected ResponseEntity<Object> handleExceptionInternal(Exception exception, Object body, HttpHeaders headers,
            HttpStatusCode status, WebRequest request) {
        if (status.value() == HttpStatus.BAD_REQUEST.value()) {
            body = new Error(status.value(), "Некорректные параметры запроса");
        } else if (status.is5xxServerError()) {
            log.error("Ошибка при обработке HTTP-запроса", exception);
            body = new Error(status.value(), "Внутренняя ошибка сервиса");
        } else {
            return super.handleExceptionInternal(exception, body, headers, status, request);
        }

        var responseHeaders = new HttpHeaders();
        responseHeaders.putAll(headers);
        responseHeaders.setContentType(MediaType.APPLICATION_JSON);
        return super.handleExceptionInternal(exception, body, responseHeaders, status, request);
    }

    private static ResponseEntity<Error> errorResponse(HttpStatus status, String message) {
        return ResponseEntity.status(status).contentType(MediaType.APPLICATION_JSON)
                .body(new Error(status.value(), message));
    }
}
