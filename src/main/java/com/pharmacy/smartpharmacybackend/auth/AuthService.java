//
//package com.pharmacy.smartpharmacybackend.auth;
//
//import java.util.Locale;
//
//import org.springframework.security.crypto.password.PasswordEncoder;
//import org.springframework.stereotype.Service;
//import org.springframework.transaction.annotation.Transactional;
//
//@Service
//public class AuthService {
//
//    private final UserRepository userRepository;
//    private final PasswordEncoder passwordEncoder;
//
//    public AuthService(
//            UserRepository userRepository,
//            PasswordEncoder passwordEncoder) {
//
//        this.userRepository = userRepository;
//        this.passwordEncoder = passwordEncoder;
//    }
//
//    // Public user registration
//    @Transactional
//    public User signUp(String fullName, String email, String password) {
//
//        validateUserDetails(fullName, email, password);
//
//        String normalizedEmail = email.trim().toLowerCase(Locale.ROOT);
//
//        if (userRepository.existsByEmail(normalizedEmail)) {
//            throw new IllegalArgumentException(
//                    "This email is already registered.");
//        }
//
//        User user = new User(
//                fullName.trim(),
//                normalizedEmail,
//                passwordEncoder.encode(password),
//                "STAFF"
//        );
//
//        return userRepository.save(user);
//    }
//
//    // Admin creates Pharmacist or Staff accounts
//    @Transactional
//    public User createEmployee(
//            String fullName,
//            String email,
//            String password,
//            String role,
//            String adminEmail) {
//
//        if (adminEmail == null || adminEmail.isBlank()) {
//            throw new IllegalArgumentException(
//                    "Admin authentication is required.");
//        }
//
//        User admin = userRepository.findByEmail(
//                adminEmail.trim().toLowerCase(Locale.ROOT)
//        ).orElseThrow(() -> new IllegalArgumentException(
//                "Admin account not found."));
//
//        if (!"ADMIN".equalsIgnoreCase(admin.getRole())) {
//            throw new IllegalArgumentException(
//                    "Only Admin can create employee accounts.");
//        }
//
//        validateUserDetails(fullName, email, password);
//
//        String normalizedEmail = email.trim().toLowerCase(Locale.ROOT);
//
//        if (userRepository.existsByEmail(normalizedEmail)) {
//            throw new IllegalArgumentException(
//                    "This email is already registered.");
//        }
//
//        String normalizedRole = role == null
//                ? ""
//                : role.trim().toUpperCase(Locale.ROOT);
//
//        if (!normalizedRole.equals("PHARMACIST")
//                && !normalizedRole.equals("STAFF")) {
//            throw new IllegalArgumentException(
//                    "Only PHARMACIST or STAFF roles are allowed.");
//        }
//
//        User user = new User(
//                fullName.trim(),
//                normalizedEmail,
//                passwordEncoder.encode(password),
//                normalizedRole
//        );
//
//        return userRepository.save(user);
//    }
//
//    // User login
////    @Transactional(readOnly = true)
////    public User signIn(String email, String password) {
////
////        if (email == null || email.isBlank()
////                || password == null || password.isBlank()) {
////            throw new IllegalArgumentException(
////                    "Email and password are required.");
////        }
////
////        String normalizedEmail = email.trim().toLowerCase(Locale.ROOT);
////
////        User user = userRepository.findByEmail(normalizedEmail)
////                .orElseThrow(() -> new IllegalArgumentException(
////                        "Invalid email or password."));
////
////        if (!passwordEncoder.matches(password, user.getPassword())) {
////            throw new IllegalArgumentException(
////                    "Invalid email or password.");
////        }
////
////        return user;
////    }
//
//@Transactional(readOnly = true)
//public User signIn(String email, String password) {
//
//    if (email == null || email.isBlank()
//            || password == null || password.isBlank()) {
//
//        throw new IllegalArgumentException(
//                "Email and password are required.");
//    }
//
//    String normalizedEmail =
//            email.trim().toLowerCase(Locale.ROOT);
//
//    User user = userRepository.findByEmail(normalizedEmail)
//            .orElseThrow(() -> new IllegalArgumentException(
//                    "Invalid email or password."));
//
//    if (!user.isActive()) {
//        throw new IllegalArgumentException(
//                "Your account is inactive. Please contact Admin.");
//    }
//
//    if (!passwordEncoder.matches(password, user.getPassword())) {
//        throw new IllegalArgumentException(
//                "Invalid email or password.");
//    }
//
//    return user;
//}
//
//    
//
//    private void validateUserDetails(
//            String fullName,
//            String email,
//            String password) {
//
//        if (fullName == null || fullName.isBlank()) {
//            throw new IllegalArgumentException(
//                    "Full name is required.");
//        }
//
//        if (email == null || email.isBlank()
//                || !email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")) {
//            throw new IllegalArgumentException(
//                    "Enter a valid email address.");
//        }
//
//        if (password == null || password.length() < 8) {
//            throw new IllegalArgumentException(
//                    "Password must contain at least 8 characters.");
//        }
//    }
//}
//

package com.pharmacy.smartpharmacybackend.auth;

import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder) {

        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // Public user registration
    @Transactional
    public User signUp(
            String fullName,
            String email,
            String password) {

        validateUserDetails(fullName, email, password);

        String normalizedEmail =
                email.trim().toLowerCase(Locale.ROOT);

        if (userRepository.existsByEmail(normalizedEmail)) {
            throw new IllegalArgumentException(
                    "This email is already registered.");
        }

        User user = new User(
                fullName.trim(),
                normalizedEmail,
                passwordEncoder.encode(password),
                "STAFF"
        );

        return userRepository.save(user);
    }

    // Admin creates Pharmacist or Staff accounts
    @Transactional
    public User createEmployee(
            String fullName,
            String email,
            String password,
            String role,
            String authenticatedAdminEmail) {

        requireAdmin(authenticatedAdminEmail);

        validateUserDetails(fullName, email, password);

        String normalizedEmail =
                email.trim().toLowerCase(Locale.ROOT);

        if (userRepository.existsByEmail(normalizedEmail)) {
            throw new IllegalArgumentException(
                    "This email is already registered.");
        }

        String normalizedRole = role == null
                ? ""
                : role.trim().toUpperCase(Locale.ROOT);

        if (!normalizedRole.equals("PHARMACIST")
                && !normalizedRole.equals("STAFF")) {

            throw new IllegalArgumentException(
                    "Only PHARMACIST or STAFF roles are allowed.");
        }

        User user = new User(
                fullName.trim(),
                normalizedEmail,
                passwordEncoder.encode(password),
                normalizedRole
        );

        return userRepository.save(user);
    }

    // User login
    @Transactional(readOnly = true)
    public User signIn(String email, String password) {

        if (email == null || email.isBlank()
                || password == null || password.isBlank()) {

            throw new IllegalArgumentException(
                    "Email and password are required.");
        }

        String normalizedEmail =
                email.trim().toLowerCase(Locale.ROOT);

        User user = userRepository.findByEmail(normalizedEmail)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Invalid email or password."));

        if (!user.isActive()) {
            throw new IllegalArgumentException(
                    "Your account is inactive. Please contact Admin.");
        }

        if (!passwordEncoder.matches(password, user.getPassword())) {
            throw new IllegalArgumentException(
                    "Invalid email or password.");
        }

        return user;
    }

    // Admin gets all users
    @Transactional(readOnly = true)
    public List<UserResponse> getAllUsers(String adminEmail) {

        requireAdmin(adminEmail);

        return userRepository.findAll()
                .stream()
                .map(UserResponse::new)
                .collect(Collectors.toList());
    }

    // Admin updates employee role
    @Transactional
    public UserResponse updateEmployeeRole(
            Long userId,
            String newRole,
            String adminEmail) {

        User admin = requireAdmin(adminEmail);

        User employee = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "User not found."));

        if (employee.getId().equals(admin.getId())) {
            throw new IllegalArgumentException(
                    "You cannot change your own role.");
        }

        if ("ADMIN".equalsIgnoreCase(employee.getRole())) {
            throw new IllegalArgumentException(
                    "Admin role cannot be changed here.");
        }

        String normalizedRole = newRole == null
                ? ""
                : newRole.trim().toUpperCase(Locale.ROOT);

        if (!normalizedRole.equals("STAFF")
                && !normalizedRole.equals("PHARMACIST")) {

            throw new IllegalArgumentException(
                    "Only STAFF or PHARMACIST roles are allowed.");
        }

        employee.setRole(normalizedRole);

        User updatedUser = userRepository.save(employee);

        return new UserResponse(updatedUser);
    }

    // Admin activates or deactivates an employee
    @Transactional
    public UserResponse updateEmployeeStatus(
            Long userId,
            boolean active,
            String adminEmail) {

        User admin = requireAdmin(adminEmail);

        User employee = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "User not found."));

        if (employee.getId().equals(admin.getId())) {
            throw new IllegalArgumentException(
                    "You cannot deactivate your own account.");
        }

        if ("ADMIN".equalsIgnoreCase(employee.getRole())) {
            throw new IllegalArgumentException(
                    "Admin account status cannot be changed here.");
        }

        employee.setActive(active);

        User updatedUser = userRepository.save(employee);

        return new UserResponse(updatedUser);
    }

    // Verify authenticated Admin
    private User requireAdmin(String adminEmail) {

        if (adminEmail == null || adminEmail.isBlank()) {
            throw new IllegalArgumentException(
                    "Admin authentication is required.");
        }

        String normalizedEmail =
                adminEmail.trim().toLowerCase(Locale.ROOT);

        User admin = userRepository.findByEmail(normalizedEmail)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Admin account not found."));

        if (!admin.isActive()
                || !"ADMIN".equalsIgnoreCase(admin.getRole())) {

            throw new IllegalArgumentException(
                    "Only an active Admin can perform this action.");
        }

        return admin;
    }

    // Validate user details
    private void validateUserDetails(
            String fullName,
            String email,
            String password) {

        if (fullName == null || fullName.isBlank()) {
            throw new IllegalArgumentException(
                    "Full name is required.");
        }

        if (email == null || email.isBlank()
                || !email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")) {

            throw new IllegalArgumentException(
                    "Enter a valid email address.");
        }

        if (password == null || password.length() < 8) {
            throw new IllegalArgumentException(
                    "Password must contain at least 8 characters.");
        }
    }
}
