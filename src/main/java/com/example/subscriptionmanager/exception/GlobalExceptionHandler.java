package com.example.subscriptionmanager.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidation(MethodArgumentNotValidException ex){

        HttpStatus status = HttpStatus.BAD_REQUEST;
        Map<String,String> details=new HashMap<>();

        for(FieldError error:ex.getBindingResult().getFieldErrors()){

            String field=error.getField();
            String message=error.getDefaultMessage();
            if(details.containsKey(field)){
                String newMessage=details.get(field)+"; "+message;
                details.put(field,newMessage);

            }
            else {

                details.put(field,message);
            }
        }

        ErrorResponse errorResponse= new ErrorResponse(
                status.value(),
                status.getReasonPhrase(),
                "Validation Failed",
                details
        );

        return ResponseEntity
                .status(status)
                .body(errorResponse);
    }

    @ExceptionHandler(EmailAlreadyExistsException.class)
    public ResponseEntity<ErrorResponse> handleEmailAlreadyExists(EmailAlreadyExistsException ex){
        HttpStatus status=HttpStatus.CONFLICT;
        Map<String,String> details=new HashMap<>();

        ErrorResponse errorResponse=new ErrorResponse(
                status.value(),
                status.getReasonPhrase(),
                ex.getMessage(),
                details
        );
        return ResponseEntity.status(status).body(errorResponse);
    }

    @ExceptionHandler(UserNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleUserNotFound(UserNotFoundException ex){
        HttpStatus status=HttpStatus.NOT_FOUND;
        Map<String,String> details=new HashMap<>();

        ErrorResponse errorResponse=new ErrorResponse(
                status.value(),
                status.getReasonPhrase(),
                ex.getMessage(),
                details
        );
        return ResponseEntity.status(status).body(errorResponse);
    }

    @ExceptionHandler(InvalidEmailOrPasswordException.class)
    public ResponseEntity<ErrorResponse> handleInvalidEmailOrPassword(InvalidEmailOrPasswordException ex){
        HttpStatus status=HttpStatus.UNAUTHORIZED;
        Map<String,String> details=new HashMap<>();

        ErrorResponse errorResponse=new ErrorResponse(
                status.value(),
                status.getReasonPhrase(),
                ex.getMessage(),
                details
        );

        return ResponseEntity.status(status).body(errorResponse);
    }

    @ExceptionHandler(LastAdminException.class)
    public ResponseEntity<ErrorResponse> handleLastAdminException(LastAdminException ex){
        HttpStatus status=HttpStatus.CONFLICT;
        Map<String,String> details=new HashMap<>();

        ErrorResponse errorResponse=new ErrorResponse(
                status.value(),
                status.getReasonPhrase(),
                ex.getMessage(),
                details
        );

        return ResponseEntity.status(status).body(errorResponse);
    }
}
