package com.artist.platform.mq;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderMessage implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    private Long orderId;
    
    private String orderNo;
    
    private Integer oldStatus;
    
    private Integer newStatus;
    
    private Long customerId;
    
    private Long artistId;
    
    private String title;
    
    private String messageType;
}
