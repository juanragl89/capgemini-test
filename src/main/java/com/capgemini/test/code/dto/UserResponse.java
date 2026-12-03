package com.capgemini.test.code.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UserResponse {
    Long id;
    String name;
    String email;
    String dni;
    String phone;
    String role;
    Long roomId;
}
