package com.baharmonfared.wallet.identity.internal.service;

import com.baharmonfared.wallet.identity.api.event.UserRegistered;
import com.baharmonfared.wallet.identity.internal.model.User;
import com.baharmonfared.wallet.identity.internal.repository.UserRepository;
import com.baharmonfared.wallet.shared.exception.DuplicateUserException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Locale;

@Service
@RequiredArgsConstructor
public class RegistrationService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final ApplicationEventPublisher applicationEventPublisher;

    @Transactional
    public Long register(String email, String phoneNumber, String password){
        String normalizeEmail = email.trim().toLowerCase(Locale.ROOT);
        String normalizePhoneNumber = phoneNumber.trim();

        if(userRepository.existsByEmail(normalizeEmail)){
            throw new DuplicateUserException("Email is already registered");
        }
        if (userRepository.existsByPhoneNumber(normalizePhoneNumber)){
            throw new DuplicateUserException("PhoneNumber is already registered");
        }

        User user= new User();

        user.setEmail(normalizeEmail);
        user.setPhoneNumber(normalizePhoneNumber);
        user.setPasswordHash(passwordEncoder.encode(password));

        User saveUser = userRepository.save(user);

        applicationEventPublisher.publishEvent(new UserRegistered(saveUser.getId()));

        return saveUser.getId();
    }
}
