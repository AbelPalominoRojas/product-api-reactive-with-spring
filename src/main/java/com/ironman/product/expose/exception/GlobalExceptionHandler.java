package com.ironman.product.expose.exception;

import com.ironman.product.exception.ApplicationException;
import com.ironman.product.model.api.ExceptionDetailResponse;
import com.ironman.product.model.api.ExceptionResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.bind.support.WebExchangeBindException;
import reactor.core.publisher.Mono;

import java.util.List;

import static com.ironman.product.util.Constant.*;
import static com.ironman.product.exception.ApplicationException.ExceptionType;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(WebExchangeBindException.class)
    public Mono<ResponseEntity<ExceptionResponse>> handleMethodArgumentNotValidException(WebExchangeBindException exception) {
        var details = exception.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(fieldError -> new ExceptionDetailResponse()
                        .component(fieldError.getField())
                        .message(fieldError.getDefaultMessage()))
                .toList();

        ExceptionResponse response = createExceptionResponse(MESSAGE_INVALID_INPUT_DATA, details);

        return Mono.just(ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response));
    }

    @ExceptionHandler(ApplicationException.class)
    public Mono<ResponseEntity<ExceptionResponse>> handleApplicationException(ApplicationException exception) {
        var detail = new ExceptionDetailResponse()
                .component(exception.getComponent())
                .message(exception.getMessage());

        String message = messageFromExceptionType(exception.getExceptionType());
        ExceptionResponse response = createExceptionResponse(message, List.of(detail));

        HttpStatus status = mapToJaxRsExceptionType(exception.getExceptionType());
        return Mono.just(ResponseEntity.status(status).body(response));
    }


    private ExceptionResponse createExceptionResponse(String message, List<ExceptionDetailResponse> details) {
        return new ExceptionResponse()
                .message(message)
                .details(details);
    }

    private String messageFromExceptionType(ExceptionType exceptionType) {
        return switch (exceptionType) {
            case BAD_REQUEST -> MESSAGE_INVALID_INPUT_DATA;
            case NOT_FOUND -> MESSAGE_RESOURCE_NOT_FOUND;
            case INTERNAL_SERVER_ERROR -> MESSAGE_INTERNAL_ERROR;
            default -> MESSAGE_UNEXPECTED_ERROR;
        };
    }

    private HttpStatus mapToJaxRsExceptionType(ExceptionType exceptionType) {
        return switch (exceptionType) {
            case BAD_REQUEST -> HttpStatus.BAD_REQUEST;
            case NOT_FOUND -> HttpStatus.NOT_FOUND;
            default -> HttpStatus.INTERNAL_SERVER_ERROR;
        };
    }

}
