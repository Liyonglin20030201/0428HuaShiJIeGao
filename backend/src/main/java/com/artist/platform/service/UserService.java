package com.artist.platform.service;

import com.artist.platform.dto.LoginDTO;
import com.artist.platform.dto.RegisterDTO;
import com.artist.platform.dto.UserDTO;
import com.artist.platform.entity.User;

public interface UserService {
    
    UserDTO login(LoginDTO loginDTO);
    
    UserDTO register(RegisterDTO registerDTO);
    
    UserDTO getUserInfo(Long userId);
    
    User updateUserInfo(Long userId, UserDTO userDTO);
    
    boolean checkUsernameExists(String username);
    
    boolean checkEmailExists(String email);
}
