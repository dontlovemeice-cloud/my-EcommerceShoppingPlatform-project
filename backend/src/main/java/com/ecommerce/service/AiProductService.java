package com.ecommerce.service;

import com.ecommerce.dto.AiGenerateDTO;
import com.ecommerce.vo.AiGenerateVO;

public interface AiProductService {

    AiGenerateVO generate(AiGenerateDTO dto);
}
