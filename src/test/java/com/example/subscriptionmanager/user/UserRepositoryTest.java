package com.example.subscriptionmanager.user;

import com.example.subscriptionmanager.organisation.Organisation;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@AutoConfigureTestDatabase(replace= AutoConfigureTestDatabase.Replace.NONE)
public class UserRepositoryTest {

        @Autowired
        private UserRepository userRepository;

        @Autowired
        private TestEntityManager entityManager;

        @Test
        void saveUser_thenFindById_returnsSameUser(){
            Organisation org1=new Organisation("Org1");
            entityManager.persist(org1);
            User user=new User("Anny","annyhathaway@example.com","12345");
            user.setOrganisation(org1);
            userRepository.save(user);

            entityManager.flush();
            entityManager.clear();
            User userResponse=userRepository.findById(user.getId()).orElseThrow(()->
                    new IllegalStateException("User with id " + user.getId()
                    + " not found after save and reload"));
            assertEquals("Anny",userResponse.getName());
            assertEquals("annyhathaway@example.com",userResponse.getEmail());
        }

        @Test
        void findAll_whenUsersBelongToDifferentOrganisations_reproducesNPlusOne(){
            // creating three different organisations
            Organisation org1=new Organisation("Org1");
            Organisation org2=new Organisation("Org2");
            Organisation org3=new Organisation("Org3");
            entityManager.persist(org1);
            entityManager.persist(org2);
            entityManager.persist(org3);

            User user1=new User("User1","user1@gmail.com","user1");
            user1.setOrganisation(org1);
            entityManager.persist(user1);

            User user2=new User("User2","user2@gmail.com","user2");
            user2.setOrganisation(org1);
            entityManager.persist(user2);

            User user3=new User("User3","user3@gmail.com","user3");
            user3.setOrganisation(org2);
            entityManager.persist(user3);

            User user4=new User("User4","user4@gmail.com","user4");
            user4.setOrganisation(org2);
            entityManager.persist(user4);

            User user5=new User("User5","user5@gmail.com","user5");
            user5.setOrganisation(org3);
            entityManager.persist(user5);

            User user6=new User("User6","user6@gmail.com","user6");
            user6.setOrganisation(org3);
            entityManager.persist(user6);

            entityManager.flush();
            entityManager.clear();
            userRepository.findAll();
        }

    @Test
    void findAllBy_whenUsersBelongToDifferentOrganisations_loadsUsersAndOrganisationsInOneQuery(){
        // creating three different organisations
        Organisation org1=new Organisation("Org1");
        Organisation org2=new Organisation("Org2");
        Organisation org3=new Organisation("Org3");
        entityManager.persist(org1);
        entityManager.persist(org2);
        entityManager.persist(org3);

        User user1=new User("User1","user1@gmail.com","user1");
        user1.setOrganisation(org1);
        entityManager.persist(user1);

        User user2=new User("User2","user2@gmail.com","user2");
        user2.setOrganisation(org1);
        entityManager.persist(user2);

        User user3=new User("User3","user3@gmail.com","user3");
        user3.setOrganisation(org2);
        entityManager.persist(user3);

        User user4=new User("User4","user4@gmail.com","user4");
        user4.setOrganisation(org2);
        entityManager.persist(user4);

        User user5=new User("User5","user5@gmail.com","user5");
        user5.setOrganisation(org3);
        entityManager.persist(user5);

        User user6=new User("User6","user6@gmail.com","user6");
        user6.setOrganisation(org3);
        entityManager.persist(user6);

        entityManager.flush();
        entityManager.clear();
        userRepository.findAllBy();
    }

    @Test
    void findByEmail_whenEmailExists_returnsUser(){

            Organisation org1=new Organisation("Org1");
            entityManager.persist(org1);
            User user1=new User("User1","user1@gmail.com","user1");
            user1.setOrganisation(org1);

            entityManager.persist(user1);
            entityManager.flush();
            entityManager.clear();

            User userFound=userRepository.findByEmail("user1@gmail.com")
                    .orElseThrow(()->
                            new IllegalStateException("User with email " + user1.getEmail()
                                    + " not found after save and reload"));
            assertEquals("User1",userFound.getName());
            assertEquals("user1@gmail.com",userFound.getEmail());
    }

    @Test
    void findByEmail_whenEmailDoesNotExist_returnsEmptyOptional(){
        Organisation org1=new Organisation("Org1");
        entityManager.persist(org1);
        User user1=new User("User1","user1@gmail.com","user1");
        user1.setOrganisation(org1);

        entityManager.persist(user1);
        entityManager.flush();
        entityManager.clear();

        Optional<User> userNotFound=userRepository.findByEmail("dummy@gmail.com");
        assertTrue(userNotFound.isEmpty());
    }

    @Test
    void saveUser_whenNewUser_roleIsMemberAfterReload(){
        Organisation org1=new Organisation("Org1");
        entityManager.persist(org1);
        User user1=new User("User1","user1@gmail.com","user1");
        user1.setOrganisation(org1);

        entityManager.persist(user1);
        entityManager.flush();
        entityManager.clear();

        User userResp=userRepository.findById(user1.getId())
                        .orElseThrow(()->
                                new IllegalStateException("User with id " + user1.getId()
                                        + " not found after save and reload"));

        assertEquals(Role.MEMBER,userResp.getRole());
    }

    @Test
    void findAllByOrganisation_Id_whenTwoOrganisations_returnsOnlyMatchingUsers(){
        Organisation org1=new Organisation("Org1");
        Organisation org2=new Organisation("Org2");
        entityManager.persist(org1);
        entityManager.persist(org2);

        User user1=new User("User1","user1@gmail.com","user1");
        user1.setOrganisation(org1);
        entityManager.persist(user1);

        User user2=new User("User2","user2@gmail.com","user2");
        user2.setOrganisation(org1);
        entityManager.persist(user2);

        User user3=new User("User3","user3@gmail.com","user3");
        user3.setOrganisation(org2);
        entityManager.persist(user3);

        User user4=new User("User4","user4@gmail.com","user4");
        user4.setOrganisation(org2);
        entityManager.persist(user4);

        User user5=new User("User5","user5@gmail.com","user5");
        user5.setOrganisation(org2);
        entityManager.persist(user5);

        entityManager.flush();
        entityManager.clear();

        List<User> usersOfOrg1=userRepository.findAllByOrganisation_Id(org1.getId());
        assertEquals(2,usersOfOrg1.size());

        for(User user:usersOfOrg1){
            assertEquals("Org1",user.getOrganisation().getName());
        }

        List<User> usersOfOrg2=userRepository.findAllByOrganisation_Id(org2.getId());
        assertEquals(3,usersOfOrg2.size());

        for(User user:usersOfOrg2){
            assertEquals("Org2",user.getOrganisation().getName());
        }
    }

    @Test
    void findAllByOrganisation_Id_whenOrganisationHasNoUsers_returnsEmptyList(){
        Organisation org1=new Organisation("Org1");
        entityManager.persist(org1);

        Organisation org2=new Organisation("Org2");
        entityManager.persist(org2);
        User user1=new User("User1","user1@gmail.com","user1");
        user1.setOrganisation(org2);
        entityManager.persist(user1);

        entityManager.flush();
        entityManager.clear();

        List<User> usersOfOrg1=userRepository.findAllByOrganisation_Id(org1.getId());
        assertTrue(usersOfOrg1.isEmpty());
    }
}
