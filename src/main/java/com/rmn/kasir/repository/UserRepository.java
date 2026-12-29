package com.rmn.kasir.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.rmn.kasir.model.AppUser;

// Query tabel users.
public interface UserRepository extends JpaRepository<AppUser, Long> {

    Optional<AppUser> findByUsername(String username);

    boolean existsByUsername(String username);
}
