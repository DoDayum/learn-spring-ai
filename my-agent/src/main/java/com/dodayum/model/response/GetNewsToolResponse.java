package com.dodayum.model.response;

import com.dodayum.model.dto.SerpapiResponseDTO;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 互联网查询信息工具返回题
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class GetNewsToolResponse {

    /**
     * 是否成功
     */
    private Boolean success;
    /**
     * 错误信息
     */
    private String errorMessage;
    /**
     * 数据
     */
    private List<SerpapiResponseDTO> data;

    public GetNewsToolResponse(List<SerpapiResponseDTO> data) {
        this.data = data;
        this.success = Boolean.TRUE;
    }

    public GetNewsToolResponse(String errorMessage) {
        this.errorMessage = errorMessage;
        this.success = Boolean.FALSE;
    }


}
