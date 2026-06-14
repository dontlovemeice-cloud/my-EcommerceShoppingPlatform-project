package com.ecommerce.service;

import com.ecommerce.dto.ProductDTO;
import com.ecommerce.dto.ProductQueryDTO;
import com.ecommerce.vo.PageVO;
import com.ecommerce.vo.ProductVO;

public interface ProductService {

    ProductVO create(ProductDTO dto);

    ProductVO update(ProductDTO dto);

    void delete(Long id);

    ProductVO getById(Long id);

    PageVO<ProductVO> page(ProductQueryDTO query);
}
