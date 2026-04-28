package com.artist.platform.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum WithdrawStatusEnum {
    
    PENDING(0, "待审核"),
    APPROVED(1, "审核通过"),
    REJECTED(2, "审核拒绝"),
    TRANSFERRED(3, "已转账");
    
    private final Integer code;
    private final String desc;
}
