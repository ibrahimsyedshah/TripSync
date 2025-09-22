package au.edu.sydney.elec5619.tripsync.service;

import org.springframework.stereotype.Service;

import java.util.stream.Collectors;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import org.springframework.beans.factory.annotation.Autowired;
import au.edu.sydney.elec5619.tripsync.repository.UserRepository;
import au.edu.sydney.elec5619.tripsync.model.User;
import au.edu.sydney.elec5619.tripsync.DTO.UserDTO;
import au.edu.sydney.elec5619.tripsync.DTO.SigninRequest;
import au.edu.sydney.elec5619.tripsync.DTO.SignupRequest;
import java.util.List;

@Service
public class UserService {
    @Autowired
    private UserRepository userRepository; // Inject UserRepository

    private BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    // Convert all Users to DTOs
    public List<UserDTO> getAllUsers() {
        return userRepository.findAll()
                .stream()
                .map(user -> new UserDTO(
                        user.getUserId(),
                        user.getEmail(),
                        user.getUsername(),
                        user.getProfilePicture()))
                .collect(Collectors.toList());
    }

    // Save new User and return DTO
    public UserDTO createUser(User user) {
        User savedUser = userRepository.save(user);
        return new UserDTO(
                savedUser.getUserId(),
                savedUser.getEmail(),
                savedUser.getUsername(),
                savedUser.getProfilePicture());
    }

    // New signup method
    public User signup(SignupRequest request) throws Exception {
        // Check for duplicate email
        if (userRepository.findByEmail(request.getEmail()).isPresent()) {
            throw new Exception("Email already registered");
        }

        // Hash the password
        String encodedPassword = passwordEncoder.encode(request.getPassword());

        // Set username: use provided or generate from email
        String username = request.getUsername();
        if (username == null || username.isEmpty()) {
            username = request.getEmail().split("@")[0];
        }

        // Create new User entity
        User newUser = new User();
        newUser.setEmail(request.getEmail());
        newUser.setPassword(encodedPassword);
        newUser.setUsername(username);

        // Save to database
        return userRepository.save(newUser);
    }

    public User signin(SigninRequest request) throws Exception {
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new Exception("Invalid email or password"));

        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        if (!encoder.matches(request.getPassword(), user.getPassword())) {
            throw new Exception("Invalid email or password");
        }

        return user; // or later, generate a JWT token here
    }
}
