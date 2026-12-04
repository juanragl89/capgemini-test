package com.capgemini.test.code.services;

import com.capgemini.test.code.clients.DniClient;
import com.capgemini.test.code.clients.NotificationClient;
import com.capgemini.test.code.dto.CreateUserResponse;
import com.capgemini.test.code.dto.EmailRequest;
import com.capgemini.test.code.dto.UserRequest;
import com.capgemini.test.code.dto.UserResponse;
import com.capgemini.test.code.entities.Room;
import com.capgemini.test.code.entities.User;
import com.capgemini.test.code.repositories.RoomRepository;
import com.capgemini.test.code.repositories.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class UserServiceTest {
    @Mock
    private UserRepository userRepository;

    @Mock
    private RoomRepository roomRepository;

    @Mock
    private DniClient dniClient;

    @Mock
    private NotificationClient notificationClient;

    @InjectMocks
    private UserService userService;



    @Test
    void getUserById_shouldReturnUser() {
        Room room = new Room();
        room.setId(1L);

        User user = new User();
        user.setId(1L);
        user.setName("Juan");
        user.setEmail("juan@email.com");
        user.setDni("12345678A");
        user.setPhone("600123456");
        user.setRole("admin");
        user.setRoom(room);

        when(userRepository.findByIdAndRoom_Id(1L, 1L)).thenReturn(Optional.of(user));

        UserResponse response = userService.getUserById(1L);

        assertEquals(1L, response.getId());
        assertEquals("Juan", response.getName());
        assertEquals("juan@email.com", response.getEmail());
        assertEquals(1L, response.getRoomId());
    }

    @Test
    void getUserById_shouldThrowNotFoundWhenUserDoesNotExist() {
        when(userRepository.findByIdAndRoom_Id(99L, 1L)).thenReturn(Optional.empty());

        assertThrows(
                ResponseStatusException.class,
                () -> userService.getUserById(99L)
        );
    }

    @Test
    void createUser_shouldThrowConflictWhenEmailAlreadyExists() {
        var request = new com.capgemini.test.code.dto.UserRequest();
        request.setName("Pedro");
        request.setEmail("pedro@email.com");
        request.setDni("12345678A");
        request.setPhone("600123456");
        request.setRol("admin");

        when(userRepository.existsByEmail("pedro@email.com")).thenReturn(true);

        assertThrows(
                ResponseStatusException.class,
                () -> userService.createUser(request)
        );

        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void createUser_shouldSaveUserAndSendEmailWhenAdmin() {
        UserRequest request = new UserRequest();
        request.setName("Pedro");
        request.setEmail("pedro@email.com");
        request.setDni("12345678A");
        request.setPhone("600123456");
        request.setRol("admin");

        Room room = new Room();
        room.setId(1L);

        when(userRepository.existsByEmail(request.getEmail())).thenReturn(false);
        when(userRepository.existsByDni(request.getDni())).thenReturn(false);
        when(userRepository.existsByPhone(request.getPhone())).thenReturn(false);

        when(roomRepository.findById(1L)).thenReturn(Optional.of(room));

        when(userRepository.save(any(User.class))).thenAnswer(invocation -> {
            User user = invocation.getArgument(0);
            user.setId(10L);
            return user;
        });

        CreateUserResponse response = userService.createUser(request);

        assertEquals(10L, response.getId());

        verify(userRepository).save(any(User.class));
        verify(notificationClient).sendEmail(any(EmailRequest.class));
    }

}
