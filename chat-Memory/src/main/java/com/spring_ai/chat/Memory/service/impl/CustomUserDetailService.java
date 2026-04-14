package com.spring_ai.chat.Memory.service.impl;

import com.spring_ai.chat.Memory.entity.User;
import com.spring_ai.chat.Memory.exception.ResourceNotFoundException;
import com.spring_ai.chat.Memory.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CustomUserDetailService implements UserDetailsService {

    private final UserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User user = userRepository.findByUserName(username)
                .orElseThrow(() -> new UsernameNotFoundException("user "+username+" was not found!"));

        if (user.isBlocked()) {
            throw new UsernameNotFoundException("User account is blocked: " + username);
        }

        return new CustomUserDetail(user);
    }
}
