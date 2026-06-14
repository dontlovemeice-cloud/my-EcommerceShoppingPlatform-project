package com.ecommerce.service;

import com.ecommerce.dto.OrderQueryDTO;
import com.ecommerce.vo.OrderVO;
import com.ecommerce.vo.PageVO;

public interface OrderService {

    OrderVO createOrder(Long userId);

    OrderVO getById(Long userId, Long orderId);

    PageVO<OrderVO> page(Long userId, OrderQueryDTO query);

    void cancelOrder(Long userId, Long orderId);

    void payOrder(Long userId, Long orderId);
}
