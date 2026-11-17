package com.example.subscriptionmanager.organisation;


import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;

import java.util.Currency;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@DataJpaTest
@AutoConfigureTestDatabase(replace= AutoConfigureTestDatabase.Replace.NONE)
public class OrganisationRepositoryTest {


        @Autowired
        private OrganisationRepository organisationRepository;

        @Autowired
        private EntityManager entityManager;

        @Test
        void saveOrganisation_thenFindById_returnsSameOrganisation() {
            Organisation organisation =new Organisation("Black", Currency.getInstance("INR"));
            organisationRepository.save(organisation);
            entityManager.flush();
            entityManager.clear();
            Organisation orgResponse= organisationRepository.findById(organisation.getId())
                    .orElseThrow(()->new IllegalStateException("Organisation with id " + organisation.getId()
                            + " not found after save and reload"));
            assertEquals("Black",orgResponse.getName());

        }

        @Test
        void newOrganisation_whenSaved_setsCreatedAt(){
                Organisation org1=new Organisation("Org1",Currency.getInstance("INR"));
                organisationRepository.save(org1);

                entityManager.flush();
                entityManager.clear();

                Organisation orgResponse=organisationRepository.findById(org1.getId())
                            .orElseThrow(()->new IllegalStateException("Organisation with id " + org1.getId()
                    + " not found after save and reload"));

                assertNotNull(orgResponse.getCreatedAt());

        }
}
