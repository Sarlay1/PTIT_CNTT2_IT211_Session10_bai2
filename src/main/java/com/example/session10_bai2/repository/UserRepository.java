package com.example.session10_bai2.repository;

import com.example.session10_bai2.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository
        extends JpaRepository<User, Long> {
}