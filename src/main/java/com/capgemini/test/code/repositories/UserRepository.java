package com.capgemini.test.code.repositories;

import com.capgemini.test.code.entities.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);
    boolean existsByDni(String dni);
    boolean existsByPhone(String phone);

    Optional<User> findByIdAndRoom_Id(Long id, Long roomId);
}
