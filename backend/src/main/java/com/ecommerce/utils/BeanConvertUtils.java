package com.ecommerce.utils;

import com.ecommerce.entity.Product;
import com.ecommerce.vo.ProductVO;
import org.springframework.beans.BeanUtils;

public final class BeanConvertUtils {

    private BeanConvertUtils() {
    }

    public static ProductVO toProductVO(Product product) {
        if (product == null) {
            return null;
        }
        ProductVO vo = new ProductVO();
        BeanUtils.copyProperties(product, vo);
        return vo;
    }
}
