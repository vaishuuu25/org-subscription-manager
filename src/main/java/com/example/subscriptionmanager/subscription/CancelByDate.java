package com.example.subscriptionmanager.subscription;

import java.time.LocalDate;

public class CancelByDate {
    public static LocalDate calculate(LocalDate renewalDate,int noticePeriodDays){
        return renewalDate.minusDays(noticePeriodDays);
    }
}
