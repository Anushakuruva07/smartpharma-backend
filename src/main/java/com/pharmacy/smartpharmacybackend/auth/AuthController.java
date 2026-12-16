//
//package com.pharmacy.smartpharmacybackend.auth;
//
//import org.springframework.http.HttpStatus;
//import org.springframework.http.ResponseEntity;
//import org.springframework.web.bind.annotation.*;
//
//@RestController
//@RequestMapping("/api/auth")
//@CrossOrigin(origins = "http://localhost:5173")
//public class AuthController {
//
//    private final AuthService authService;
//
//    public AuthController(AuthService authService) {
//        this.authService = authService;
//    }
//
//    // Sign Up API
//    @PostMapping("/signup")
//    public ResponseEntity<AuthResponse> signUp(
//            @RequestBody AuthRequest request) {
//
//        User user = authService.signUp(
//                request.getFullName(),
//                request.getEmail(),
//                request.getPassword()
//        );
//
//        AuthResponse response = new AuthResponse(
//                user.getId(),
//                user.getFullName(),
//                user.getEmail(),
//                user.getRole(),
//                "Registration successful."
//        );
//
//        return ResponseEntity.status(HttpStatus.CREATED).body(response);
//    }
//
//    // Sign In API
//    @PostMapping("/signin")
//    public ResponseEntity<AuthResponse> signIn(
//            @RequestBody AuthRequest request) {
//
//        User user = authService.signIn(
//                request.getEmail(),
//                request.getPassword()
//        );
//
//        AuthResponse response = new AuthResponse(
//                user.getId(),
//                user.getFullName(),
//                user.getEmail(),
//                user.getRole(),
//                "Login successful."
//        );
//
//        return ResponseEntity.ok(response);
//    }
//
//    // Admin creates Pharmacist or Staff account
//    @PostMapping("/create-employee")
//    public ResponseEntity<AuthResponse> createEmployee(
//            @RequestBody EmployeeRequest request) {
//
//        User user = authService.createEmployee(
//                request.getFullName(),
//                request.getEmail(),
//                request.getPassword(),
//                request.getRole(),
//                request.getAdminEmail()
//        );
//
//        AuthResponse response = new AuthResponse(
//                user.getId(),
//                user.getFullName(),
//                user.getEmail(),
//                user.getRole(),
//                "Employee account created successfully."
//        );
//
//        return ResponseEntity.status(HttpStatus.CREATED).body(response);
//    }
//}

package com.pharmacy.smartpharmacybackend.auth;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "http://localhost:5173")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    // Public Signup
    @PostMapping("/signup")
    public ResponseEntity<AuthResponse> signUp(
            @RequestBody AuthRequest request) {

        User user = authService.signUp(
                request.getFullName(),
                request.getEmail(),
                request.getPassword()
        );

        AuthResponse response = new AuthResponse(
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                user.getRole(),
                "Registration successful."
        );

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(response);
    }

    // Public Signin
    @PostMapping("/signin")
    public ResponseEntity<AuthResponse> signIn(
            @RequestBody AuthRequest request) {

        User user = authService.signIn(
                request.getEmail(),
                request.getPassword()
        );

        AuthResponse response = new AuthResponse(
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                user.getRole(),
                "Login successful."
        );

        return ResponseEntity.ok(response);
    }

    // Admin creates employee
    @PostMapping("/create-employee")
    public ResponseEntity<AuthResponse> createEmployee(
            @RequestBody EmployeeRequest request,
            Authentication authentication) {

        User user = authService.createEmployee(
                request.getFullName(),
                request.getEmail(),
                request.getPassword(),
                request.getRole(),
                authentication.getName()
        );

        AuthResponse response = new AuthResponse(
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                user.getRole(),
                "Employee account created successfully."
        );

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(response);
    }

    // Admin views all users
    @GetMapping("/users")
    public ResponseEntity<List<UserResponse>> getAllUsers(
            Authentication authentication) {

        List<UserResponse> users =
                authService.getAllUsers(authentication.getName());

        return ResponseEntity.ok(users);
    }

    // Admin updates employee role
    @PutMapping("/users/{id}/role")
    public ResponseEntity<UserResponse> updateEmployeeRole(
            @PathVariable Long id,
            @RequestBody UserRoleRequest request,
            Authentication authentication) {

        UserResponse response = authService.updateEmployeeRole(
                id,
                request.getRole(),
                authentication.getName()
        );

        return ResponseEntity.ok(response);
    }

    // Admin updates employee status
    @PutMapping("/users/{id}/status")
    public ResponseEntity<UserResponse> updateEmployeeStatus(
            @PathVariable Long id,
            @RequestBody UserStatusRequest request,
            Authentication authentication) {

        UserResponse response = authService.updateEmployeeStatus(
                id,
                request.isActive(),
                authentication.getName()
        );

        return ResponseEntity.ok(response);
    }
}
