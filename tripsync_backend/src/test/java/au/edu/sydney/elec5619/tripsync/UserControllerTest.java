package au.edu.sydney.elec5619.tripsync;

import static org.mockito.Mockito.*;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import au.edu.sydney.elec5619.tripsync.controller.UserController;
import au.edu.sydney.elec5619.tripsync.DTO.UserDTO;
import au.edu.sydney.elec5619.tripsync.model.User;
import au.edu.sydney.elec5619.tripsync.service.UserService;
import org.springframework.web.server.ResponseStatusException;

@ExtendWith(MockitoExtension.class)
public class UserControllerTest {

    @Mock
    private UserService userService;

    @InjectMocks
    private UserController userController;

    private static UserDTO userDTO(long id, String email, String username) {
        return new UserDTO(id, email, username, "pic");
    }

    // ======== GET ALL USERS ========
    @Test
    void getAllUsers_returnsList() {
        when(userService.getAllUsers()).thenReturn(List.of(userDTO(1L, "a@test.com", "alice")));

        var result = userController.getAllUsers();

        assertThat(result).hasSize(1);
        verify(userService).getAllUsers();
    }

    // ======== GET USER BY ID ========
    @Test
    void getUserById_success() throws Exception {
        UserDTO dto = userDTO(1L, "a@test.com", "alice");
        when(userService.getUserDTOById(1L)).thenReturn(dto);

        ResponseEntity<?> response = userController.getUserById(1L);
        assertThat(response.getStatusCodeValue()).isEqualTo(200);
        assertThat(response.getBody()).isEqualTo(dto);
    }

    @Test
    void getUserById_notFound() throws Exception {
        when(userService.getUserDTOById(1L)).thenThrow(new Exception("Not found"));

        ResponseEntity<?> response = userController.getUserById(1L);
        assertThat(response.getStatusCodeValue()).isEqualTo(404);
        assertThat(((Map<?, ?>)response.getBody()).get("error")).isEqualTo("Not found");
    }

    // ======== CREATE USER ========
    @Test
    void createUser_success() throws Exception {
        User u = new User();
        UserDTO dto = userDTO(1L, "a@test.com", "alice");
        when(userService.createUser(u)).thenReturn(dto);

        ResponseEntity<?> response = userController.createUser(u);
        assertThat(response.getStatusCodeValue()).isEqualTo(201);
        assertThat(response.getBody()).isEqualTo(dto);
    }

    // ======== UPDATE USERNAME ========
    @Test
    void updateUsername_success() throws Exception {
        UserDTO dto = userDTO(1L, "a@test.com", "newname");
        when(userService.updateUsername(1L, "newname")).thenReturn(dto);

        ResponseEntity<?> resp = userController.updateUsername(1L, Map.of("username", "newname"));
        assertThat(resp.getStatusCodeValue()).isEqualTo(200);
        assertThat(((UserDTO)resp.getBody()).getUsername()).isEqualTo("newname");
    }

    // ======== UPDATE EMAIL ========
    @Test
    void updateEmail_success() throws Exception {
        UserDTO dto = userDTO(1L, "new@test.com", "alice");
        when(userService.updateEmail(1L, "new@test.com")).thenReturn(dto);

        ResponseEntity<?> resp = userController.updateEmail(1L, Map.of("email", "new@test.com"));
        assertThat(resp.getStatusCodeValue()).isEqualTo(200);
        assertThat(((UserDTO)resp.getBody()).getEmail()).isEqualTo("new@test.com");
    }

    // ======== UPDATE PROFILE PICTURE ========
    @Test
    void updateProfilePicture_success() throws Exception {
        UserDTO dto = userDTO(1L, "a@test.com", "alice");
        when(userService.updateProfilePicture(1L, "pic")).thenReturn(dto);

        ResponseEntity<?> resp = userController.updateProfilePicture(1L, Map.of("profilePicture", "pic"));
        assertThat(resp.getStatusCodeValue()).isEqualTo(200);
        assertThat(((UserDTO)resp.getBody()).getProfilePicture()).isEqualTo("pic");
    }

    // ======== UPDATE PASSWORD ========
    @Test
    void updatePassword_success() throws Exception {
        doNothing().when(userService).updatePassword(1L, "old", "new");

        ResponseEntity<?> resp = userController.updatePassword(1L, Map.of("oldPassword", "old", "newPassword", "new"));
        assertThat(resp.getStatusCodeValue()).isEqualTo(200);
        assertThat(((Map<?, ?>)resp.getBody()).get("message")).isEqualTo("Password updated successfully");
    }

    // ======== FORGOT PASSWORD ========
    @Test
    void forgot_withExistingEmail_printsResetLink() throws Exception {
        String email = "test@example.com";
        User user = new User();
        user.setEmail(email);

        when(userService.getUserByEmail(email)).thenReturn(Optional.of(user));
        when(userService.createToken(email)).thenReturn("token123");

        ResponseEntity<Void> response = userController.forgot(Map.of("email", email));

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        verify(userService).getUserByEmail(email);
        verify(userService).createToken(email);
    }

    @Test
    void forgot_withNonExistingEmail_doesNothing() {
        String email = "missing@example.com";
        when(userService.getUserByEmail(email)).thenReturn(Optional.empty());

        ResponseEntity<Void> response = userController.forgot(Map.of("email", email));

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        verify(userService).getUserByEmail(email);
        verify(userService, never()).createToken(any());
    }

    // ======== RESET PASSWORD ========
    @Test
    void resetPassword_success() throws Exception {
        String token = "token123";
        String newPassword = "newpass";

        doNothing().when(userService).resetPassword(token, newPassword);

        ResponseEntity<Void> response = userController.reset(Map.of(
                "token", token,
                "newPassword", newPassword
        ));

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);
        verify(userService).resetPassword(token, newPassword);
    }

    @Test
    void resetPassword_invalidPayload_throwsException() {
        // token missing
        Map<String,String> payload = Map.of("newPassword", "abc");

        try {
            userController.reset(payload);
        } catch (ResponseStatusException e) {
            assertThat(e.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
            assertThat(e.getReason()).isEqualTo("Invalid payload");
        }

        // newPassword missing
        payload = Map.of("token", "token123");

        try {
            userController.reset(payload);
        } catch (ResponseStatusException e) {
            assertThat(e.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
            assertThat(e.getReason()).isEqualTo("Invalid payload");
        }
    }

    @Test
    void updateUsername_serviceThrows_returnsBadRequest() throws Exception {
        when(userService.updateUsername(1L, "badname")).thenThrow(new Exception("Username error"));

        ResponseEntity<?> resp = userController.updateUsername(1L, Map.of("username", "badname"));

        assertThat(resp.getStatusCodeValue()).isEqualTo(400);
        assertThat(((Map<?, ?>) resp.getBody()).get("error")).isEqualTo("Username error");
    }

    @Test
    void updateEmail_serviceThrows_returnsBadRequest() throws Exception {
        when(userService.updateEmail(1L, "bademail@test.com")).thenThrow(new Exception("Email error"));

        ResponseEntity<?> resp = userController.updateEmail(1L, Map.of("email", "bademail@test.com"));

        assertThat(resp.getStatusCodeValue()).isEqualTo(400);
        assertThat(((Map<?, ?>) resp.getBody()).get("error")).isEqualTo("Email error");
    }

    @Test
    void updateProfilePicture_serviceThrows_returnsBadRequest() throws Exception {
        when(userService.updateProfilePicture(1L, "badpic")).thenThrow(new Exception("Profile picture error"));

        ResponseEntity<?> resp = userController.updateProfilePicture(1L, Map.of("profilePicture", "badpic"));

        assertThat(resp.getStatusCodeValue()).isEqualTo(400);
        assertThat(((Map<?, ?>) resp.getBody()).get("error")).isEqualTo("Profile picture error");
    }

    @Test
    void updatePassword_serviceThrows_returnsBadRequest() throws Exception {
        doThrow(new Exception("Password error")).when(userService).updatePassword(1L, "old", "new");

        ResponseEntity<?> resp = userController.updatePassword(1L, Map.of("oldPassword", "old", "newPassword", "new"));

        assertThat(resp.getStatusCodeValue()).isEqualTo(400);
        assertThat(((Map<?, ?>) resp.getBody()).get("error")).isEqualTo("Password error");
    }

    @Test
    void getUserById_serviceThrows_returnsNotFound() throws Exception {
        when(userService.getUserDTOById(1L)).thenThrow(new Exception("Not found"));

        ResponseEntity<?> resp = userController.getUserById(1L);

        assertThat(resp.getStatusCodeValue()).isEqualTo(404);
        assertThat(((Map<?, ?>) resp.getBody()).get("error")).isEqualTo("Not found");
    }
}