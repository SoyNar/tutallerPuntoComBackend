package com.tutallerPuntoCom.generation.Repositories;

import com.tutallerPuntoCom.generation.Models.User;
import com.tutallerPuntoCom.generation.Utils.Enums.Roles;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User,Long> {

    Optional<User> findUserByEmail(String email);
    boolean existsByEmail(String email);
    long countByRole(Roles role);
}
