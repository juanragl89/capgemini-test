package com.capgemini.test.code.services;

import com.capgemini.test.code.clients.CheckDniRequest;
import com.capgemini.test.code.clients.CheckDniResponse;
import com.capgemini.test.code.clients.DniClient;
import com.capgemini.test.code.clients.NotificationClient;
import com.capgemini.test.code.dto.*;
import com.capgemini.test.code.entities.Room;
import com.capgemini.test.code.entities.User;
import com.capgemini.test.code.repositories.RoomRepository;
import com.capgemini.test.code.repositories.UserRepository;
import feign.FeignException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final RoomRepository roomRepository;
    private final DniClient dniClient;
    private final NotificationClient notificationClient;

    @Transactional(readOnly = true)
    public UserResponse getUserById(Long id) {
        User user =  userRepository.findByIdAndRoom_Id(id, 1L).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        UserResponse response = new UserResponse();
        response.setId(user.getId());
        response.setName(user.getName());
        response.setEmail(user.getEmail());
        response.setDni(user.getDni());
        response.setPhone(user.getPhone());
        response.setRole(user.getRole());
        response.setRoomId(user.getRoom().getId());
        return response;
    }

    @Transactional
    public CreateUserResponse createUser(UserRequest request) {
        String name = request.getName();
        String phone = request.getPhone();
        String role = request.getRol();
        String email = request.getEmail();
        String dni = request.getDni();
        boolean emailExist = userRepository.existsByEmail(email);
        if (emailExist) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "error validation email already exist");
        }
        boolean dniExist = userRepository.existsByDni(dni);
        if (dniExist) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "error validation dni already exist");
        }
        boolean phoneExist = userRepository.existsByPhone(phone);
        if (phoneExist) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "error validation phone already exist");
        }
        CheckDniRequest dniRequest = new CheckDniRequest(dni);
        try {
            dniClient.check(dniRequest);
        } catch (FeignException.Conflict e) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "error validation dni");
        }

        Room room = roomRepository.findById(1L).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));

        User user = new User();
        user.setName(name);
        user.setDni(dni);
        user.setEmail(email);
        user.setPhone(phone);
        user.setRoom(room);
        user.setRole(role);

        User savedUser = userRepository.save(user);

        if ("admin".equals(role)) {
            notificationClient.sendEmail(new EmailRequest(email, "usuario guardado"));
        } else if ("superadmin".equals(role)) {
            notificationClient.sendSms(new SmsRequest(phone, "usuario guardado"));
        }

        CreateUserResponse response = new CreateUserResponse();
        response.setId(savedUser.getId());

        return response;
    }
}
