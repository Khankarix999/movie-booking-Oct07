package com.ecommerce.moviebooking.Controller;


import com.ecommerce.moviebooking.Entity.LoginRequestDTO;
import com.ecommerce.moviebooking.Entity.LoginResponseDTO;
import com.ecommerce.moviebooking.Entity.RegisterRequestDTO;
import com.ecommerce.moviebooking.Entity.User;
import com.ecommerce.moviebooking.Service.AuthenticationService;
import org.apache.coyote.Response;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private AuthenticationService authenticationService;

    @PostMapping("/registernormaluser")
    public ResponseEntity<User>  registerNormalUser(@RequestBody RegisterRequestDTO registerRequestDTO) {
        return ResponseEntity.ok(authenticationService.registerNormalUser(registerRequestDTO));
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponseDTO> login(@RequestBody LoginRequestDTO loginRequestDTO) {
       return ResponseEntity.ok(authenticationService.login(loginRequestDTO));
    }
}
