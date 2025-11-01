package au.edu.sydney.elec5619.tripsync;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.any;

import java.util.Map;

import au.edu.sydney.elec5619.tripsync.controller.AuthController;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import au.edu.sydney.elec5619.tripsync.DTO.SigninRequest;
import au.edu.sydney.elec5619.tripsync.DTO.SignupRequest;
import au.edu.sydney.elec5619.tripsync.DTO.UserDTO;
import au.edu.sydney.elec5619.tripsync.model.User;
import au.edu.sydney.elec5619.tripsync.service.UserService;

@ExtendWith(MockitoExtension.class)
class AuthControllerTest {

    @Mock
    private UserService userService;

    @InjectMocks
    private AuthController authController;

    @Test
    void signup_success_returnsUserDTO() throws Exception {
        SignupRequest request = new SignupRequest();
        request.setEmail("test@example.com");
        request.setUsername("tester");
        request.setPassword("password");

        User mockUser = new User();
        mockUser.setUserId(1L);
        mockUser.setEmail(request.getEmail());
        mockUser.setUsername(request.getUsername());
        mockUser.setProfilePicture("profile.jpg");

        when(userService.signup(any(SignupRequest.class))).thenReturn(mockUser);

        ResponseEntity<?> response = authController.signup(request);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isInstanceOf(UserDTO.class);
        UserDTO dto = (UserDTO) response.getBody();
        assertThat(dto.getUserId()).isEqualTo(1L);
        assertThat(dto.getEmail()).isEqualTo("test@example.com");
        assertThat(dto.getUsername()).isEqualTo("tester");
        assertThat(dto.getProfilePicture()).isEqualTo("profile.jpg");
    }

    @Test
    void signup_failure_returnsBadRequest() throws Exception {
        SignupRequest request = new SignupRequest();
        request.setEmail("fail@example.com");

        when(userService.signup(any(SignupRequest.class))).thenThrow(new Exception("Signup failed"));

        ResponseEntity<?> response = authController.signup(request);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody()).isInstanceOf(Map.class);
        assertThat(((Map<?, ?>)response.getBody()).get("message")).isEqualTo("Signup failed");
    }

    @Test
    void signin_success_returnsUserDTO() throws Exception {
        SigninRequest request = new SigninRequest();
        request.setEmail("login@example.com");
        request.setPassword("password");

        User mockUser = new User();
        mockUser.setUserId(2L);
        mockUser.setEmail(request.getEmail());
        mockUser.setUsername("loginUser");
        mockUser.setProfilePicture("avatar.jpg");

        when(userService.signin(any(SigninRequest.class))).thenReturn(mockUser);

        ResponseEntity<?> response = authController.signin(request);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isInstanceOf(UserDTO.class);
        UserDTO dto = (UserDTO) response.getBody();
        assertThat(dto.getUserId()).isEqualTo(2L);
        assertThat(dto.getEmail()).isEqualTo("login@example.com");
        assertThat(dto.getUsername()).isEqualTo("loginUser");
        assertThat(dto.getProfilePicture()).isEqualTo("avatar.jpg");
    }

    @Test
    void signin_failure_returnsUnauthorized() throws Exception {
        SigninRequest request = new SigninRequest();
        request.setEmail("wrong@example.com");
        request.setPassword("badpassword");

        when(userService.signin(any(SigninRequest.class))).thenThrow(new Exception("Invalid credentials"));

        ResponseEntity<?> response = authController.signin(request);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
        assertThat(response.getBody()).isInstanceOf(Map.class);
        assertThat(((Map<?, ?>)response.getBody()).get("message")).isEqualTo("Invalid credentials");
    }
}
