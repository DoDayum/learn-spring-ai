package com.dodayum.model.dto;

import lombok.Data;

@Data
public class SerpapiResponseDTO {

    /**
     * 标题
     */
    private String title;
    /**
     * 链接地址
     */
    private String link;
    /**
     * 摘要描述
     */
    private String snippet;

}
