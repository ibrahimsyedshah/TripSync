package au.edu.sydney.elec5619.tripsync;

import static org.mockito.Mockito.*;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;

import au.edu.sydney.elec5619.tripsync.controller.UserController;
import au.edu.sydney.elec5619.tripsync.DTO.UserDTO;
import au.edu.sydney.elec5619.tripsync.model.User;
import au.edu.sydney.elec5619.tripsync.service.UserService;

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
}