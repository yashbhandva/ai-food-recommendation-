package com.spring_ai.chat.Memory.repository;

import com.spring_ai.chat.Memory.entity.UserProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ProfileRepository extends JpaRepository<UserProfile,Long> {
    Optional<UserProfile> findByUserUsername(String username);
}
