package com.ecommerce.service.impl;

import com.ecommerce.common.RedisConstants;
import com.ecommerce.common.ResultCode;
import com.ecommerce.dto.ProductDTO;
import com.ecommerce.dto.ProductQueryDTO;
import com.ecommerce.entity.Product;
import com.ecommerce.exception.BusinessException;
import com.ecommerce.mapper.ProductMapper;
import com.ecommerce.service.ProductService;
import com.ecommerce.utils.BeanConvertUtils;
import com.ecommerce.vo.PageVO;
import com.ecommerce.vo.ProductVO;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ProductServiceImpl implements ProductService {

    private final ProductMapper productMapper;
    private final RedisTemplate<String, Object> redisTemplate;

    @Override
    public ProductVO create(ProductDTO dto) {
        Product product = new Product();
        BeanUtils.copyProperties(dto, product);
        productMapper.insert(product);
        clearProductListCache();
        return BeanConvertUtils.toProductVO(product);
    }

    @Override
    public ProductVO update(ProductDTO dto) {
        if (dto.getId() == null) {
            throw new BusinessException(ResultCode.PARAM_ERROR);
        }
        Product existing = productMapper.selectById(dto.getId());
        if (existing == null) {
            throw new BusinessException(ResultCode.PRODUCT_NOT_FOUND);
        }

        Product product = new Product();
        BeanUtils.copyProperties(dto, product);
        productMapper.update(product);
        evictProductCache(dto.getId());
        clearProductListCache();
        return getById(dto.getId());
    }

    @Override
    public void delete(Long id) {
        Product existing = productMapper.selectById(id);
        if (existing == null) {
            throw new BusinessException(ResultCode.PRODUCT_NOT_FOUND);
        }
        productMapper.deleteById(id);
        evictProductCache(id);
        clearProductListCache();
    }

    @Override
    public ProductVO getById(Long id) {
        String cacheKey = RedisConstants.PRODUCT_DETAIL_PREFIX + id;
        Object cached = redisTemplate.opsForValue().get(cacheKey);
        if (cached instanceof ProductVO) {
            return (ProductVO) cached;
        }

        Product product = productMapper.selectById(id);
        if (product == null) {
            throw new BusinessException(ResultCode.PRODUCT_NOT_FOUND);
        }
        ProductVO vo = BeanConvertUtils.toProductVO(product);
        redisTemplate.opsForValue().set(cacheKey, vo, RedisConstants.PRODUCT_CACHE_TTL, TimeUnit.SECONDS);
        return vo;
    }

    @Override
    public PageVO<ProductVO> page(ProductQueryDTO query) {
        String keyword = StringUtils.hasText(query.getKeyword()) ? query.getKeyword() : "";
        Long categoryId = query.getCategoryId();
        int pageNum = query.getPageNum() != null && query.getPageNum() > 0 ? query.getPageNum() : 1;
        int pageSize = query.getPageSize() != null && query.getPageSize() > 0 ? query.getPageSize() : 10;

        String cacheKey = RedisConstants.PRODUCT_LIST_PREFIX + pageNum + ":" + pageSize + ":" + keyword + ":" + categoryId;
        Object cached = redisTemplate.opsForValue().get(cacheKey);
        if (cached instanceof PageVO) {
            @SuppressWarnings("unchecked")
            PageVO<ProductVO> pageVO = (PageVO<ProductVO>) cached;
            return pageVO;
        }

        int offset = (pageNum - 1) * pageSize;
        List<Product> products = productMapper.selectPage(keyword, categoryId, offset, pageSize);
        long total = productMapper.countPage(keyword, categoryId);
        List<ProductVO> list = products.stream()
                .map(BeanConvertUtils::toProductVO)
                .collect(Collectors.toList());

        PageVO<ProductVO> pageVO = PageVO.of(total, pageNum, pageSize, list);
        redisTemplate.opsForValue().set(cacheKey, pageVO, RedisConstants.PRODUCT_LIST_CACHE_TTL, TimeUnit.SECONDS);
        return pageVO;
    }

    private void evictProductCache(Long id) {
        redisTemplate.delete(RedisConstants.PRODUCT_DETAIL_PREFIX + id);
    }

    private void clearProductListCache() {
        Set<String> keys = redisTemplate.keys(RedisConstants.PRODUCT_LIST_PREFIX + "*");
        if (keys != null && !keys.isEmpty()) {
            redisTemplate.delete(keys);
        }
    }
}
