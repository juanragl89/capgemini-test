package com.capgemini.test.code.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UserResponse {
    private Long id;
    private String name;
    private String email;
    private String dni;
    private String phone;
    private String role;
    private Long roomId;
}
