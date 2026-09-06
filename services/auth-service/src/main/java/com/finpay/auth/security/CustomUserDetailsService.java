package com.finpay.auth.security;

import com.finpay.auth.entity.User;
import com.finpay.auth.repository.UserRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    public CustomUserDetailsService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String customerId)
            throws UsernameNotFoundException {

        User user = userRepository.findByCustomerId(customerId)
                .orElseThrow(() ->
                        new UsernameNotFoundException(
                                "Customer not found : " + customerId));

        return new CustomUserDetails(user);
    }
}