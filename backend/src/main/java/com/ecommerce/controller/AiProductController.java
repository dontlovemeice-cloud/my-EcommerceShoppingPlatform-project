package com.ecommerce.controller;

import com.ecommerce.common.Result;
import com.ecommerce.dto.AiGenerateDTO;
import com.ecommerce.service.AiProductService;
import com.ecommerce.vo.AiGenerateVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "AI商品生成", description = "模拟AI生成商品信息")
@RestController
@RequestMapping("/api/product/ai")
@RequiredArgsConstructor
public class AiProductController {

    private final AiProductService aiProductService;

    @Operation(summary = "AI生成商品信息")
    @PostMapping("/generate")
    public Result<AiGenerateVO> generate(@Valid @RequestBody AiGenerateDTO dto) {
        return Result.success(aiProductService.generate(dto));
    }
}
