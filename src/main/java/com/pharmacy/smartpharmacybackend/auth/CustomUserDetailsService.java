//
//package com.pharmacy.smartpharmacybackend.auth;
//
//import java.util.Locale;
//
//import org.springframework.security.core.userdetails.UserDetails;
//import org.springframework.security.core.userdetails.UserDetailsService;
//import org.springframework.security.core.userdetails.UsernameNotFoundException;
//import org.springframework.stereotype.Service;
//
//@Service
//public class CustomUserDetailsService implements UserDetailsService {
//
//    private final UserRepository userRepository;
//
//    public CustomUserDetailsService(UserRepository userRepository) {
//        this.userRepository = userRepository;
//    }
//
//    @Override
//    public UserDetails loadUserByUsername(String email)
//            throws UsernameNotFoundException {
//
//        if (email == null || email.isBlank()) {
//            throw new UsernameNotFoundException(
//                    "Email address is required.");
//        }
//
//        String normalizedEmail =
//                email.trim().toLowerCase(Locale.ROOT);
//
//        User user = userRepository.findByEmail(normalizedEmail)
//                .orElseThrow(() -> new UsernameNotFoundException(
//                        "User not found with this email."));
//
//        if (user.getRole() == null || user.getRole().isBlank()) {
//            throw new UsernameNotFoundException(
//                    "User role is not configured.");
//        }
//
//        String role = user.getRole()
//                .trim()
//                .toUpperCase(Locale.ROOT);
//
//        if (role.startsWith("ROLE_")) {
//            role = role.substring(5);
//        }
//
//        if (!role.equals("ADMIN")
//                && !role.equals("PHARMACIST")
//                && !role.equals("STAFF")) {
//
//            throw new UsernameNotFoundException(
//                    "Invalid user role.");
//        }
//
//        return org.springframework.security.core.userdetails.User
//                .withUsername(user.getEmail())
//                .password(user.getPassword())
//                .roles(role)
//                .build();
//    }
//}
//

package com.pharmacy.smartpharmacybackend.auth;

import java.util.Locale;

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
    public UserDetails loadUserByUsername(String email)
            throws UsernameNotFoundException {

        if (email == null || email.isBlank()) {
            throw new UsernameNotFoundException(
                    "Email address is required.");
        }

        String normalizedEmail =
                email.trim().toLowerCase(Locale.ROOT);

        User user = userRepository.findByEmail(normalizedEmail)
                .orElseThrow(() -> new UsernameNotFoundException(
                        "User not found with this email."));

        if (user.getRole() == null || user.getRole().isBlank()) {
            throw new UsernameNotFoundException(
                    "User role is not configured.");
        }

        String role = user.getRole()
                .trim()
                .toUpperCase(Locale.ROOT);

        if (role.startsWith("ROLE_")) {
            role = role.substring(5);
        }

        if (!role.equals("ADMIN")
                && !role.equals("PHARMACIST")
                && !role.equals("STAFF")) {

            throw new UsernameNotFoundException(
                    "Invalid user role.");
        }

        return org.springframework.security.core.userdetails.User
                .withUsername(user.getEmail())
                .password(user.getPassword())
                .roles(role)
                .disabled(!user.isActive())
                .build();
    }
}
