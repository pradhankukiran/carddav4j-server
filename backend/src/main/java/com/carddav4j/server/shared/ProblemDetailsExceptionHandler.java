package com.carddav4j.server.shared;

import com.carddav4j.server.addressbook.AddressBookNotFoundException;
import com.carddav4j.server.addressbook.DuplicateAddressBookException;
import com.carddav4j.server.contacts.ContactNotFoundException;
import com.carddav4j.server.users.DuplicateUserException;
import java.util.stream.Collectors;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class ProblemDetailsExceptionHandler {

    @ExceptionHandler(DuplicateUserException.class)
    ResponseEntity<ApiError> handleDuplicateUser(DuplicateUserException exception) {
        return error("USER_ALREADY_EXISTS", exception.getMessage(), HttpStatus.CONFLICT);
    }

    @ExceptionHandler(DuplicateAddressBookException.class)
    ResponseEntity<ApiError> handleDuplicateAddressBook(DuplicateAddressBookException exception) {
        return error("ADDRESS_BOOK_ALREADY_EXISTS", exception.getMessage(), HttpStatus.CONFLICT);
    }

    @ExceptionHandler(AddressBookNotFoundException.class)
    ResponseEntity<ApiError> handleAddressBookNotFound(AddressBookNotFoundException exception) {
        return error("ADDRESS_BOOK_NOT_FOUND", exception.getMessage(), HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(ContactNotFoundException.class)
    ResponseEntity<ApiError> handleContactNotFound(ContactNotFoundException exception) {
        return error("CONTACT_NOT_FOUND", exception.getMessage(), HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    ResponseEntity<ApiError> handleIllegalArgument(IllegalArgumentException exception) {
        return error("INVALID_REQUEST", exception.getMessage(), HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    ResponseEntity<ApiError> handleValidation(MethodArgumentNotValidException exception) {
        String message = exception.getBindingResult().getFieldErrors().stream()
                .map(this::formatFieldError)
                .collect(Collectors.joining("; "));
        return error("VALIDATION_FAILED", message, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(BadCredentialsException.class)
    ResponseEntity<ApiError> handleBadCredentials() {
        return error("BAD_CREDENTIALS", "Invalid username or password", HttpStatus.UNAUTHORIZED);
    }

    private ResponseEntity<ApiError> error(String code, String message, HttpStatus status) {
        return ResponseEntity.status(status)
                .body(new ApiError(code, message, status.value()));
    }

    private String formatFieldError(FieldError fieldError) {
        return fieldError.getField() + " " + fieldError.getDefaultMessage();
    }
}
