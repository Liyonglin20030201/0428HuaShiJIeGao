package com.artist.platform.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class UserDTO {
    
    private Long id;
    
    private String username;
    
    private String nickname;
    
    private String avatar;
    
    private String email;
    
    private String phone;
    
    private String role;
    
    private Integer creditScore;
    
    private BigDecimal balance;
    
    private Integer isEnabled;
    
    private String token;
}
