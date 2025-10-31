package au.edu.sydney.elec5619.tripsync.controller;

import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;
import org.springframework.beans.factory.annotation.Autowired;

import java.net.URLEncoder;

import au.edu.sydney.elec5619.tripsync.DTO.UserDTO;
import au.edu.sydney.elec5619.tripsync.model.User;
import au.edu.sydney.elec5619.tripsync.service.UserService;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/users")
public class UserController {

    @Autowired
    private UserService userService;

    // ------------------------------------------------------------
    // Get all users (for admin / debug)
    // ------------------------------------------------------------
    @GetMapping
    public List<UserDTO> getAllUsers() {
        return userService.getAllUsers();
    }

    // ------------------------------------------------------------
    // Get a single user by ID
    // ------------------------------------------------------------
    @GetMapping("/{userId}")
    public ResponseEntity<?> getUserById(@PathVariable("userId") Long userId) {
        try {
            UserDTO user = userService.getUserDTOById(userId);
            return ResponseEntity.ok(user);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", e.getMessage()));
        }
    }

    // ------------------------------------------------------------
    // Create a new user (for signup)
    // ------------------------------------------------------------
    @PostMapping
    public ResponseEntity<?> createUser(@RequestBody User user) {
        try {
            UserDTO createdUser = userService.createUser(user);
            return ResponseEntity.status(HttpStatus.CREATED).body(createdUser);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    // ------------------------------------------------------------
    // Update username
    // ------------------------------------------------------------
    @PatchMapping("/{userId}/username")
    public ResponseEntity<?> updateUsername(
            @PathVariable("userId") Long userId,
            @RequestBody Map<String, String> request) {
        try {
            String username = request.get("username");
            UserDTO updatedUser = userService.updateUsername(userId, username);
            return ResponseEntity.ok(updatedUser);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    // ------------------------------------------------------------
    // Update email
    // ------------------------------------------------------------
    @PatchMapping("/{userId}/email")
    public ResponseEntity<?> updateEmail(
            @PathVariable("userId") Long userId,
            @RequestBody Map<String, String> request) {
        try {
            String email = request.get("email");
            UserDTO updatedUser = userService.updateEmail(userId, email);
            return ResponseEntity.ok(updatedUser);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    // ------------------------------------------------------------
    // Update profile picture (URL only)
    // ------------------------------------------------------------
    @PatchMapping("/{userId}/profile-picture")
    public ResponseEntity<?> updateProfilePicture(
            @PathVariable("userId") Long userId,
            @RequestBody Map<String, String> request) {
        try {
            String profilePicture = request.get("profilePicture");
            UserDTO updatedUser = userService.updateProfilePicture(userId, profilePicture);
            return ResponseEntity.ok(updatedUser);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    // ------------------------------------------------------------
    // Update password
    // ------------------------------------------------------------
    @PatchMapping("/{userId}/password")
    public ResponseEntity<?> updatePassword(
            @PathVariable("userId") Long userId,
            @RequestBody Map<String, String> request) {
        try {
            String oldPassword = request.get("oldPassword");
            String newPassword = request.get("newPassword");
            userService.updatePassword(userId, oldPassword, newPassword);
            return ResponseEntity.ok(Map.of("message", "Password updated successfully"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    // ------------------------------------------------------------
    // Forgot password
    // ------------------------------------------------------------
    @PostMapping("/forgot")
    public ResponseEntity<Void> forgot(@RequestBody Map<String,String> body) {
        String email = body.getOrDefault("email", "").toLowerCase();
        userService.getUserByEmail(email).ifPresent(u -> {
        // Simpler token – just includes email, no expiry or password hash
        String token = userService.createToken(email);  // new simpler method
        String link = "http://localhost:3000" + "/reset?token=" +
                URLEncoder.encode(token, StandardCharsets.UTF_8);

        // try {
        //     var msg = new SimpleMailMessage();
        //     msg.setTo(email);
        //     msg.setSubject("Reset your password");
        //     msg.setText("Click the link to reset your password:\n" + link);
        //     mail.send(msg);
        // } catch (Exception e) {
        //     System.out.println("RESET LINK for " + email + ": " + link);
        // }

        System.out.println("RESET LINK → " + link);

    });
        return ResponseEntity.ok().build();
    }

    // ------------------------------------------------------------
    // Reset password
    // ------------------------------------------------------------
    @PostMapping("/reset-password")
    public ResponseEntity<Void> reset(@RequestBody Map<String,String> body) {
        String token = body.getOrDefault("token", "");
        String newPassword = body.getOrDefault("newPassword", "").toLowerCase();
        if (token == null || newPassword == null || newPassword.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid payload");
        }

        userService.resetPassword(token, newPassword);
        return ResponseEntity.noContent().build();
    }
}