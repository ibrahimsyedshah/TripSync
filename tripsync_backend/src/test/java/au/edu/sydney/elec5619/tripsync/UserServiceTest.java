package au.edu.sydney.elec5619.tripsync;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import au.edu.sydney.elec5619.tripsync.DTO.SigninRequest;
import au.edu.sydney.elec5619.tripsync.DTO.SignupRequest;
import au.edu.sydney.elec5619.tripsync.DTO.UserDTO;
import au.edu.sydney.elec5619.tripsync.model.User;
import au.edu.sydney.elec5619.tripsync.repository.UserRepository;
import au.edu.sydney.elec5619.tripsync.service.UserService;

@ExtendWith(MockitoExtension.class)
public class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private BCryptPasswordEncoder passwordEncoder;

    @InjectMocks
    private UserService userService;

    private User sampleUser;

    @BeforeEach
    void setup() {
        sampleUser = new User();
        sampleUser.setUserId(1L);
        sampleUser.setEmail("alice@example.com");
        sampleUser.setUsername("alice");
        sampleUser.setPassword("hashedPassword");
        sampleUser.setProfilePicture("http://image.url");
    }

    // -------------------------
    // signup tests
    // -------------------------
    @Test
    void signup_success() throws Exception {
        SignupRequest req = new SignupRequest();
        req.setEmail("newuser@example.com");
        req.setPassword("password123");
        req.setUsername("newuser");

        when(userRepository.findByEmail("newuser@example.com")).thenReturn(Optional.empty());
        when(passwordEncoder.encode("password123")).thenReturn("encodedPassword");

        User savedUser = new User();
        savedUser.setUserId(10L);
        savedUser.setEmail("newuser@example.com");
        savedUser.setUsername("newuser");
        savedUser.setPassword("encodedPassword");

        when(userRepository.save(any(User.class))).thenReturn(savedUser);

        User result = userService.signup(req);

        assertThat(result.getUserId()).isEqualTo(10L);
        assertThat(result.getEmail()).isEqualTo("newuser@example.com");
        assertThat(result.getPassword()).isEqualTo("encodedPassword");
    }

    @Test
    void signup_duplicateEmail_throws() {
        SignupRequest req = new SignupRequest();
        req.setEmail("alice@example.com");
        req.setPassword("pass");

        when(userRepository.findByEmail("alice@example.com")).thenReturn(Optional.of(sampleUser));

        assertThrows(Exception.class, () -> userService.signup(req));
    }

    // -------------------------
    // signin tests
    // -------------------------
    @Test
    void signin_success() throws Exception {
        SigninRequest req = new SigninRequest();
        req.setEmail("alice@example.com");
        req.setPassword("rawPassword");

        when(userRepository.findByEmail("alice@example.com")).thenReturn(Optional.of(sampleUser));
        when(passwordEncoder.matches("rawPassword", "hashedPassword")).thenReturn(true);

        User result = userService.signin(req);

        assertThat(result.getUserId()).isEqualTo(1L);
    }

    @Test
    void signin_invalidPassword_throws() {
        SigninRequest req = new SigninRequest();
        req.setEmail("alice@example.com");
        req.setPassword("wrong");

        when(userRepository.findByEmail("alice@example.com")).thenReturn(Optional.of(sampleUser));
        when(passwordEncoder.matches("wrong", "hashedPassword")).thenReturn(false);

        assertThrows(Exception.class, () -> userService.signin(req));
    }

    // -------------------------
    // updateUsername
    // -------------------------
    @Test
    void updateUsername_success() throws Exception {
        when(userRepository.updateUsernameById(1L, "bob")).thenReturn(1);
        when(userRepository.findById(1L)).thenReturn(Optional.of(sampleUser));

        UserDTO dto = userService.updateUsername(1L, "bob");
        assertThat(dto.getUsername()).isEqualTo("alice"); // sampleUser username is returned in DTO
        verify(userRepository).updateUsernameById(1L, "bob");
    }

    @Test
    void updateUsername_empty_throws() {
        assertThrows(Exception.class, () -> userService.updateUsername(1L, ""));
    }

    // -------------------------
    // updateEmail
    // -------------------------
    @Test
    void updateEmail_success() throws Exception {
        when(userRepository.findByEmail("bob@example.com")).thenReturn(Optional.empty());
        when(userRepository.updateEmailById(1L, "bob@example.com")).thenReturn(1);
        when(userRepository.findById(1L)).thenReturn(Optional.of(sampleUser));

        UserDTO dto = userService.updateEmail(1L, "bob@example.com");
        assertThat(dto.getEmail()).isEqualTo("alice@example.com"); // original sampleUser email in DTO
        verify(userRepository).updateEmailById(1L, "bob@example.com");
    }

    @Test
    void updateEmail_invalid_throws() {
        assertThrows(Exception.class, () -> userService.updateEmail(1L, "invalidEmail"));
    }

    // -------------------------
    // updateProfilePicture
    // -------------------------
    @Test
    void updateProfilePicture_success() throws Exception {
        when(userRepository.updateProfilePictureById(1L, "http://new.url")).thenReturn(1);
        when(userRepository.findById(1L)).thenReturn(Optional.of(sampleUser));

        UserDTO dto = userService.updateProfilePicture(1L, "http://new.url");
        assertThat(dto.getProfilePicture()).isEqualTo("http://image.url");
    }

    @Test
    void updateProfilePicture_empty_throws() {
        assertThrows(Exception.class, () -> userService.updateProfilePicture(1L, ""));
    }

    // -------------------------
    // updatePassword
    // -------------------------
    @Test
    void updatePassword_success() throws Exception {
        when(userRepository.findById(1L)).thenReturn(Optional.of(sampleUser));
        when(passwordEncoder.matches("oldpass", "hashedPassword")).thenReturn(true);
        when(passwordEncoder.encode("newpass")).thenReturn("newHashed");
        when(userRepository.updatePasswordById(eq(1L), anyString())).thenReturn(1);

        userService.updatePassword(1L, "oldpass", "newpass");

        verify(userRepository).updatePasswordById(eq(1L), eq("newHashed"));
    }

    @Test
    void updatePassword_wrongOldPassword_throws() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(sampleUser));
        when(passwordEncoder.matches("wrong", "hashedPassword")).thenReturn(false);

        assertThrows(Exception.class, () -> userService.updatePassword(1L, "wrong", "newpass"));
    }

    // -------------------------
    // getUserDTOById & getUserById
    // -------------------------
    @Test
    void getUserDTOById_success() throws Exception {
        when(userRepository.findById(1L)).thenReturn(Optional.of(sampleUser));

        UserDTO dto = userService.getUserDTOById(1L);
        assertThat(dto.getUserId()).isEqualTo(1L);
        assertThat(dto.getEmail()).isEqualTo("alice@example.com");
    }

    @Test
    void getUserDTOById_notFound_throws() {
        when(userRepository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(Exception.class, () -> userService.getUserDTOById(99L));
    }

    @Test
    void getUserById_success() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(sampleUser));
        UserDTO dto = userService.getUserById(1L);
        assertThat(dto.getUserId()).isEqualTo(1L);
    }

    @Test
    void getUserById_notFound_throws() {
        when(userRepository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(RuntimeException.class, () -> userService.getUserById(99L));
    }

    // -------------------------
    // getAllUsers
    // -------------------------
    @Test
    void getAllUsers_success() {
        when(userRepository.findAll()).thenReturn(List.of(sampleUser));

        List<UserDTO> users = userService.getAllUsers();
        assertThat(users).hasSize(1);
        assertThat(users.get(0).getUserId()).isEqualTo(1L);
    }

    // -------------------------
    // updateUserProfile
    // -------------------------
    @Test
    void updateUserProfile_success() {
        User updated = new User();
        updated.setUsername("newAlice");
        updated.setEmail("newalice@example.com");
        updated.setProfilePicture("http://newpic.url");

        // No email conflict
        when(userRepository.findById(1L)).thenReturn(Optional.of(sampleUser));
        when(userRepository.findByEmail("newalice@example.com")).thenReturn(Optional.empty());
        when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

        UserDTO dto = userService.updateUserProfile(1L, updated);

        assertThat(dto.getUsername()).isEqualTo("newAlice");
        assertThat(dto.getEmail()).isEqualTo("newalice@example.com");
        assertThat(dto.getProfilePicture()).isEqualTo("http://newpic.url");

        verify(userRepository).save(any(User.class));
    }

    @Test
    void updateUserProfile_emailConflict_throws() {
        User updated = new User();
        updated.setEmail("existing@example.com");

        User otherUser = new User();
        otherUser.setUserId(2L);
        otherUser.setEmail("existing@example.com");

        when(userRepository.findById(1L)).thenReturn(Optional.of(sampleUser));
        when(userRepository.findByEmail("existing@example.com")).thenReturn(Optional.of(otherUser));

        assertThrows(RuntimeException.class, () -> userService.updateUserProfile(1L, updated));
    }

    // -------------------------
    // createUser
    // -------------------------
    @Test
    void createUser_success() {
        User user = new User();
        user.setEmail("alice@example.com");
        user.setUsername("alice");
        user.setPassword("pass123");

        when(userRepository.save(any(User.class))).thenAnswer(inv -> {
            User u = inv.getArgument(0);
            u.setUserId(1L); // simulate DB-generated ID
            return u;
        });

        UserDTO dto = userService.createUser(user);

        assertThat(dto).isNotNull();
        assertThat(dto.getUserId()).isEqualTo(1L);
        assertThat(dto.getEmail()).isEqualTo("alice@example.com");
        assertThat(dto.getUsername()).isEqualTo("alice");
        verify(userRepository).save(any(User.class));
    }
    // -------------------------
    // signInRequestDTO
    // -------------------------
    @Test
    void signInRequestDTO(){
        SigninRequest request = new SigninRequest("alice@example.com", "alice");
    }
}