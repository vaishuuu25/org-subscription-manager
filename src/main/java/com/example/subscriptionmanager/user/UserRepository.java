package com.example.subscriptionmanager.user;

import com.example.subscriptionmanager.organisation.Organisation;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User,Long> {
        Optional<User> findByEmail(String email);

        @EntityGraph(attributePaths = {"organisation"})
        List<User> findAllBy();

        List<User> findAllByOrganisation_Id(Long id);

        Optional<User> findByIdAndOrganisation_Id(Long id,Long organisationId);

        Long countByOrganisation_IdAndRoleAndActiveIsTrue(Long organisationId,Role role);

        Optional<User> findByIdAndOrganisation_IdAndActiveIsTrue(Long id,Long organisationId);

        Optional<User> findByEmailAndActiveIsTrue(String email);

}
