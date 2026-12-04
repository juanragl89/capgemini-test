package com.capgemini.test.code.controllers;

import com.capgemini.test.code.dto.CreateUserResponse;
import com.capgemini.test.code.dto.UserRequest;
import com.capgemini.test.code.dto.UserResponse;
import com.capgemini.test.code.services.UserService;
import lombok.RequiredArgsConstructor;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
public class UserController {
    private final UserService userService;

    @GetMapping("/{id}")
    public UserResponse getUser(@PathVariable Long id) {
        return userService.getUserById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CreateUserResponse createUser(@Valid @RequestBody UserRequest request) {
        return userService.createUser(request);
    }
}
