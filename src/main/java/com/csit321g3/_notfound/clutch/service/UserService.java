    package com.csit321g3._notfound.clutch.service;

    import java.util.List;
    import org.springframework.beans.factory.annotation.Autowired;
    import org.springframework.stereotype.Service;

    import com.csit321g3._notfound.clutch.repository.UserRepository;
import com.csit321g3._notfound.clutch.authentication.LoginResponse;
import com.csit321g3._notfound.clutch.entity.UserEntity;

    @Service
    public class UserService {

        @Autowired
        UserRepository urepo;

        public UserService(UserRepository urepo) {
            this.urepo = urepo;
        }

        public UserEntity postUser(UserEntity user) {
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

                user.setFirstName(newUserDetails.getFirstName());
                user.setLastName(newUserDetails.getLastName());
                user.setMiddleName(newUserDetails.getMiddleName());
                user.setEmail(newUserDetails.getEmail());
                user.setPasswordHash(newUserDetails.getPasswordHash());
                user.setRole(newUserDetails.getRole());
                user.setAccountStatus(newUserDetails.getAccountStatus());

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

            // Replace with passwordEncoder.matches(rawPassword, user.getPasswordHash()) once hashing is enabled
            if (user.getPasswordHash() == null || !user.getPasswordHash().equals(rawPassword)) {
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