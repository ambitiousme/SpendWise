package com.auth.Auth.Service.Controller;

import com.auth.Auth.Service.DTO.Auth.ChangePasswordRequest;
import com.auth.Auth.Service.DTO.Auth.UserInfoDTO;
import com.auth.Auth.Service.DTO.User.UpdateEmailRequest;
import com.auth.Auth.Service.DTO.User.UpdateUsernameRequest;
import com.auth.Auth.Service.DTO.User.UserRequest;
import com.auth.Auth.Service.DTO.User.UserResponse;
import com.auth.Auth.Service.Service.AuthService;
import com.auth.Auth.Service.Service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/me")
public class UserController {



    private static final Logger LOGGER = LoggerFactory.getLogger(UserController.class);

    private final UserService userService;
    private final AuthService authService;


    public UserController(UserService userService, AuthService authService) {
        this.userService = userService;
        this.authService = authService;
    }

    @GetMapping
    public ResponseEntity<?> getUser(@RequestHeader("X-User-Id") String userId){
        LOGGER.info("Entering getUser");
       UserResponse response = userService.getUser(userId);
       return ResponseEntity.ok(response);

    }

    @PutMapping
    public UserResponse updateUser(@RequestBody UserRequest request, @RequestHeader("X-User-Id") String userId) {
        return userService.updateUser(request, userId);
    }

    @PatchMapping("/email")
    public ResponseEntity<String> updateEmail(@RequestBody UpdateEmailRequest request, @RequestHeader("X-User-Id") String userId) {
        UserInfoDTO response = userService.updateEmail(request, userId);
        return new ResponseEntity<>("Hi "+response.getName()+" \n\n your email is updated and a Email verification link is sent to you email "+response.getEmail(), HttpStatus.OK);

    }

    @PatchMapping("/username")
    public ResponseEntity<String> updateUsername(@RequestBody UpdateUsernameRequest request, @RequestHeader("X-User-Id") String userId) {
        UserInfoDTO response = userService.updateUsername(request, userId);
        return ResponseEntity.ok("username updated");

    }

    @DeleteMapping
    public String deleteUser(@RequestHeader("X-User-Id") String userId) {
        userService.deleteUser(userId);
        return "User deleted successfully";
    }

    @PostMapping("/change-password")
    public ResponseEntity<?> changePassword(@RequestBody ChangePasswordRequest request, @RequestHeader("X-User-Id") String userId)
    {
        UserInfoDTO serviceResponse = userService.changePassword(request, userId);
        String response = "Hi "+serviceResponse.getName()+".. Password is successfully changed for username "+serviceResponse.getUsername();
        return  ResponseEntity.ok(response);
    }

    @GetMapping("/resend-email")
    public ResponseEntity<?> resendEmailVerification(@RequestHeader("X-User-Id") String userId) {

        UserInfoDTO serviceResponse = authService.resendEmailVerification(userId);

        String response = "Hi "+serviceResponse.getName()+"..\nEmail veification link is sent to your email "+serviceResponse.getEmail()
                +" for username "+serviceResponse.getUsername()
                +".\nPlease wait for 15 minutes before trying again. \n\nThanks";
        return  ResponseEntity.ok(response);

    }
}
