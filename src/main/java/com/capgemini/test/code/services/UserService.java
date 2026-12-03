package com.capgemini.test.code.services;

import com.capgemini.test.code.clients.DniClient;
import com.capgemini.test.code.dto.UserResponse;
import com.capgemini.test.code.entities.User;
import com.capgemini.test.code.repositories.RoomRepository;
import com.capgemini.test.code.repositories.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final RoomRepository roomRepository;
    private final DniClient dniClient;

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
}
