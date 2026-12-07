package com.csit321g3._notfound.clutch.controller;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.csit321g3._notfound.clutch.service.UserService;
import com.csit321g3._notfound.clutch.authentication.LoginRequest;
import com.csit321g3._notfound.clutch.authentication.LoginResponse;
import com.csit321g3._notfound.clutch.entity.UserEntity;

@RestController
@RequestMapping("/api/users")
@CrossOrigin(origins = "http://localhost:5173")
public class UserController {

    @Autowired
    UserService userv;

    public UserController() {

    }

    public UserController(UserService userv) {
        this.userv = userv;
    }

    @PostMapping("/createNewUser")
    public UserEntity createNewUser(@RequestBody UserEntity user) {
        return userv.postUser(user);
    }

    @GetMapping("/getAllUsers")
    public List<UserEntity> getAllUsers() {
        return userv.getAllUsers();
    }

    @GetMapping("/getUser/{id}")
    public UserEntity getUserById(@PathVariable Long id) {
        return userv.getUserById(id);
    }

    @GetMapping("/getUsersForPermission")
    public List<UserEntity> getUsersForPermission(
            @RequestParam(required = false) Long excludeUserId) {
        return userv.getAllUsersExcludingAdmin(excludeUserId);
    }

    @PutMapping("/updateUserStatus/{id}")
    public ResponseEntity<?> updateUserStatus(
            @PathVariable Long id,
            @RequestBody UserEntity newUserDetails) {
        try {
            if (newUserDetails.getAccountStatus() == null) {
                return ResponseEntity.badRequest().body("accountStatus is required");
            }
            UserEntity updated = userv.updateUserStatus(id, newUserDetails.getAccountStatus());
            return ResponseEntity.ok(updated);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

    @PutMapping("/updateUser")
    public UserEntity updateUser(@RequestParam Long id, @RequestBody UserEntity newUserDetails) {
        return userv.putUser(id, newUserDetails);
    }

    @DeleteMapping("/deleteUser/{id}")
    public String deleteUser(@PathVariable Long id) {
        return userv.deleteUser(id);
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request) {
        try {
            LoginResponse response = userv.authenticateUser(request.email(), request.password());
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(e.getMessage());
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(e.getMessage());
        }
    }
}   