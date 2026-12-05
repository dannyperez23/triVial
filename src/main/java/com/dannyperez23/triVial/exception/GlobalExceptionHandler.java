package com.dannyperez23.triVial.exception;

import com.dannyperez23.triVial.dto.ErrorResponse;
import com.dannyperez23.triVial.dto.FieldErrorDetail;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.ArrayList;
import java.util.List;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(DuplicateFieldException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public ErrorResponse handleDuplicateField(DuplicateFieldException ex) {
        FieldErrorDetail detail = new FieldErrorDetail(ex.getField(), ex.getMessage());
        return new ErrorResponse(HttpStatus.CONFLICT.value(), List.of(detail));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErrorResponse handleValidation(MethodArgumentNotValidException ex) {
        List<FieldError> fieldErrorsList = ex.getBindingResult().getFieldErrors();
        List<FieldErrorDetail> fieldErrorDetailsList = new ArrayList<>();
        for (FieldError fieldError : fieldErrorsList) {
            FieldErrorDetail fieldErrorDetail = new FieldErrorDetail(fieldError.getField(), fieldError.getDefaultMessage());
            fieldErrorDetailsList.add(fieldErrorDetail);
        }
        return new ErrorResponse(HttpStatus.BAD_REQUEST.value(), fieldErrorDetailsList);
    }

    // Covers the signup race condition: two simultaneous signups pass the duplicate checks, and the DB rejects the second
    // TODO: narrow this once other features write to the DB (currently catches all constraint violations)
    @ExceptionHandler(DataIntegrityViolationException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public ErrorResponse handleDataIntegrityViolation(DataIntegrityViolationException ex) {
        FieldErrorDetail detail = new FieldErrorDetail(null, "Username or email is already taken");
        return new ErrorResponse(HttpStatus.CONFLICT.value(), List.of(detail));
    }

}
