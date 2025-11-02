package com.dodayum.controller;

import com.dodayum.entity.vo.MessageVO;
import com.dodayum.repository.ChatHistoryRepository;
import jakarta.annotation.Resource;
import org.springframework.ai.chat.messages.Message;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;

/**
 * 01- 对话记录存储与查询
 */
@RestController
@RequestMapping("/ai/history")
public class ChatHistoryController {

    @Resource
    private ChatHistoryRepository chatHistoryRepository;

    @GetMapping("/{type}")
    public List<String> chatHistory(@PathVariable("type") String type) {
        return chatHistoryRepository.getChatIds(type);
    }

    @GetMapping("/{type}/{chatId}")
    public List<MessageVO> chatHistory(@PathVariable("type") String type, @PathVariable("chatId") String chatId) {
        List<Message> responseData = chatHistoryRepository.getChatMessage(type, chatId);
        List<MessageVO> response = new ArrayList<>();
        responseData.forEach(data -> {
            MessageVO vo = new MessageVO(data);
            response.add(vo);
        });
        return response;
    }

}
