package au.edu.sydney.elec5619.tripsync.service;

import org.springframework.stereotype.Service;

import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import au.edu.sydney.elec5619.tripsync.repository.UserRepository;
import au.edu.sydney.elec5619.tripsync.model.User;
import au.edu.sydney.elec5619.tripsync.DTO.UserDTO;
import java.util.List;

@Service
public class UserService {
    @Autowired
    private UserRepository userRepository; // Inject UserRepository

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
}
