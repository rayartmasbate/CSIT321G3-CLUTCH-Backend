package com.csit321g3._notfound.clutch.service;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.csit321g3._notfound.clutch.authentication.LoginResponse;
import com.csit321g3._notfound.clutch.entity.UserEntity;
import com.csit321g3._notfound.clutch.repository.UserRepository;

@Service
public class UserService {

    @Autowired
    private UserRepository urepo;

    @Autowired
    private PasswordEncoder passwordEncoder;

    public UserService() {
    }

    public UserService(UserRepository urepo) {
        this.urepo = urepo;
    }

    public UserService(UserRepository urepo, PasswordEncoder passwordEncoder) {
        this.urepo = urepo;
        this.passwordEncoder = passwordEncoder;
    }

    private boolean isAlreadyBCryptHash(String value) {
        return value != null && value.matches("^\\$2[aby]\\$\\d{2}\\$.{53}$");
    }

    public UserEntity postUser(UserEntity user) {
        if (user.getEmail() != null) {
            user.setEmail(user.getEmail().trim().toLowerCase());
        }

        String rawOrHash = user.getPasswordHash();
        if (rawOrHash == null || rawOrHash.isBlank()) {
            throw new IllegalArgumentException("Password is required.");
        }

        if (!isAlreadyBCryptHash(rawOrHash)) {
            user.setPasswordHash(passwordEncoder.encode(rawOrHash));
        }

        return urepo.save(user);
    }

    public List<UserEntity> getAllUsers() {
        return urepo.findAll();
    }

    public UserEntity getUserById(Long id) {
        try {
            return urepo.findById(id).get();
        } catch (Exception e) {
            System.out.println(e.getMessage());
            return null;
        }
    }

    public UserEntity putUser(Long id, UserEntity newUserDetails) {
        try {
            UserEntity user = urepo.findById(id).get();

            if (newUserDetails.getFirstName() != null) {
                user.setFirstName(newUserDetails.getFirstName());
            }
            if (newUserDetails.getLastName() != null) {
                user.setLastName(newUserDetails.getLastName());
            }
            if (newUserDetails.getMiddleName() != null) {
                user.setMiddleName(newUserDetails.getMiddleName());
            }
            if (newUserDetails.getEmail() != null) {
                user.setEmail(newUserDetails.getEmail().trim().toLowerCase());
            }
            if (newUserDetails.getPasswordHash() != null && !newUserDetails.getPasswordHash().isBlank()) {
                String nextPass = newUserDetails.getPasswordHash();
                user.setPasswordHash(
                    isAlreadyBCryptHash(nextPass) ? nextPass : passwordEncoder.encode(nextPass)
                );
            }
            if (newUserDetails.getRole() != null) {
                user.setRole(newUserDetails.getRole());
            }
            if (newUserDetails.getAccountStatus() != null) {
                user.setAccountStatus(newUserDetails.getAccountStatus());
            }

            return urepo.save(user);
        } catch (Exception e) {
            System.out.println(e.getMessage());
            return null;
        }
    }

    public String deleteUser(Long id) {
        try {
            UserEntity user = urepo.findById(id).get();
            urepo.delete(user);
            return "User " + id + " is successfully deleted!";
        } catch (Exception e) {
            return "User " + id + " does not exist!";
        }
    }

    public List<UserEntity> getAllUsersExcludingAdmin(Long excludeUserId) {
        return urepo.findAll()
            .stream()
            .filter(user -> excludeUserId == null || !user.getUserId().equals(excludeUserId))
            .toList();
    }

    public UserEntity updateUserStatus(Long id, UserEntity.AccountStatus newStatus) {
        UserEntity user = urepo.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("User not found with ID: " + id));

        user.setAccountStatus(newStatus);
        return urepo.save(user);
    }

    public LoginResponse authenticateUser(String email, String rawPassword) {
        String normalizedEmail = email.trim().toLowerCase();
        UserEntity user = urepo.findByEmail(normalizedEmail)
            .orElseThrow(() -> new IllegalArgumentException("No account found with this email."));

        if (user.getAccountStatus() != null && user.getAccountStatus() != UserEntity.AccountStatus.ACTIVE) {
            throw new IllegalStateException("Account is " + user.getAccountStatus().name().toLowerCase() + ".");
        }

        if (user.getPasswordHash() == null || rawPassword == null
                || !passwordEncoder.matches(rawPassword, user.getPasswordHash())) {
            throw new IllegalArgumentException("Invalid email or password.");
        }

        return new LoginResponse(
            user.getUserId(),
            user.getEmail(),
            user.getFirstName(),
            user.getLastName(),
            user.getRole(),
            user.getAccountStatus()
        );
    }
}