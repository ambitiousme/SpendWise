package com.auth.Auth.Service.Controller;

import com.auth.Auth.Service.Constants.UserConstants;
import com.auth.Auth.Service.DTO.Auth.*;
import com.auth.Auth.Service.DTO.Token.TokenResponse;
import com.auth.Auth.Service.Service.AuthService;
import com.auth.Auth.Service.ServiceImplementation.AuthServiceImpl;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
public class AuthController {

    final AuthService authService;
    private static final Logger LOGGER = LoggerFactory.getLogger(AuthController.class);

    public AuthController(AuthService authService){
        this.authService = authService;
    }

    @GetMapping
    public ResponseEntity<?> homehandler(){
        return ResponseEntity.ok("Auth Service is Running......");
    }

    @PostMapping("/signup")
    public ResponseEntity<?> signup(@RequestBody SignupRequest request)
    {
        UserInfoDTO response = authService.userSignup(request);
        response.setMessage(UserConstants.USER_CREATED);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @PostMapping("/signin")
    public ResponseEntity<?> signin(@RequestBody AuthRequest request)
    {
        TokenResponse response = authService.userSignin(request);
        LOGGER.info("Sending token response{}", response);
        return  ResponseEntity.ok(response);
    }

    @PostMapping("/forget-password")
    public ResponseEntity<?> forgetPassword(@RequestBody ForgetPasswordRequest request)
    {
        UserInfoDTO serviceResponse = authService.forgetPassword(request);
        String response = "Hi "+serviceResponse.getName()+"..\nPassword reset link is sent to your email "+serviceResponse.getEmail()
                +" for username "+serviceResponse.getUsername()
                +".\nPlease wait for 15 minutes before trying again. \n\nThanks";
        return  ResponseEntity.ok(response);
    }

    @PostMapping("/reset-password")
    public ResponseEntity<?> resetPassword(@RequestBody ResetPasswordRequest request)
    {
        UserInfoDTO serviceResponse = authService.resetPassword(request);
        String response = "Hi "+serviceResponse.getName()+".. Password has been successfully reset for username "+serviceResponse.getUsername();
        return  ResponseEntity.ok(response);
    }

    @PostMapping("/refresh-token")
    public ResponseEntity<?> refreshToken(@RequestBody RefreshRequest request){

        TokenResponse response = authService.refreshtoken(request);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/verify-email")
    public ResponseEntity<String> verifyEmail(@RequestParam String token) {

        EmailVerificationResponse response = authService.verifyEmail(token);

        if(response.isSuccess())
            return ResponseEntity.ok(response.getMessage());
        else
            return new ResponseEntity<>(response.getMessage(),HttpStatus.GONE);
    }
}
