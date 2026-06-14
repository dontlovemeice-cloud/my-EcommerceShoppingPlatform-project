package com.ecommerce.service.impl;

import com.ecommerce.dto.AiGenerateDTO;
import com.ecommerce.service.AiProductService;
import com.ecommerce.vo.AiGenerateVO;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

@Service
public class AiProductServiceImpl implements AiProductService {

    private static final Map<String, Template> TEMPLATES = Map.of(
            "手机", new Template("旗舰智能手机", new BigDecimal("1999"), new BigDecimal("9999"),
                    "高性能处理器，超长续航，专业影像系统",
                    List.of("5G全网通", "120Hz高刷屏", "5000mAh大电池", "AI智能拍照")),
            "电脑", new Template("高性能笔记本电脑", new BigDecimal("3999"), new BigDecimal("15999"),
                    "轻薄便携，强劲性能，适合办公与创作",
                    List.of("最新处理器", "16GB大内存", "512GB SSD", "高清护眼屏")),
            "服装", new Template("时尚休闲服饰", new BigDecimal("99"), new BigDecimal("899"),
                    "舒适面料，潮流设计，四季百搭",
                    List.of("优质面料", "舒适透气", "多色可选", "经典版型")),
            "耳机", new Template("无线降噪耳机", new BigDecimal("199"), new BigDecimal("2499"),
                    "主动降噪，HiFi音质，长续航",
                    List.of("主动降噪", "蓝牙5.3", "30小时续航", "舒适佩戴")),
            "鞋", new Template("运动休闲鞋", new BigDecimal("199"), new BigDecimal("1299"),
                    "缓震科技，透气舒适，时尚百搭",
                    List.of("缓震中底", "透气网面", "防滑大底", "轻便设计"))
    );

    @Override
    public AiGenerateVO generate(AiGenerateDTO dto) {
        String type = dto.getCategoryType().trim();
        Template template = TEMPLATES.entrySet().stream()
                .filter(e -> type.contains(e.getKey()) || e.getKey().contains(type))
                .map(Map.Entry::getValue)
                .findFirst()
                .orElse(new Template("精选优质商品", new BigDecimal("99"), new BigDecimal("9999"),
                        "高品质商品，性价比之选，用户好评如潮",
                        List.of("品质保证", "七天无理由退换", "全国包邮", "售后无忧")));

        ThreadLocalRandom random = ThreadLocalRandom.current();
        String[] brands = {"Pro", "Max", "Ultra", "Plus", "Lite", "Air"};
        String brand = brands[random.nextInt(brands.length)];
        String suffix = String.valueOf(random.nextInt(100, 999));

        AiGenerateVO vo = new AiGenerateVO();
        vo.setName(type + " " + template.namePrefix + " " + brand + " " + suffix);
        vo.setMinPrice(template.minPrice);
        vo.setMaxPrice(template.maxPrice);
        vo.setDescription(template.description + "，专为" + type + "爱好者打造。");
        vo.setSellingPoints(template.sellingPoints);
        return vo;
    }

    private record Template(String namePrefix, BigDecimal minPrice, BigDecimal maxPrice,
                            String description, List<String> sellingPoints) {
    }
}
