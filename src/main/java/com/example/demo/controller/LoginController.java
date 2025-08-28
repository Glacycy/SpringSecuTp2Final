package com.example.demo.controller;

import com.example.demo.models.UserApp;
import com.example.demo.repositories.UserAppRepository;
import com.example.demo.services.JwtService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@RestController
@RequestMapping("/auth")
public class LoginController {

    @Autowired
    JwtService jwtService;
    @Autowired
    UserAppRepository userAppRepository;
    @Autowired
    PasswordEncoder passwordEncoder;

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody UserApp userApp) throws Exception {
        Optional<UserApp> userAppOptional = userAppRepository.findByUsername(userApp.getUsername());

        if (userAppOptional.isPresent() &&
                passwordEncoder.matches(userApp.getPassword(), userAppOptional.get().getPassword())) {

            UserApp authenticatedUser = userAppOptional.get();
            ResponseCookie authCookie = jwtService.createAuthenticationToken(authenticatedUser);

            return ResponseEntity.ok()
                    .header(HttpHeaders.SET_COOKIE, authCookie.toString())
                    .body("connected - role: " + authenticatedUser.getRole());
        }
        throw new Exception("Invalid credentials");
    }

    @PostMapping("/register")
    public void register(@RequestBody UserApp userApp) throws Exception {
        Optional<UserApp> userAppOptional = userAppRepository.findByUsername(userApp.getUsername());
        if (userAppOptional.isEmpty()) {

            String hashedPassword = passwordEncoder.encode(userApp.getPassword());

            userAppRepository.save(
                    new UserApp(
                            userApp.getUsername(),
                            hashedPassword,
                            "USER"
                    )
            );
        }else{
            throw new Exception();
        }
    }

    @PostMapping("/register-admin")
    public void registerAdmin(@RequestBody UserApp userApp) throws Exception {
        Optional<UserApp> userAppOptional = userAppRepository.findByUsername(userApp.getUsername());
        if (userAppOptional.isEmpty()) {

            String hashedPassword = passwordEncoder.encode(userApp.getPassword());

            userAppRepository.save(
                    new UserApp(
                            userApp.getUsername(),
                            hashedPassword,
                            "ADMIN"
                    )
            );
        }else{
            throw new Exception();
        }
    }
}
