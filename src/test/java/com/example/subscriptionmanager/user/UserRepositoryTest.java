package com.example.subscriptionmanager.user;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import static org.junit.jupiter.api.Assertions.assertEquals;

@DataJpaTest
@AutoConfigureTestDatabase(replace= AutoConfigureTestDatabase.Replace.NONE)
public class UserRepositoryTest {

        @Autowired
        private UserRepository userRepository;

        @Autowired
        private TestEntityManager entityManager;

        @Test
        void saveUser_thenFindById_returnsSameUser(){
            User user=new User("Anny","annyhathaway@example.com","12345");
            userRepository.save(user);
            entityManager.flush();
            entityManager.clear();
            User userResponse=userRepository.findById(user.getId()).orElseThrow(()->
                    new IllegalStateException("User with id " + user.getId()
                    + " not found after save and reload"));
            assertEquals("Anny",userResponse.getName());
            assertEquals("annyhathaway@example.com",userResponse.getEmail());
        }
}
