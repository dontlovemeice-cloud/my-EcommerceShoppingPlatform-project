package com.ecommerce.service;

import com.ecommerce.dto.CartItemDTO;
import com.ecommerce.vo.CartItemVO;

import java.util.List;

public interface CartService {

    void addItem(Long userId, CartItemDTO dto);

    void updateQuantity(Long userId, Long productId, Integer quantity);

    void removeItem(Long userId, Long productId);

    List<CartItemVO> listItems(Long userId);

    void clearCart(Long userId);
}
