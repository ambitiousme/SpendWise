package com.auth.Auth.Service.Service;


import com.auth.Auth.Service.DTO.Auth.ChangePasswordRequest;
import com.auth.Auth.Service.DTO.Auth.UserInfoDTO;
import com.auth.Auth.Service.DTO.User.UpdateEmailRequest;
import com.auth.Auth.Service.DTO.User.UpdateUsernameRequest;
import com.auth.Auth.Service.DTO.User.UserRequest;
import com.auth.Auth.Service.DTO.User.UserResponse;

public interface UserService {
    UserResponse getUser(String userId);
    UserResponse updateUser(UserRequest request,String userId);
    UserInfoDTO updateEmail(UpdateEmailRequest request, String userId);
    UserInfoDTO updateUsername(UpdateUsernameRequest request, String userId);
    void deleteUser(String userId);
    UserInfoDTO changePassword(ChangePasswordRequest updatePasswordRequestDTO, String userId);
}
