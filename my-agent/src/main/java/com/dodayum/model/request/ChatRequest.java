package com.dodayum.model.request;

import lombok.Data;

@Data
public class ChatRequest {

    /**
     * 会话id
     */
    private String conversationId;
    /**
     * 上下文
     */
    private String text;

}
