package com.example.subscriptionmanager.subscription;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

public class CreateSubscriptionRequestTest {
    Validator validator= Validation.buildDefaultValidatorFactory().getValidator();

    private CreateSubscriptionRequest validRequest() {
        CreateSubscriptionRequest request = new CreateSubscriptionRequest();
        // call the nine setters with valid values
        request.setVendor("Slack");
        request.setPlanName("Business Plus");
        request.setCost(new BigDecimal("12.50"));
        request.setBillingCycle(BillingCycle.MONTHLY);
        request.setStartDate(LocalDate.of(2026, 1, 15));
        request.setRenewalDate(LocalDate.of(2027, 1, 15));
        request.setTrialEndDate(null);
        request.setNoticePeriodDays(30);
        request.setAutoRenew(true);
        return request;
    }

    @Test
    void validRequest_hasNoViolations() {
        CreateSubscriptionRequest request = validRequest();

        Set<ConstraintViolation<CreateSubscriptionRequest>> violations = validator.validate(request);

        assertTrue(violations.isEmpty());
    }

    @Test
    void costWithThreeDecimals_isRejected(){
        CreateSubscriptionRequest request = validRequest();

        request.setCost(new BigDecimal("12.503"));

        Set<ConstraintViolation<CreateSubscriptionRequest>> violations = validator.validate(request);

        assertFalse(violations.isEmpty());
        assertEquals(1,violations.size());

        ConstraintViolation<CreateSubscriptionRequest> violation = violations.iterator().next();
        assertEquals("cost",violation.getPropertyPath().toString());
    }

    @Test
    void negativeNoticePeriod_isRejected(){
        CreateSubscriptionRequest request = validRequest();

        request.setNoticePeriodDays(-50);

        Set<ConstraintViolation<CreateSubscriptionRequest>> violations = validator.validate(request);

        assertFalse(violations.isEmpty());
        assertEquals(1,violations.size());

        ConstraintViolation<CreateSubscriptionRequest> violation = violations.iterator().next();
        assertEquals("noticePeriodDays",violation.getPropertyPath().toString());
    }
}
