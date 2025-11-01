package au.edu.sydney.elec5619.tripsync;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.lang.reflect.Field;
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

    @Test
    void signup_usernameNull_generatesFromEmail() throws Exception {
        SignupRequest req = new SignupRequest();
        req.setEmail("generated@example.com");
        req.setPassword("password123");
        req.setUsername(null); // this triggers the branch

        when(userRepository.findByEmail("generated@example.com")).thenReturn(Optional.empty());
        when(passwordEncoder.encode("password123")).thenReturn("encodedPassword");

        // Capture the User object saved to the repo
        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
        User saved = new User();
        saved.setUserId(42L);
        saved.setEmail("generated@example.com");
        saved.setUsername("generated");
        saved.setPassword("encodedPassword");

        when(userRepository.save(any(User.class))).thenReturn(saved);

        User result = userService.signup(req);

        // Verify the username fallback from email was used
        verify(userRepository).save(userCaptor.capture());
        User capturedUser = userCaptor.getValue();
        assertEquals("generated", capturedUser.getUsername());
        assertEquals("generated@example.com", capturedUser.getEmail());
        assertEquals("encodedPassword", capturedUser.getPassword());

        // Returned result should match what repo returned
        assertEquals(42L, result.getUserId());
        assertEquals("generated", result.getUsername());
    }

    @Test
    void signup_usernameEmpty_generatesFromEmail() throws Exception {
        SignupRequest req = new SignupRequest();
        req.setEmail("auto@example.com");
        req.setPassword("pass123");
        req.setUsername(""); // triggers the empty case

        when(userRepository.findByEmail("auto@example.com")).thenReturn(Optional.empty());
        when(passwordEncoder.encode("pass123")).thenReturn("encodedPass");

        User saved = new User();
        saved.setUserId(99L);
        saved.setEmail("auto@example.com");
        saved.setUsername("auto");
        saved.setPassword("encodedPass");

        when(userRepository.save(any(User.class))).thenReturn(saved);

        User result = userService.signup(req);

        assertEquals("auto", result.getUsername());
        verify(userRepository).save(argThat(u -> u.getUsername().equals("auto")));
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

    @Test
    void signin_invalidEmail_throwsException() {
        SigninRequest req = new SigninRequest();
        req.setEmail("nonexistent@example.com");
        req.setPassword("wrongpass");

        when(userRepository.findByEmail("nonexistent@example.com"))
                .thenReturn(Optional.empty());

        Exception ex = assertThrows(Exception.class, () -> userService.signin(req));

        assertEquals("Invalid email or password", ex.getMessage());
        verify(userRepository).findByEmail("nonexistent@example.com");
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

    @Test
    void updateUsername_null_throws() {
        assertThrows(Exception.class, () -> userService.updateUsername(1L, null));
    }

    @Test
    void updateUsername_user_not_found() throws Exception {
        when(userRepository.updateUsernameById(1L, "bob")).thenReturn(0);
        Exception ex = assertThrows(Exception.class, () -> {
            userService.updateUsername(1L, "bob");
        });

        assertEquals("User not found", ex.getMessage());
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
        assertThrows(Exception.class, () -> userService.updateEmail(1L, null));
    }

    @Test
    void updateEmail_emailAlreadyInUse_throws() throws Exception {
        User otherUser = new User();
        otherUser.setUserId(2L);
        otherUser.setEmail("bob@example.com");

        when(userRepository.findByEmail("bob@example.com")).thenReturn(Optional.of(otherUser));

        Exception ex = assertThrows(Exception.class, () -> userService.updateEmail(1L, "bob@example.com"));
        assertEquals("Email already in use", ex.getMessage());
    }

    @Test
    void updateEmail_updatedZero_throws() throws Exception {
        when(userRepository.findByEmail("alice@example.com")).thenReturn(Optional.empty());
        when(userRepository.updateEmailById(1L, "alice@example.com")).thenReturn(0);

        Exception ex = assertThrows(Exception.class, () -> userService.updateEmail(1L, "alice@example.com"));
        assertEquals("User not found", ex.getMessage());
    }

    @Test
    void updateEmail_duplicateEmail_throwsException() {
        Long userId = 1L;
        String newEmail = "test@example.com";

        User anotherUser = new User();
        anotherUser.setUserId(2L);

        when(userRepository.findByEmail(newEmail)).thenReturn(Optional.of(anotherUser));

        Exception ex = assertThrows(Exception.class, () ->
                userService.updateEmail(userId, newEmail)
        );

        assertEquals("Email already in use", ex.getMessage());
        verify(userRepository).findByEmail(newEmail);
        verify(userRepository, never()).updateEmailById(any(), any());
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

    @Test
    void updateProfilePicture_nullOrEmpty_throwsException() {
        Long userId = 1L;

        Exception ex1 = assertThrows(Exception.class, () ->
                userService.updateProfilePicture(userId, null)
        );
        assertEquals("Profile picture URL cannot be empty", ex1.getMessage());

        Exception ex2 = assertThrows(Exception.class, () ->
                userService.updateProfilePicture(userId, "   ")
        );
        assertEquals("Profile picture URL cannot be empty", ex2.getMessage());

        verify(userRepository, never()).updateProfilePictureById(anyLong(), anyString());
    }

    @Test
    void updateProfilePicture_userNotFound_throwsException() {
        Long userId = 1L;
        String url = "http://test.com/pic.jpg";

        when(userRepository.updateProfilePictureById(userId, url)).thenReturn(0); // simulate no user found

        Exception ex = assertThrows(Exception.class, () ->
                userService.updateProfilePicture(userId, url)
        );

        assertEquals("User not found", ex.getMessage());
        verify(userRepository).updateProfilePictureById(userId, url);
        verify(userRepository, never()).findById(anyLong()); // confirm getUserDTOById never called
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

    @Test
    void updatePassword_userNotFound_throwsException() {
        Long userId = 99L;
        String oldPass = "oldpass";
        String newPass = "newpass";

        when(userRepository.findById(userId)).thenReturn(Optional.empty());

        Exception ex = assertThrows(Exception.class, () ->
                userService.updatePassword(userId, oldPass, newPass)
        );

        assertEquals("User not found", ex.getMessage());
        verify(userRepository, never()).updatePasswordById(anyLong(), anyString());
    }

    @Test
    void updatePassword_updateFails_throwsException() throws Exception {
        Long userId = 1L;
        String oldPass = "oldpass";
        String newPass = "newpass";

        // Mock existing user
        when(userRepository.findById(userId)).thenReturn(Optional.of(sampleUser));
        when(passwordEncoder.matches(oldPass, sampleUser.getPassword())).thenReturn(true);
        when(passwordEncoder.encode(newPass)).thenReturn("newHashed");

        // Simulate DB update failure
        when(userRepository.updatePasswordById(userId, "newHashed")).thenReturn(0);

        Exception ex = assertThrows(Exception.class, () ->
                userService.updatePassword(userId, oldPass, newPass)
        );

        assertEquals("Failed to update password", ex.getMessage());
        verify(userRepository).updatePasswordById(userId, "newHashed");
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

    @Test
    void updateUserProfile_usernameNull_doesNotChange() {
        // Arrange
        User updatedUser = new User();
        updatedUser.setUsername(null);

        when(userRepository.findById(1L)).thenReturn(Optional.of(sampleUser));
        when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

        UserDTO dto = userService.updateUserProfile(1L, updatedUser);

        assertEquals("alice", dto.getUsername());
        verify(userRepository).save(any(User.class));
    }

    @Test
    void updateUserProfile_usernameEmpty_doesNotChange() {
        // Arrange
        User updatedUser = new User();
        updatedUser.setUsername("   ");

        when(userRepository.findById(1L)).thenReturn(Optional.of(sampleUser));
        when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

        UserDTO dto = userService.updateUserProfile(1L, updatedUser);

        assertEquals("alice", dto.getUsername());
        verify(userRepository).save(any(User.class));
    }

    @Test
    void updateUserProfile_emailNull_doesNotChange() {
        // Arrange
        User updatedUser = new User();
        updatedUser.setEmail(null); // branch should not run

        when(userRepository.findById(1L)).thenReturn(Optional.of(sampleUser));
        when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

        // Act
        UserDTO dto = userService.updateUserProfile(1L, updatedUser);

        // Assert
        assertEquals("alice@example.com", dto.getEmail()); // original email
        verify(userRepository).save(any(User.class));
    }

    @Test
    void updateUserProfile_emailEmpty_doesNotChange() {
        // Arrange
        User updatedUser = new User();
        updatedUser.setEmail("   "); // empty after trim, branch should not run

        when(userRepository.findById(1L)).thenReturn(Optional.of(sampleUser));
        when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

        // Act
        UserDTO dto = userService.updateUserProfile(1L, updatedUser);

        // Assert
        assertEquals("alice@example.com", dto.getEmail()); // original email
        verify(userRepository).save(any(User.class));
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
    class TestableUserService extends UserService {
        public TestableUserService(UserRepository repo, BCryptPasswordEncoder encoder) {
            super(repo, encoder);
        }

        public boolean testPasswordEncoderMatches(String raw, String encoded) {
            return super.passwordEncoderMatches(raw, encoded);
        }
    }
    @Test
    void passwordEncoderMatches_returnsTrue() {
        TestableUserService testService = new TestableUserService(userRepository, passwordEncoder);
        when(passwordEncoder.matches("rawPass", "encodedPass")).thenReturn(true);

        assertTrue(testService.testPasswordEncoderMatches("rawPass", "encodedPass"));
    }

    @Test
    void passwordEncoderMatches_returnsFalse() {
        TestableUserService testService = new TestableUserService(userRepository, passwordEncoder);
        when(passwordEncoder.matches("rawPass", "encodedPass")).thenReturn(false);

        boolean result = testService.testPasswordEncoderMatches("rawPass", "encodedPass");

        assertFalse(result);
        verify(passwordEncoder).matches("rawPass", "encodedPass");
    }

    @Test
    void getUserByEmail_found() {
        when(userRepository.findByEmail("alice@example.com")).thenReturn(Optional.of(sampleUser));

        Optional<User> result = userService.getUserByEmail("alice@example.com");

        assertTrue(result.isPresent());
        assertEquals(sampleUser, result.get());
    }

    @Test
    void getUserByEmail_notFound() {
        when(userRepository.findByEmail("unknown@example.com")).thenReturn(Optional.empty());

        Optional<User> result = userService.getUserByEmail("unknown@example.com");

        assertFalse(result.isPresent());
    }
    @Test
    void createAndParseToken_success() throws Exception {
        // Set the secret field in UserService via reflection
        Field secretField = UserService.class.getDeclaredField("secret");
        secretField.setAccessible(true);
        secretField.set(userService, "R+LaKo7si+FOH0kMMkkXkBCV6vRw6AVa4bkEcfx2Vrc=");

        // The email to encode
        String email = "Alice@Example.com";

        // Generate token
        String token = userService.createToken(email);

        assertNotNull(token);
        assertFalse(token.isEmpty());

        // Parse email back from token
        String parsedEmail = userService.parseEmail(token);

        assertEquals(email.toLowerCase(), parsedEmail);
    }
}