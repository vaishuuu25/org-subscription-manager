package com.example.subscriptionmanager.organisation;


import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import static org.junit.jupiter.api.Assertions.assertEquals;

@DataJpaTest
@AutoConfigureTestDatabase(replace= AutoConfigureTestDatabase.Replace.NONE)
public class OrganisationRepositoryTest {


        @Autowired
        private OrganisationRepository organisationRepository;

        @Autowired
        private EntityManager entityManager;

        @Test
        void saveOrganisation_thenFindById_returnsSameOrganisation() {
            Organisation organisation =new Organisation("Black");
            organisationRepository.save(organisation);
            entityManager.flush();
            entityManager.clear();
            Organisation orgResponse= organisationRepository.findById(organisation.getId())
                    .orElseThrow(()->new IllegalStateException("Organisation with id " + organisation.getId()
                            + " not found after save and reload"));
            assertEquals("Black",orgResponse.getName());

        }
}
