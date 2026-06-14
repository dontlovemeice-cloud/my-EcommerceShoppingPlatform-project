package com.ecommerce.mapper;

import com.ecommerce.entity.OrderItem;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface OrderItemMapper {

    List<OrderItem> selectByOrderId(@Param("orderId") Long orderId);

    int batchInsert(@Param("items") List<OrderItem> items);
}
