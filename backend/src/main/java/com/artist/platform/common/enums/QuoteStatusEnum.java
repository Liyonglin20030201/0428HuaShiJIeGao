package com.artist.platform.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum QuoteStatusEnum {
    
    PENDING(0, "待审核"),
    ACCEPTED(1, "已中标"),
    REJECTED(2, "未中标");
    
    private final Integer code;
    private final String desc;
}
