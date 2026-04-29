package com.artist.platform.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum RoleEnum {
    
    ADMIN("ADMIN", "管理员"),
    ARTIST("ARTIST", "画师"),
    CUSTOMER("CUSTOMER", "客户");
    
    private final String code;
    private final String desc;
}
