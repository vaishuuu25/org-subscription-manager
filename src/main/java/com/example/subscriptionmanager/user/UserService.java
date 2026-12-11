package com.example.subscriptionmanager.user;

import com.example.subscriptionmanager.exception.EmailAlreadyExistsException;
import com.example.subscriptionmanager.exception.LastAdminException;
import com.example.subscriptionmanager.exception.OrganisationNotFoundException;
import com.example.subscriptionmanager.exception.UserNotFoundException;
import com.example.subscriptionmanager.organisation.Organisation;
import jakarta.persistence.EntityManager;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
public class UserService {

    private  final EntityManager entityManager;
    private final PasswordEncoder passwordEncoder;
    private final UserRepository userRepository;

    public UserService(EntityManager entityManager, PasswordEncoder passwordEncoder,
                       UserRepository userRepository) {
        this.entityManager = entityManager;
        this.passwordEncoder = passwordEncoder;
        this.userRepository=userRepository;
    }

    @Transactional
        public CreateUserResponse createUser(CreateUserRequest userRequest, Long organisationId){

        Optional<User> userOptional=userRepository.findByEmail(userRequest.getEmail());

        if(userOptional.isPresent()){
            throw new EmailAlreadyExistsException("User with email "+userRequest.getEmail()+" already exists.");
        }

        Organisation organisation=entityManager.find(Organisation.class,organisationId);

        if(organisation==null){
            throw new OrganisationNotFoundException();
        }
        User user=new User(userRequest.getName(), userRequest.getEmail(),
                    passwordEncoder.encode(userRequest.getTemporaryPassword()),
                    organisation);

        entityManager.persist(user);

        CreateUserResponse userResponse=new CreateUserResponse(user.getId(), user.getName(), user.getEmail(),
                    user.getRole(), organisationId);

        return userResponse;
        }

    @Transactional
    public UserResponse changeRole(Long userId,Long organisationId,ChangeRoleRequest roleRequest){
        Optional<User> userOptional=userRepository.findByIdAndOrganisation_IdAndActiveIsTrue(userId,organisationId);

        if(userOptional.isEmpty()){
            throw new UserNotFoundException();
        }

        User user=userOptional.get();
        if(roleRequest.getRole()!=Role.ADMIN){
            checkNotLastActiveAdmin(user);
        }

        user.changeRole(roleRequest.getRole());

        return new UserResponse(user.getId(), user.getName(), user.getEmail(),user.getRole(),user.getOrganisation().getId());
    }

    @Transactional
    public void removeUser(Long id,Long organisationId){
        Optional<User> userOptional=userRepository.findByIdAndOrganisation_IdAndActiveIsTrue(id,organisationId);

        if(userOptional.isEmpty()){
            throw new UserNotFoundException();
        }

        User user=userOptional.get();
        checkNotLastActiveAdmin(user);
        user.deactivate();
    }


    private void checkNotLastActiveAdmin(User user){
        if(!user.isActive() || user.getRole()!=Role.ADMIN){
            return;
        }

        Long activeAdmins=userRepository.countByOrganisation_IdAndRoleAndActiveIsTrue(
                user.getOrganisation().getId(),user.getRole());

        if(activeAdmins<=1){
            throw new LastAdminException();
        }
    }

}
