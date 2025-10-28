package au.edu.sydney.elec5619.tripsync.service;

import org.springframework.stereotype.Service;

import java.util.stream.Collectors;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import org.springframework.beans.factory.annotation.Value;

import java.security.Key;

import org.springframework.beans.factory.annotation.Autowired;
import au.edu.sydney.elec5619.tripsync.repository.UserRepository;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import au.edu.sydney.elec5619.tripsync.model.User;
import au.edu.sydney.elec5619.tripsync.DTO.UserDTO;
import au.edu.sydney.elec5619.tripsync.DTO.SigninRequest;
import au.edu.sydney.elec5619.tripsync.DTO.SignupRequest;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Optional;

@Service
public class UserService {
    @Autowired
    private UserRepository userRepository; // Inject UserRepository

    private final BCryptPasswordEncoder passwordEncoder;

    @Value("R+LaKo7si+FOH0kMMkkXkBCV6vRw6AVa4bkEcfx2Vrc=")
    private String secret;

    private Key key() {
        return Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }

    @Autowired
    public UserService(UserRepository userRepository, BCryptPasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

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

        // BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new Exception("Invalid email or password");
        }

        return user; // or later, generate a JWT token here
    }

    // -------------------------------------------------------
    // Profile Update Methods
    // -------------------------------------------------------

    @Transactional
    public UserDTO updateUsername(Long userId, String username) throws Exception {
        if (username == null || username.trim().isEmpty()) {
            throw new Exception("Username cannot be empty");
        }

        int updated = userRepository.updateUsernameById(userId, username);
        if (updated == 0)
            throw new Exception("User not found");

        return getUserDTOById(userId);
    }

    @Transactional
    public UserDTO updateEmail(Long userId, String email) throws Exception {
        if (email == null || !email.contains("@")) {
            throw new Exception("Invalid email address");
        }

        // Prevent duplicate emails
        Optional<User> existing = userRepository.findByEmail(email);
        if (existing.isPresent() && !existing.get().getUserId().equals(userId)) {
            throw new Exception("Email already in use");
        }

        int updated = userRepository.updateEmailById(userId, email);
        if (updated == 0)
            throw new Exception("User not found");

        return getUserDTOById(userId);
    }

    @Transactional
    public UserDTO updateProfilePicture(Long userId, String profilePicture) throws Exception {
        if (profilePicture == null || profilePicture.trim().isEmpty()) {
            throw new Exception("Profile picture URL cannot be empty");
        }

        int updated = userRepository.updateProfilePictureById(userId, profilePicture);
        if (updated == 0)
            throw new Exception("User not found");

        return getUserDTOById(userId);
    }

    @Transactional
    public void updatePassword(Long userId, String oldPassword, String newPassword) throws Exception {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new Exception("User not found"));

        if (!passwordEncoder.matches(oldPassword, user.getPassword())) {
            throw new Exception("Old password is incorrect");
        }

        String encodedNewPassword = passwordEncoder.encode(newPassword);
        int updated = userRepository.updatePasswordById(userId, encodedNewPassword);
        if (updated == 0)
            throw new Exception("Failed to update password");
    }

    // -------------------------------------------------------
    // Helper
    // -------------------------------------------------------

    public UserDTO getUserDTOById(Long userId) throws Exception {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new Exception("User not found"));
        return new UserDTO(
                user.getUserId(),
                user.getEmail(),
                user.getUsername(),
                user.getProfilePicture());
    }

    // Fetch user by ID
    public UserDTO getUserById(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        return new UserDTO(
                user.getUserId(),
                user.getEmail(),
                user.getUsername(),
                user.getProfilePicture());
    }

    // Update multiple fields of the user's profile at once
    @Transactional
    public UserDTO updateUserProfile(Long userId, User updatedUser) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Only update fields that are provided (not null)
        if (updatedUser.getUsername() != null && !updatedUser.getUsername().trim().isEmpty()) {
            user.setUsername(updatedUser.getUsername());
        }
        if (updatedUser.getEmail() != null && !updatedUser.getEmail().trim().isEmpty()) {
            // Prevent email conflicts
            Optional<User> existing = userRepository.findByEmail(updatedUser.getEmail());
            if (existing.isPresent() && !existing.get().getUserId().equals(userId)) {
                throw new RuntimeException("Email already in use");
            }
            user.setEmail(updatedUser.getEmail());
        }
        if (updatedUser.getProfilePicture() != null && !updatedUser.getProfilePicture().trim().isEmpty()) {
            user.setProfilePicture(updatedUser.getProfilePicture());
        }

        // Save updated user
        User savedUser = userRepository.save(user);

        return new UserDTO(
                savedUser.getUserId(),
                savedUser.getEmail(),
                savedUser.getUsername(),
                savedUser.getProfilePicture());
    }

    protected boolean passwordEncoderMatches(String raw, String encoded) {
        return passwordEncoder.matches(raw, encoded);
    }

    public Optional<User> getUserByEmail(String email) {
        Optional<User> user = userRepository.findByEmail(email);
        return user;
    }

    public String createToken(String email) {
        return Jwts.builder()
            .setSubject(email.toLowerCase())
            .signWith(key())
            .compact();
    }

    // Parse the token to get the email back
    public String parseEmail(String token) {
        var body = Jwts.parserBuilder()
            .setSigningKey(key())
            .build()
            .parseClaimsJws(token)
            .getBody();
        return body.getSubject();
    }

    @Transactional
    public void resetPassword(String token, String newPassword) {
        String email;
        try {
            email = parseEmail(token);
            System.out.println("EMAIL: " + email);
        }
        catch (Exception e) {
            throw new RuntimeException("Invalid token to reset password");
        }

        User user = userRepository.findByEmail(email)
        .orElseThrow(() -> new RuntimeException("No user email found to reset password"));

        String encodedNewPassword = passwordEncoder.encode(newPassword);
        int updated = userRepository.updatePasswordById(user.getUserId(), encodedNewPassword);
        if (updated == 0) throw new RuntimeException("Failed to update password");
    }
}
