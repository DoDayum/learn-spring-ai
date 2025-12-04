package com.dodayum.model.response;

import lombok.Data;

import java.util.List;

@Data
public class ChatVO {

    private String conversationId;

    private List<ChatResponse> messages;

}
