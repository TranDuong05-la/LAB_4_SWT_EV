package com.example.demo.exception;

import com.example.demo.exception.exceptions.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.InternalAuthenticationServiceException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class APIExceptionHandler {
    // chạy mỗi khi dính lỗi
    @ExceptionHandler(MethodArgumentNotValidException.class) //thu vien cho user bt nhap sai format
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ResponseEntity handleBadException(MethodArgumentNotValidException exception) {
        String message = " ";

        for(FieldError fieldError : exception.getBindingResult().getFieldErrors()) {
            message += fieldError.getField() + ": " + fieldError.getDefaultMessage()+"\n";
        }

        return ResponseEntity.badRequest().body(message);
    }

//    try catch login
    @ExceptionHandler(BadCredentialsException.class) //thu vien cho user bt nhap sai format
    public ResponseEntity handleBadCredentialException(BadCredentialsException exception) {
        return ResponseEntity.status(401).body("Invalid username or password");
    }
    // token
    @ExceptionHandler(InternalAuthenticationServiceException.class) //thu vien cho user bt nhap sai format
    public ResponseEntity handleInternalAuthenticationServiceException(InternalAuthenticationServiceException exception) {
        return ResponseEntity.status(401).body("Invalid username or password");
    }

    @ExceptionHandler(AuthenticationException.class) //thu vien cho user bt nhap sai format
    public ResponseEntity handleAuthenticationException(AuthenticationException exception) {
        return ResponseEntity.status(401).body(exception.getMessage());
    }

    /**
     * Handle BookingException
     */
    @ExceptionHandler(BookingException.class)
    public ResponseEntity handleBookingException(BookingException exception) {
        return ResponseEntity.status(401).body(exception.getMessage());
    }

    /**
     * Handle DuplicateResourceException
     */
    @ExceptionHandler(DuplicateResourceException.class)
    public ResponseEntity handleDuplicateResourceException(DuplicateResourceException exception) {
        return ResponseEntity.status(401).body(exception.getMessage());

    }

    /**
     * Handle UnauthorizedException
     */
    @ExceptionHandler(UnauthorizedException.class)
    public ResponseEntity handleUnauthorizedException(UnauthorizedException exception) {
        return ResponseEntity.status(401).body(exception.getMessage());
    }

    /**
     * Handle InvalidRequestException
     */
    @ExceptionHandler(InvalidRequestException.class)
    public ResponseEntity handleInvalidRequestException(InvalidRequestException exception) {
        return ResponseEntity.status(401).body(exception.getMessage());
    }



}
