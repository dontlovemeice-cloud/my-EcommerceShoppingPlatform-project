package com.ecommerce.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
@Schema(description = "AI生成商品结果")
public class AiGenerateVO {

    @Schema(description = "商品名称")
    private String name;

    @Schema(description = "建议最低价")
    private BigDecimal minPrice;

    @Schema(description = "建议最高价")
    private BigDecimal maxPrice;

    @Schema(description = "商品描述")
    private String description;

    @Schema(description = "卖点信息")
    private List<String> sellingPoints;
}
