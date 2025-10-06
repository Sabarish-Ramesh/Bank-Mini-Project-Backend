// exception/GlobalExceptionHandler.java
package com.rsdrawz.bankapplication.exception;

import org.springframework.http.*;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.context.request.WebRequest;

import java.time.Instant;

@ControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ApiError> badInput(IllegalArgumentException ex, WebRequest req) {
        var err = ApiError.builder()
                .timestamp(Instant.now())
                .status(HttpStatus.BAD_REQUEST.value())
                .error("Bad Request")
                .message(ex.getMessage())
                .path(req.getDescription(false))
                .build();
        return new ResponseEntity<>(err, HttpStatus.BAD_REQUEST);
    }

//    @ExceptionHandler(MethodArgumentNotValidException.class)
//    public ResponseEntity<String> handleValidation(MethodArgumentNotValidException ex) {
//        // Get the first field error message only
//        String message = ex.getBindingResult().getFieldErrors()
//                .stream()
//                .findFirst()
//                .map(err -> err.getDefaultMessage())
//                .orElse("Validation error");
//        return ResponseEntity.badRequest().body(message);
//    }
//@ExceptionHandler(IllegalArgumentException.class)
//public ResponseEntity<String> handleIllegalArgument(IllegalArgumentException ex) {
//    return ResponseEntity.badRequest().body(ex.getMessage());
//}


    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ApiError> notFound(ResourceNotFoundException ex, WebRequest req) {
        var err = ApiError.builder()
                .timestamp(Instant.now())
                .status(HttpStatus.NOT_FOUND.value())
                .error("Not Found")
                .message(ex.getMessage())
                .path(req.getDescription(false))
                .build();
        return new ResponseEntity<>(err, HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(InsufficientFundsException.class)
    public ResponseEntity<ApiError> insufficient(InsufficientFundsException ex, WebRequest req) {
        var err = ApiError.builder()
                .timestamp(Instant.now())
                .status(HttpStatus.BAD_REQUEST.value())
                .error("Insufficient Funds")
                .message(ex.getMessage())
                .path(req.getDescription(false))
                .build();
        return new ResponseEntity<>(err, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiError> all(Exception ex, WebRequest req) {
        var err = ApiError.builder()
                .timestamp(Instant.now())
                .status(HttpStatus.BAD_REQUEST.value())
                .error("Bad Request")
                .message(ex.getMessage())
                .path(req.getDescription(false))
                .build();
        return new ResponseEntity<>(err, HttpStatus.BAD_REQUEST);
    }

}
