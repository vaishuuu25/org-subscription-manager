package com.example.subscriptionmanager.subscription;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class CancelByDateTest {
    @Test
    void calculate_returnsRenewalDateMinusNoticeDays(){
        LocalDate result=CancelByDate.calculate(LocalDate.of(2027,3,18),30);
        assertEquals(LocalDate.of(2027,2,16),result);
    }

    @Test
    void calculate_crossingMonthEnd_returnsLastDayOfPreviousMonth(){
        LocalDate result=CancelByDate.calculate(LocalDate.of(2027,5,1),1);
        assertEquals(LocalDate.of(2027,4,30),result);
    }

    @Test
    void calculate_inLeapYear_returnsFebruary29(){
        LocalDate result=CancelByDate.calculate(LocalDate.of(2028,3,1),1);
        assertEquals(LocalDate.of(2028,2,29),result);
    }

}
