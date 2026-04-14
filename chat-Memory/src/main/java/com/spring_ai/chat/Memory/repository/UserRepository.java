package com.spring_ai.chat.Memory.repository;

import com.spring_ai.chat.Memory.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User ,Long> {
    @Query("SELECT u FROM User u WHERE u.username = :username")
    Optional<User> findByUserName(@Param("username") String username);

    boolean existsByEmail(String email);

    long countByBlocked(boolean blocked);

    List<User> findByBlocked(boolean blocked);
}
