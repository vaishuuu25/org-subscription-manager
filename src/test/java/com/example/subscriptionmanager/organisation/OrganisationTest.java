package com.example.subscriptionmanager.organisation;

import org.junit.jupiter.api.Test;

import java.util.Currency;

import static org.junit.jupiter.api.Assertions.assertThrows;

public class OrganisationTest {
    @Test
    public void newOrganisation_whenCurrencyIsNull_throwsException(){
        assertThrows(NullPointerException.class,
                ()->new Organisation("Org1",null));
    }
}
