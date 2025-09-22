package au.edu.sydney.elec5619.tripsync.controller;

import org.springframework.web.bind.annotation.*;

import java.util.Collections;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import au.edu.sydney.elec5619.tripsync.DTO.SigninRequest;
import au.edu.sydney.elec5619.tripsync.DTO.SignupRequest;
import au.edu.sydney.elec5619.tripsync.DTO.UserDTO;
import au.edu.sydney.elec5619.tripsync.model.User;
import au.edu.sydney.elec5619.tripsync.service.UserService;


@RestController
@RequestMapping("/api/users")
@CrossOrigin(origins = "http://localhost:3000")
public class AuthController {

    @Autowired
    private UserService userService;

    @PostMapping("/signup")
    public ResponseEntity<?> signup(@RequestBody SignupRequest signupRequest) {
        try {
            User user = userService.signup(signupRequest);
            // Return UserDTO without password
            UserDTO userDTO = new UserDTO(
                user.getUserId(),
                user.getEmail(),
                user.getUsername(),
                user.getProfilePicture()
            );
            return ResponseEntity.ok(userDTO);
        } catch (Exception e) {
            return ResponseEntity
                    .badRequest()
                    .body(Collections.singletonMap("message", e.getMessage()));
        }
    }

    @PostMapping("/signin")
    public ResponseEntity<?> signin(@RequestBody SigninRequest request) {
        try {
            User user = userService.signin(request);
            UserDTO userDTO = new UserDTO(
                user.getUserId(),
                user.getEmail(),
                user.getUsername(),
                user.getProfilePicture()
            );
            return ResponseEntity.ok(userDTO);
        } catch (Exception e) {
            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .body(Collections.singletonMap("message", e.getMessage()));
        }
    }
}
