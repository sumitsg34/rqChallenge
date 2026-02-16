package com.reliaquest.api.controller;

import com.reliaquest.api.exception.DataValidationException;
import com.reliaquest.api.exception.ServiceException;
import com.reliaquest.api.model.Response;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.client.HttpClientErrorException;

@Slf4j
@ControllerAdvice
public class ApiServiceControllerAdvice {

    @ExceptionHandler
    protected ResponseEntity<?> handleClientError(HttpClientErrorException ex) {
        log.error("Client Error while handling web request.", ex);
        if(ex.getStatusCode() == HttpStatus.TOO_MANY_REQUESTS) {
            return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS)
                    .body(Response.error("You have made too many requests. Please try again after some time."));
        }
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(Response.error(ex.getResponseBodyAsString()));
    }

    @ExceptionHandler
    protected ResponseEntity<?> handleServiceException(ServiceException ex) {
        log.error("Internal Server Error while handling web request.", ex);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Response.error("Internal Server Error. Please try again."));
    }

    @ExceptionHandler
    protected ResponseEntity<?> handleDataValidationException(DataValidationException ex) {
        log.error("Bad request error while handling web request.", ex);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(Response.error(ex.getMessage()));
    }

    @ExceptionHandler
    protected ResponseEntity<?> handleInternalServerError(Throwable ex) {
        log.error("Error handling web request.", ex);
        return ResponseEntity.internalServerError()
                .body(Response.error(ex.getMessage()));
    }


}
