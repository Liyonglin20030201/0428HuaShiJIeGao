package com.artist.platform.controller;

import com.artist.platform.common.Result;
import com.artist.platform.dto.LoginDTO;
import com.artist.platform.dto.RegisterDTO;
import com.artist.platform.dto.UserDTO;
import com.artist.platform.security.UserDetailsImpl;
import com.artist.platform.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    
    @Autowired
    private UserService userService;
    
    @PostMapping("/login")
    public Result<UserDTO> login(@Validated @RequestBody LoginDTO loginDTO) {
        UserDTO userDTO = userService.login(loginDTO);
        return Result.success(userDTO);
    }
    
    @PostMapping("/register")
    public Result<UserDTO> register(@Validated @RequestBody RegisterDTO registerDTO) {
        UserDTO userDTO = userService.register(registerDTO);
        return Result.success(userDTO);
    }
    
    @GetMapping("/check-username")
    public Result<Boolean> checkUsername(@RequestParam String username) {
        boolean exists = userService.checkUsernameExists(username);
        return Result.success(exists);
    }
    
    @GetMapping("/check-email")
    public Result<Boolean> checkEmail(@RequestParam String email) {
        boolean exists = userService.checkEmailExists(email);
        return Result.success(exists);
    }
    
    @GetMapping("/me")
    public Result<UserDTO> getCurrentUser(@AuthenticationPrincipal UserDetailsImpl userDetails) {
        if (userDetails == null) {
            return Result.error(401, "未登录");
        }
        UserDTO userDTO = userService.getUserInfo(userDetails.getId());
        return Result.success(userDTO);
    }
    
    @PutMapping("/me")
    public Result<UserDTO> updateCurrentUser(
            @AuthenticationPrincipal UserDetailsImpl userDetails,
            @RequestBody UserDTO userDTO) {
        if (userDetails == null) {
            return Result.error(401, "未登录");
        }
        userService.updateUserInfo(userDetails.getId(), userDTO);
        UserDTO updated = userService.getUserInfo(userDetails.getId());
        return Result.success(updated);
    }
    
    @PostMapping("/logout")
    public Result<Void> logout() {
        SecurityContextHolder.clearContext();
        return Result.success();
    }
}
