package com.babysitter.platform.security;

import com.babysitter.platform.exception.ApiExceptions.ResourceNotFoundException;
import com.babysitter.platform.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AppUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(String username) {
        return userRepository.findByEmailIgnoreCase(username)
            .map(JwtUserPrincipal::new)
            .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }
}
