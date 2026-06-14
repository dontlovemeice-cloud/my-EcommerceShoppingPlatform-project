package com.ecommerce.controller;

import com.ecommerce.common.Result;
import com.ecommerce.dto.ProductDTO;
import com.ecommerce.dto.ProductQueryDTO;
import com.ecommerce.service.ProductService;
import com.ecommerce.vo.PageVO;
import com.ecommerce.vo.ProductVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Tag(name = "商品管理", description = "商品CRUD")
@RestController
@RequestMapping("/api/product")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;

    @Operation(summary = "新增商品")
    @PostMapping
    public Result<ProductVO> create(@Valid @RequestBody ProductDTO dto) {
        return Result.success(productService.create(dto));
    }

    @Operation(summary = "修改商品")
    @PutMapping
    public Result<ProductVO> update(@Valid @RequestBody ProductDTO dto) {
        return Result.success(productService.update(dto));
    }

    @Operation(summary = "删除商品")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@Parameter(description = "商品ID") @PathVariable Long id) {
        productService.delete(id);
        return Result.success("删除成功", null);
    }

    @Operation(summary = "查询商品详情")
    @GetMapping("/{id}")
    public Result<ProductVO> getById(@Parameter(description = "商品ID") @PathVariable Long id) {
        return Result.success(productService.getById(id));
    }

    @Operation(summary = "商品分页查询")
    @GetMapping("/page")
    public Result<PageVO<ProductVO>> page(ProductQueryDTO query) {
        return Result.success(productService.page(query));
    }
}
