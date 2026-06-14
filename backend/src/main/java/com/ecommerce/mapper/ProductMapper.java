package com.ecommerce.mapper;

import com.ecommerce.entity.Product;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface ProductMapper {

    Product selectById(@Param("id") Long id);

    List<Product> selectPage(@Param("keyword") String keyword,
                             @Param("categoryId") Long categoryId,
                             @Param("offset") int offset,
                             @Param("pageSize") int pageSize);

    long countPage(@Param("keyword") String keyword, @Param("categoryId") Long categoryId);

    int insert(Product product);

    int update(Product product);

    int deleteById(@Param("id") Long id);

    int decreaseStock(@Param("id") Long id, @Param("quantity") int quantity);
}
