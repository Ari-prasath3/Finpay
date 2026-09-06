    package com.finpay.auth.service.impl;

    import com.finpay.auth.client.CustomerClient;
    import com.finpay.auth.dto.customer.CustomerResponse;
    import com.finpay.auth.dto.request.LoginRequest;
    import com.finpay.auth.dto.request.RegisterRequest;
    import com.finpay.auth.dto.response.LoginResponse;
    import com.finpay.auth.dto.response.RegisterResponse;
    import com.finpay.auth.entity.RefreshToken;
    import com.finpay.auth.entity.User;
    import com.finpay.auth.enums.Role;
    import com.finpay.auth.exception.InvalidCredentialsException;
    import com.finpay.auth.exception.UserNotFoundException;
    import com.finpay.auth.repository.UserRepository;
    import com.finpay.auth.security.JwtService;
    import com.finpay.auth.service.AuthService;
    import com.finpay.auth.service.RefreshTokenService;
    import com.finpay.auth.dto.request.RefreshTokenRequest;
    import com.finpay.auth.dto.response.RefreshTokenResponse;
    import org.springframework.security.authentication.AuthenticationManager;
    import org.springframework.security.authentication.BadCredentialsException;
    import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
    import org.springframework.security.crypto.password.PasswordEncoder;
    import org.springframework.stereotype.Service;

    import java.time.LocalDateTime;

    @Service
    public class AuthServiceImpl implements AuthService {

        private final UserRepository userRepository;
        private final PasswordEncoder passwordEncoder;
        private final CustomerClient customerClient;
        private final AuthenticationManager authenticationManager;
        private final JwtService jwtService;
        private final RefreshTokenService refreshTokenService;

        public AuthServiceImpl(
                UserRepository userRepository,
                PasswordEncoder passwordEncoder,
                CustomerClient customerClient,
                AuthenticationManager authenticationManager,
                JwtService jwtService,
                RefreshTokenService refreshTokenService) {

            this.userRepository = userRepository;
            this.passwordEncoder = passwordEncoder;
            this.customerClient = customerClient;
            this.authenticationManager = authenticationManager;
            this.jwtService = jwtService;
            this.refreshTokenService = refreshTokenService;
        }

        @Override
        public RegisterResponse register(RegisterRequest request) {

            CustomerResponse customer =
                    customerClient.getCustomerByCustomerId(request.getCustomerId());

            String encryptedPassword =
                    passwordEncoder.encode(request.getPassword());

            User user = User.builder()
                    .customerId(customer.getCustomerId())
                    .email(customer.getEmail())
                    .password(encryptedPassword)
                    .role(Role.USER)
                    .enabled(true)
                    .accountLocked(false)
                    .failedAttempts(0)
                    .createdAt(LocalDateTime.now())
                    .updatedAt(LocalDateTime.now())
                    .build();

            userRepository.save(user);

            return new RegisterResponse(
                    user.getCustomerId(),
                    user.getEmail(),
                    "User registered successfully."
            );
        }

        @Override
        public LoginResponse login(LoginRequest request) {
            try {

                System.out.println("=================================");
                System.out.println("LOGIN STARTED");
                System.out.println("Customer ID: " + request.getCustomerId());
                System.out.println("Password received: " +
                        (request.getPassword() != null));

                authenticationManager.authenticate(
                        new UsernamePasswordAuthenticationToken(
                                request.getCustomerId(),
                                request.getPassword()));

                System.out.println("AUTHENTICATION SUCCESS");
                System.out.println("=================================");

            } catch (BadCredentialsException ex) {

                System.out.println("AUTHENTICATION FAILED");
                System.out.println("Reason: " + ex.getMessage());

                throw new InvalidCredentialsException(
                        "Invalid Customer ID or Password");

            } catch (Exception ex) {

                System.out.println("UNEXPECTED LOGIN ERROR");
                ex.printStackTrace();

                throw ex;
            }

            User user = userRepository
                    .findByCustomerId(request.getCustomerId())
                    .orElseThrow(() ->
                            new UserNotFoundException("User not found"));

            String accessToken =
                    jwtService.generateAccessToken(
                            user.getCustomerId(),
                            user.getRole().name());

            RefreshToken refreshToken =
                    refreshTokenService.createRefreshToken(
                            user.getCustomerId());

            return new LoginResponse(
                    user.getCustomerId(),
                    accessToken,
                    refreshToken.getToken(),
                    "Bearer"
            );
        }
        @Override
        public RefreshTokenResponse refreshToken(
                RefreshTokenRequest request) {

            RefreshToken refreshToken =
                    refreshTokenService.verifyRefreshToken(
                            request.getRefreshToken());

            User user = userRepository
                    .findByCustomerId(refreshToken.getCustomerId())
                    .orElseThrow(() ->
                            new UserNotFoundException("User not found"));

            String accessToken =
                    jwtService.generateAccessToken(
                            user.getCustomerId(),
                            user.getRole().name());

            return new RefreshTokenResponse(
                    accessToken,
                    "Bearer"
            );
        }

    }
