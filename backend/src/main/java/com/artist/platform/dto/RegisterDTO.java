package com.artist.platform.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;

@Data
public class RegisterDTO {
    
    @NotBlank(message = "用户名不能为空")
    @Size(min = 3, max = 50, message = "用户名长度必须在3-50之间")
    private String username;
    
    @NotBlank(message = "密码不能为空")
    @Size(min = 6, max = 100, message = "密码长度必须在6-100之间")
    private String password;
    
    @NotBlank(message = "确认密码不能为空")
    private String confirmPassword;
    
    @Size(max = 100, message = "昵称长度不能超过100")
    private String nickname;
    
    @NotBlank(message = "角色不能为空")
    @Pattern(regexp = "^(ARTIST|CUSTOMER)$", message = "角色只能是ARTIST或CUSTOMER")
    private String role;
    
    private String email;
    
    private String phone;
}
