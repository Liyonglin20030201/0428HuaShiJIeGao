package com.artist.platform.service;

import com.artist.platform.dto.OrderDTO;
import com.artist.platform.entity.Orders;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

import java.math.BigDecimal;

public interface OrderService {
    
    Orders createOrderFromQuote(Long quoteId, Long customerId);
    
    OrderDTO getOrderById(Long orderId);
    
    Page<OrderDTO> getCustomerOrders(Long customerId, int page, int size, Integer status);
    
    Page<OrderDTO> getArtistOrders(Long artistId, int page, int size, Integer status);
    
    boolean startWork(Long orderId, Long artistId);
    
    boolean submitWork(Long orderId, Long artistId, String description, String previewImages, String sourceFiles);
    
    boolean acceptOrder(Long orderId, Long customerId);
    
    boolean cancelOrder(Long orderId, Long userId, String reason);
    
    boolean updateStatus(Long orderId, Integer status);
}
