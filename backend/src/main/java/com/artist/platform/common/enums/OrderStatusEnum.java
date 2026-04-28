package com.artist.platform.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum OrderStatusEnum {
    
    PENDING_QUOTE(0, "待报价"),
    QUOTING(1, "报价中"),
    PENDING_PAYMENT(2, "待支付定金"),
    DEPOSIT_PAID(3, "定金已支付"),
    IN_PROGRESS(4, "创作中"),
    SUBMITTED(5, "稿件已提交"),
    ACCEPTED(6, "已验收"),
    COMPLETED(7, "已完成"),
    CANCELLED(8, "已取消");
    
    private final Integer code;
    private final String desc;
}
