package com.ecommerce.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
@Schema(description = "AI商品生成请求")
public class AiGenerateDTO {

    @NotBlank(message = "商品类型不能为空")
    @Schema(description = "商品类型，如：手机、电脑、服装")
    private String categoryType;
}
