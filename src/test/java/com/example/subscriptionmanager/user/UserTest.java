package com.example.subscriptionmanager.user;

import com.example.subscriptionmanager.organisation.Organisation;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertThrows;

public class UserTest {

    @Test
    void newUser_whenOrganisationIsNull_throwsException(){
        Organisation org1=new Organisation("Org1");
        assertThrows(NullPointerException.class,()->
                new User("Anny","annyhathaway@example.com","12345",
                        null));
    }
}
