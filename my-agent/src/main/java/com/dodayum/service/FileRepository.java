package com.dodayum.service;

import org.springframework.core.io.Resource;

public interface FileRepository {
    void save(String chatId, Resource resource) throws Exception;

    Resource getFileByChatId(String chatId);
}
