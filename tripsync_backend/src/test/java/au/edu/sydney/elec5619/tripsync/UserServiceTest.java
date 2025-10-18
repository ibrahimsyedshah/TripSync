package au.edu.sydney.elec5619.tripsync;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

import java.util.List;
import java.util.Optional;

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

    @InjectMocks
    private UserService userService;

    @Mock
    private BCryptPasswordEncoder passwordEncoder;

    private static User user(long id, String email, String username, String password) {
        User u = new User();
        u.setUserId(id);
        u.setEmail(email);
        u.setUsername(username);
        u.setPassword(password);
        return u;
    }

    // ======== CREATE USER ========
    @Test
    void createUser_savesUserAndReturnsDto() {
        User u = user(1L, "alice@test.com", "alice", "password");
        when(userRepository.save(u)).thenReturn(u);

        UserDTO dto = userService.createUser(u);

        assertThat(dto.getUserId()).isEqualTo(1L);
        assertThat(dto.getEmail()).isEqualTo("alice@test.com");
        assertThat(dto.getUsername()).isEqualTo("alice");

        verify(userRepository).save(u);
        verifyNoMoreInteractions(userRepository);
    }

    // ======== SIGNUP ========
    @Test
    void signup_success_createsUser() throws Exception {
        SignupRequest req = new SignupRequest();
        req.setEmail("bob@test.com");
        req.setPassword("pass123");
        req.setUsername("bob");

        when(userRepository.findByEmail("bob@test.com")).thenReturn(Optional.empty());
        when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

        User u = userService.signup(req);

        assertThat(u.getEmail()).isEqualTo("bob@test.com");
        assertThat(u.getUsername()).isEqualTo("bob");

        verify(userRepository).findByEmail("bob@test.com");
        verify(userRepository).save(any(User.class));
    }

    @Test
    void signup_duplicateEmail_throwsException() {
        SignupRequest req = new SignupRequest();
        req.setEmail("alice@test.com");
        req.setPassword("pass123");

        when(userRepository.findByEmail("alice@test.com")).thenReturn(Optional.of(user(1L, "alice@test.com", "alice", "pw")));

        assertThrows(Exception.class, () -> userService.signup(req));
        verify(userRepository).findByEmail("alice@test.com");
        verify(userRepository, never()).save(any());
    }

    // ======== SIGNIN ========
    @Test
    void signin_success_returnsUser() throws Exception {
        SigninRequest req = new SigninRequest();
        req.setEmail("alice@test.com");
        req.setPassword("pw");

        User u = user(1L, "alice@test.com", "alice", "$2a$10$hashed"); // mock hashed

        when(userRepository.findByEmail("alice@test.com")).thenReturn(Optional.of(u));
        // Replace password encoder for matches
        BCryptPasswordEncoder encoder = mock(BCryptPasswordEncoder.class);
        when(encoder.matches("pw", "$2a$10$hashed")).thenReturn(true);
        userService = spy(userService);
        doReturn(encoder).when(userService).passwordEncoder;

        User out = userService.signin(req);
        assertThat(out.getEmail()).isEqualTo("alice@test.com");
    }

    @Test
    void signin_invalidEmail_throws() {
        SigninRequest req = new SigninRequest();
        req.setEmail("notfound@test.com");
        req.setPassword("pw");

        when(userRepository.findByEmail("notfound@test.com")).thenReturn(Optional.empty());

        assertThrows(Exception.class, () -> userService.signin(req));
    }

    // ======== UPDATE USERNAME ========
    @Test
    void updateUsername_success() throws Exception {
        long id = 1L;
        when(userRepository.updateUsernameById(id, "newname")).thenReturn(1);
        User u = user(id, "alice@test.com", "newname", "pw");
        when(userRepository.findById(id)).thenReturn(Optional.of(u));

        UserDTO dto = userService.updateUsername(id, "newname");

        assertThat(dto.getUsername()).isEqualTo("newname");
    }

    @Test
    void updateUsername_empty_throws() {
        assertThrows(Exception.class, () -> userService.updateUsername(1L, ""));
    }

    @Test
    void updateUsername_userNotFound_throws() {
        when(userRepository.updateUsernameById(1L, "new")).thenReturn(0);
        assertThrows(Exception.class, () -> userService.updateUsername(1L, "new"));
    }

    // ======== UPDATE EMAIL ========
    @Test
    void updateEmail_success() throws Exception {
        long id = 1L;
        when(userRepository.updateEmailById(id, "new@test.com")).thenReturn(1);
        User u = user(id, "new@test.com", "alice", "pw");
        when(userRepository.findById(id)).thenReturn(Optional.of(u));

        UserDTO dto = userService.updateEmail(id, "new@test.com");
        assertThat(dto.getEmail()).isEqualTo("new@test.com");
    }

    @Test
    void updateEmail_invalid_throws() {
        assertThrows(Exception.class, () -> userService.updateEmail(1L, "invalid"));
    }

    @Test
    void updateEmail_duplicate_throws() {
        long id = 1L;
        User existing = user(2L, "dup@test.com", "other", "pw");
        when(userRepository.findByEmail("dup@test.com")).thenReturn(Optional.of(existing));

        assertThrows(Exception.class, () -> userService.updateEmail(id, "dup@test.com"));
    }

    // ======== UPDATE PROFILE PICTURE ========
    @Test
    void updateProfilePicture_success() throws Exception {
        long id = 1L;
        when(userRepository.updateProfilePictureById(id, "url")).thenReturn(1);
        User u = user(id, "a@test.com", "alice", "pw");
        when(userRepository.findById(id)).thenReturn(Optional.of(u));

        UserDTO dto = userService.updateProfilePicture(id, "url");
        assertThat(dto.getProfilePicture()).isEqualTo("url");
    }

    @Test
    void updateProfilePicture_empty_throws() {
        assertThrows(Exception.class, () -> userService.updateProfilePicture(1L, ""));
    }

    // ======== GET USER DTO ========
    @Test
    void getUserDTOById_success() throws Exception {
        User u = user(1L, "a@test.com", "alice", "pw");
        when(userRepository.findById(1L)).thenReturn(Optional.of(u));

        UserDTO dto = userService.getUserDTOById(1L);
        assertThat(dto.getUsername()).isEqualTo("alice");
    }

    @Test
    void getUserDTOById_notFound_throws() {
        when(userRepository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(Exception.class, () -> userService.getUserDTOById(1L));
    }
}
