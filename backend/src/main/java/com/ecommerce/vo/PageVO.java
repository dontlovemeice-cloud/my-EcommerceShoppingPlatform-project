package com.ecommerce.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

@Data
@Schema(description = "分页结果")
public class PageVO<T> {

    @Schema(description = "总记录数")
    private Long total;

    @Schema(description = "当前页")
    private Integer pageNum;

    @Schema(description = "每页数量")
    private Integer pageSize;

    @Schema(description = "数据列表")
    private List<T> list;

    public static <T> PageVO<T> of(Long total, Integer pageNum, Integer pageSize, List<T> list) {
        PageVO<T> page = new PageVO<>();
        page.setTotal(total);
        page.setPageNum(pageNum);
        page.setPageSize(pageSize);
        page.setList(list);
        return page;
    }
}
