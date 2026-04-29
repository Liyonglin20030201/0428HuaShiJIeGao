package com.artist.platform.service.impl;

import com.artist.platform.common.enums.RoleEnum;
import com.artist.platform.dto.LoginDTO;
import com.artist.platform.dto.RegisterDTO;
import com.artist.platform.dto.UserDTO;
import com.artist.platform.entity.ArtistProfile;
import com.artist.platform.entity.User;
import com.artist.platform.mapper.ArtistProfileMapper;
import com.artist.platform.mapper.UserMapper;
import com.artist.platform.security.UserDetailsImpl;
import com.artist.platform.service.UserService;
import com.artist.platform.util.JwtUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Slf4j
@Service
public class UserServiceImpl implements UserService {
    
    @Autowired
    private AuthenticationManager authenticationManager;
    
    @Autowired
    private UserMapper userMapper;
    
    @Autowired
    private ArtistProfileMapper artistProfileMapper;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    @Autowired
    private JwtUtil jwtUtil;
    
    @Override
    public UserDTO login(LoginDTO loginDTO) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        loginDTO.getUsername(),
                        loginDTO.getPassword()
                )
        );
        
        SecurityContextHolder.getContext().setAuthentication(authentication);
        UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();
        
        String token = jwtUtil.generateToken(userDetails.getId(), userDetails.getUsername(), userDetails.getRole());
        
        UserDTO userDTO = new UserDTO();
        userDTO.setId(userDetails.getId());
        userDTO.setUsername(userDetails.getUsername());
        userDTO.setRole(userDetails.getRole());
        userDTO.setToken(token);
        
        User user = userMapper.selectById(userDetails.getId());
        if (user != null) {
            userDTO.setNickname(user.getNickname());
            userDTO.setAvatar(user.getAvatar());
            userDTO.setEmail(user.getEmail());
            userDTO.setPhone(user.getPhone());
            userDTO.setCreditScore(user.getCreditScore());
            userDTO.setBalance(user.getBalance());
            userDTO.setIsEnabled(user.getIsEnabled());
        }
        
        return userDTO;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public UserDTO register(RegisterDTO registerDTO) {
        if (!registerDTO.getPassword().equals(registerDTO.getConfirmPassword())) {
            throw new IllegalArgumentException("两次输入的密码不一致");
        }
        
        if (checkUsernameExists(registerDTO.getUsername())) {
            throw new IllegalArgumentException("用户名已存在");
        }
        
        if (registerDTO.getEmail() != null && !registerDTO.getEmail().isEmpty() && checkEmailExists(registerDTO.getEmail())) {
            throw new IllegalArgumentException("邮箱已被注册");
        }
        
        User user = new User();
        user.setUsername(registerDTO.getUsername());
        user.setPassword(passwordEncoder.encode(registerDTO.getPassword()));
        user.setNickname(registerDTO.getNickname() != null ? registerDTO.getNickname() : registerDTO.getUsername());
        user.setRole(registerDTO.getRole());
        user.setEmail(registerDTO.getEmail());
        user.setPhone(registerDTO.getPhone());
        user.setCreditScore(100);
        user.setBalance(BigDecimal.ZERO);
        user.setIsEnabled(1);
        
        userMapper.insert(user);
        
        if (RoleEnum.ARTIST.getCode().equals(registerDTO.getRole())) {
            ArtistProfile profile = new ArtistProfile();
            profile.setUserId(user.getId());
            profile.setPortfolioCount(0);
            profile.setCompleteOrders(0);
            profile.setExperienceYears(0);
            artistProfileMapper.insert(profile);
        }
        
        String token = jwtUtil.generateToken(user.getId(), user.getUsername(), user.getRole());
        
        UserDTO userDTO = new UserDTO();
        BeanUtils.copyProperties(user, userDTO);
        userDTO.setToken(token);
        
        return userDTO;
    }
    
    @Override
    public UserDTO getUserInfo(Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new IllegalArgumentException("用户不存在");
        }
        
        UserDTO userDTO = new UserDTO();
        userDTO.setId(user.getId());
        userDTO.setUsername(user.getUsername());
        userDTO.setNickname(user.getNickname());
        userDTO.setAvatar(user.getAvatar());
        userDTO.setEmail(user.getEmail());
        userDTO.setPhone(user.getPhone());
        userDTO.setRole(user.getRole());
        userDTO.setCreditScore(user.getCreditScore());
        userDTO.setBalance(user.getBalance());
        userDTO.setIsEnabled(user.getIsEnabled());
        
        return userDTO;
    }
    
    @Override
    public User updateUserInfo(Long userId, UserDTO userDTO) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new IllegalArgumentException("用户不存在");
        }
        
        if (userDTO.getNickname() != null) {
            user.setNickname(userDTO.getNickname());
        }
        if (userDTO.getAvatar() != null) {
            user.setAvatar(userDTO.getAvatar());
        }
        if (userDTO.getEmail() != null) {
            user.setEmail(userDTO.getEmail());
        }
        if (userDTO.getPhone() != null) {
            user.setPhone(userDTO.getPhone());
        }
        
        userMapper.updateById(user);
        return user;
    }
    
    @Override
    public boolean checkUsernameExists(String username) {
        return userMapper.selectCount(
                new LambdaQueryWrapper<User>()
                        .eq(User::getUsername, username)
                        .eq(User::getDeleted, 0)
        ) > 0;
    }
    
    @Override
    public boolean checkEmailExists(String email) {
        return userMapper.selectCount(
                new LambdaQueryWrapper<User>()
                        .eq(User::getEmail, email)
                        .eq(User::getDeleted, 0)
        ) > 0;
    }
}
