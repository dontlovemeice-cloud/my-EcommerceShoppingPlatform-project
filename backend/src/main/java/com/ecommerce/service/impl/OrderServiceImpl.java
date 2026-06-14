package com.ecommerce.service.impl;

import com.ecommerce.common.OrderStatus;
import com.ecommerce.common.ResultCode;
import com.ecommerce.dto.OrderQueryDTO;
import com.ecommerce.entity.Order;
import com.ecommerce.entity.OrderItem;
import com.ecommerce.entity.Product;
import com.ecommerce.exception.BusinessException;
import com.ecommerce.mapper.OrderItemMapper;
import com.ecommerce.mapper.OrderMapper;
import com.ecommerce.mapper.ProductMapper;
import com.ecommerce.service.CartService;
import com.ecommerce.service.OrderService;
import com.ecommerce.utils.OrderNoUtils;
import com.ecommerce.vo.CartItemVO;
import com.ecommerce.vo.OrderItemVO;
import com.ecommerce.vo.OrderVO;
import com.ecommerce.vo.PageVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    private final OrderMapper orderMapper;
    private final OrderItemMapper orderItemMapper;
    private final ProductMapper productMapper;
    private final CartService cartService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public OrderVO createOrder(Long userId) {
        List<CartItemVO> cartItems = cartService.listItems(userId);
        if (cartItems.isEmpty()) {
            throw new BusinessException(ResultCode.CART_EMPTY);
        }

        BigDecimal totalAmount = BigDecimal.ZERO;
        List<OrderItem> orderItems = new ArrayList<>();

        for (CartItemVO item : cartItems) {
            Product product = productMapper.selectById(item.getProductId());
            if (product == null) {
                throw new BusinessException(ResultCode.PRODUCT_NOT_FOUND);
            }
            if (product.getStock() < item.getQuantity()) {
                throw new BusinessException("商品[" + product.getName() + "]库存不足");
            }

            int updated = productMapper.decreaseStock(product.getId(), item.getQuantity());
            if (updated == 0) {
                throw new BusinessException(ResultCode.STOCK_NOT_ENOUGH);
            }

            OrderItem orderItem = new OrderItem();
            orderItem.setProductId(product.getId());
            orderItem.setProductName(product.getName());
            orderItem.setPrice(product.getPrice());
            orderItem.setQuantity(item.getQuantity());
            orderItems.add(orderItem);
            totalAmount = totalAmount.add(item.getSubtotal());
        }

        Order order = new Order();
        order.setOrderNo(OrderNoUtils.generate());
        order.setUserId(userId);
        order.setTotalAmount(totalAmount);
        order.setStatus(OrderStatus.UNPAID.name());
        orderMapper.insert(order);

        for (OrderItem item : orderItems) {
            item.setOrderId(order.getId());
        }
        orderItemMapper.batchInsert(orderItems);
        cartService.clearCart(userId);

        return buildOrderVO(order, orderItems);
    }

    @Override
    public OrderVO getById(Long userId, Long orderId) {
        Order order = orderMapper.selectById(orderId);
        if (order == null || !order.getUserId().equals(userId)) {
            throw new BusinessException(ResultCode.ORDER_NOT_FOUND);
        }
        List<OrderItem> items = orderItemMapper.selectByOrderId(orderId);
        return buildOrderVO(order, items);
    }

    @Override
    public PageVO<OrderVO> page(Long userId, OrderQueryDTO query) {
        int pageNum = query.getPageNum() != null && query.getPageNum() > 0 ? query.getPageNum() : 1;
        int pageSize = query.getPageSize() != null && query.getPageSize() > 0 ? query.getPageSize() : 10;
        String status = StringUtils.hasText(query.getStatus()) ? query.getStatus() : null;
        int offset = (pageNum - 1) * pageSize;

        List<Order> orders = orderMapper.selectPage(userId, status, offset, pageSize);
        long total = orderMapper.countPage(userId, status);

        List<OrderVO> list = orders.stream().map(order -> {
            List<OrderItem> items = orderItemMapper.selectByOrderId(order.getId());
            return buildOrderVO(order, items);
        }).collect(Collectors.toList());

        return PageVO.of(total, pageNum, pageSize, list);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancelOrder(Long userId, Long orderId) {
        Order order = orderMapper.selectById(orderId);
        if (order == null || !order.getUserId().equals(userId)) {
            throw new BusinessException(ResultCode.ORDER_NOT_FOUND);
        }
        if (!OrderStatus.UNPAID.name().equals(order.getStatus())) {
            throw new BusinessException(ResultCode.ORDER_STATUS_ERROR);
        }

        List<OrderItem> items = orderItemMapper.selectByOrderId(orderId);
        for (OrderItem item : items) {
            Product product = productMapper.selectById(item.getProductId());
            if (product != null) {
                product.setStock(product.getStock() + item.getQuantity());
                productMapper.update(product);
            }
        }
        orderMapper.updateStatus(orderId, OrderStatus.CANCELLED.name());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void payOrder(Long userId, Long orderId) {
        Order order = orderMapper.selectById(orderId);
        if (order == null || !order.getUserId().equals(userId)) {
            throw new BusinessException(ResultCode.ORDER_NOT_FOUND);
        }
        if (!OrderStatus.UNPAID.name().equals(order.getStatus())) {
            throw new BusinessException(ResultCode.ORDER_STATUS_ERROR);
        }
        orderMapper.updateStatus(orderId, OrderStatus.PAID.name());
    }

    private OrderVO buildOrderVO(Order order, List<OrderItem> items) {
        OrderVO vo = new OrderVO();
        vo.setId(order.getId());
        vo.setOrderNo(order.getOrderNo());
        vo.setTotalAmount(order.getTotalAmount());
        vo.setStatus(order.getStatus());
        vo.setCreateTime(order.getCreateTime());

        List<OrderItemVO> itemVOs = items.stream().map(item -> {
            OrderItemVO itemVO = new OrderItemVO();
            itemVO.setProductId(item.getProductId());
            itemVO.setProductName(item.getProductName());
            itemVO.setPrice(item.getPrice());
            itemVO.setQuantity(item.getQuantity());
            return itemVO;
        }).collect(Collectors.toList());
        vo.setItems(itemVOs);
        return vo;
    }
}
