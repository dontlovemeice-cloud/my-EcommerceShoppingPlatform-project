package com.ecommerce.mapper;

import com.ecommerce.entity.Order;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface OrderMapper {

    Order selectById(@Param("id") Long id);

    Order selectByOrderNo(@Param("orderNo") String orderNo);

    List<Order> selectPage(@Param("userId") Long userId,
                           @Param("status") String status,
                           @Param("offset") int offset,
                           @Param("pageSize") int pageSize);

    long countPage(@Param("userId") Long userId, @Param("status") String status);

    int insert(Order order);

    int updateStatus(@Param("id") Long id, @Param("status") String status);
}
