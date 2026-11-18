package com.example.subscriptionmanager.user.dto;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.Test;

import java.util.Currency;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class RegisterRequestTest {

    private final Validator validator= Validation.buildDefaultValidatorFactory().getValidator();

    @Test
    public void registerRequest_whenAllFieldsValid_hasNoViolations(){
        Set<ConstraintViolation<RegisterRequest>> violations = validator.validate(validRequest());
        assertTrue(violations.isEmpty());
    }

    @Test
    public void registerRequest_whenCurrencyIsNull_hasViolationOnCurrency(){
        RegisterRequest request = validRequest();
        request.setCurrency(null);
        Set<ConstraintViolation<RegisterRequest>> violations = validator.validate(request);
        assertEquals(1, violations.size());
        ConstraintViolation<RegisterRequest> violation=violations.iterator().next();
        assertEquals("currency",violation.getPropertyPath().toString());
    }

    @Test
    public void registerRequest_whenOrganisationNameIsTooLong_hasViolationOnOrganisationName(){
        RegisterRequest request = validRequest();
        request.setOrganisationName("a".repeat(101));
        Set<ConstraintViolation<RegisterRequest>> violations = validator.validate(request);
        assertEquals(1, violations.size());
        ConstraintViolation<RegisterRequest> violation=violations.iterator().next();
        assertEquals("organisationName",violation.getPropertyPath().toString());
    }

    public RegisterRequest validRequest(){
        RegisterRequest registerRequest=new RegisterRequest();
        registerRequest.setUserName("dummy");
        registerRequest.setEmail("dummy@gmail.com");
        registerRequest.setPassword("dummy1234");
        registerRequest.setOrganisationName("Org1");
        registerRequest.setCurrency(Currency.getInstance("INR"));
        return registerRequest;
    }
}
