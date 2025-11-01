package com.dodayum.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/ai/history")
public class ChatHistoryController {

    @GetMapping("/{type}")
    public String chatHistory(@PathVariable String type) {
return null;
    }

    @GetMapping("/{type}/{chatId}")
    public String chatHistory(@PathVariable String type, @PathVariable String chatId) {
return null;
    }

}
