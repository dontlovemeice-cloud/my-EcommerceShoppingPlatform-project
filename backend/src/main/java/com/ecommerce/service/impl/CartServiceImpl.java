package com.ecommerce.service.impl;

import com.ecommerce.common.RedisConstants;
import com.ecommerce.common.ResultCode;
import com.ecommerce.dto.CartItemDTO;
import com.ecommerce.entity.Product;
import com.ecommerce.exception.BusinessException;
import com.ecommerce.mapper.ProductMapper;
import com.ecommerce.service.CartService;
import com.ecommerce.vo.CartItemVO;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
public class CartServiceImpl implements CartService {

    private final RedisTemplate<String, Object> redisTemplate;
    private final ProductMapper productMapper;

    @Override
    public void addItem(Long userId, CartItemDTO dto) {
        Product product = productMapper.selectById(dto.getProductId());
        if (product == null) {
            throw new BusinessException(ResultCode.PRODUCT_NOT_FOUND);
        }

        String cartKey = getCartKey(userId);
        @SuppressWarnings("unchecked")
        Map<String, Integer> cart = (Map<String, Integer>) redisTemplate.opsForValue().get(cartKey);
        if (cart == null) {
            cart = new java.util.HashMap<>();
        }

        String productIdStr = String.valueOf(dto.getProductId());
        int newQty = cart.getOrDefault(productIdStr, 0) + dto.getQuantity();
        if (newQty > product.getStock()) {
            throw new BusinessException(ResultCode.STOCK_NOT_ENOUGH);
        }
        cart.put(productIdStr, newQty);
        saveCart(cartKey, cart);
    }

    @Override
    public void updateQuantity(Long userId, Long productId, Integer quantity) {
        if (quantity <= 0) {
            removeItem(userId, productId);
            return;
        }

        Product product = productMapper.selectById(productId);
        if (product == null) {
            throw new BusinessException(ResultCode.PRODUCT_NOT_FOUND);
        }
        if (quantity > product.getStock()) {
            throw new BusinessException(ResultCode.STOCK_NOT_ENOUGH);
        }

        String cartKey = getCartKey(userId);
        @SuppressWarnings("unchecked")
        Map<String, Integer> cart = (Map<String, Integer>) redisTemplate.opsForValue().get(cartKey);
        if (cart == null || !cart.containsKey(String.valueOf(productId))) {
            throw new BusinessException("购物车中不存在该商品");
        }
        cart.put(String.valueOf(productId), quantity);
        saveCart(cartKey, cart);
    }

    @Override
    public void removeItem(Long userId, Long productId) {
        String cartKey = getCartKey(userId);
        @SuppressWarnings("unchecked")
        Map<String, Integer> cart = (Map<String, Integer>) redisTemplate.opsForValue().get(cartKey);
        if (cart != null) {
            cart.remove(String.valueOf(productId));
            saveCart(cartKey, cart);
        }
    }

    @Override
    public List<CartItemVO> listItems(Long userId) {
        String cartKey = getCartKey(userId);
        @SuppressWarnings("unchecked")
        Map<String, Integer> cart = (Map<String, Integer>) redisTemplate.opsForValue().get(cartKey);
        if (cart == null || cart.isEmpty()) {
            return new ArrayList<>();
        }

        List<CartItemVO> items = new ArrayList<>();
        for (Map.Entry<String, Integer> entry : cart.entrySet()) {
            Long productId = Long.valueOf(entry.getKey());
            Product product = productMapper.selectById(productId);
            if (product == null) {
                continue;
            }
            CartItemVO vo = new CartItemVO();
            vo.setProductId(productId);
            vo.setProductName(product.getName());
            vo.setPrice(product.getPrice());
            vo.setQuantity(entry.getValue());
            vo.setSubtotal(product.getPrice().multiply(BigDecimal.valueOf(entry.getValue())));
            vo.setImageUrl(product.getImageUrl());
            items.add(vo);
        }
        return items;
    }

    @Override
    public void clearCart(Long userId) {
        redisTemplate.delete(getCartKey(userId));
    }

    private String getCartKey(Long userId) {
        return RedisConstants.CART_PREFIX + userId;
    }

    private void saveCart(String cartKey, Map<String, Integer> cart) {
        if (cart.isEmpty()) {
            redisTemplate.delete(cartKey);
        } else {
            redisTemplate.opsForValue().set(cartKey, cart, RedisConstants.CART_CACHE_TTL, TimeUnit.SECONDS);
        }
    }
}
