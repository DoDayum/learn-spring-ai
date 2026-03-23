package com.dodayum.model.response;

import com.alibaba.fastjson2.JSON;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class ChatResponse {

    /**
     * 会话id
     */
    String conversationId;
    /**
     * 上下文
     */
    String content;

    public String toString() {
        return JSON.toJSONString(this);
    }

}
