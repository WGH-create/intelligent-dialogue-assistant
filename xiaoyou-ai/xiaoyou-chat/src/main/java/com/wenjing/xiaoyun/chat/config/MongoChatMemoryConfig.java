package com.wenjing.xiaoyun.chat.config;

import com.wenjing.xiaoyun.common.entity.ChatMessages;
import dev.langchain4j.data.message.ChatMessage;
import dev.langchain4j.data.message.ChatMessageDeserializer;
import dev.langchain4j.data.message.ChatMessageSerializer;
import dev.langchain4j.store.memory.chat.ChatMemoryStore;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Component;

import java.util.LinkedList;
import java.util.List;

/**
 * Mongo 持久化聊天记忆
 */
@Slf4j
@Component
public class MongoChatMemoryConfig implements ChatMemoryStore {
    private final MongoTemplate mongoTemplate;

    public MongoChatMemoryConfig(MongoTemplate mongoTemplate) {
        this.mongoTemplate = mongoTemplate;
    }

    private Long normalizeMemoryId(Object memoryId) {
        if (memoryId == null) {
            throw new IllegalArgumentException("memoryId cannot be null");
        }
        if (memoryId instanceof Long id) {
            return id;
        }
        if (memoryId instanceof Number number) {
            return number.longValue();
        }
        return Long.valueOf(memoryId.toString());
    }

    @Override
    public List<ChatMessage> getMessages(Object memoryId) {
        Long id = normalizeMemoryId(memoryId);
        try {
            Criteria criteria = Criteria.where("memoryId").is(id);
            ChatMessages chatMessages = mongoTemplate.findOne(new Query(criteria), ChatMessages.class);
            if (chatMessages == null || chatMessages.getContent() == null || chatMessages.getContent().isBlank()) {
                return new LinkedList<>();
            }
            return ChatMessageDeserializer.messagesFromJson(chatMessages.getContent());
        } catch (Exception e) {
            log.error("读取聊天记忆失败 memoryId={}，将清空该会话记忆后重试", id, e);
            try {
                deleteMessages(id);
            } catch (Exception ex) {
                log.warn("清空损坏记忆失败 memoryId={}", id, ex);
            }
            return new LinkedList<>();
        }
    }

    @Override
    public void updateMessages(Object memoryId, List<ChatMessage> messages) {
        Long id = normalizeMemoryId(memoryId);
        try {
            Criteria criteria = Criteria.where("memoryId").is(id);
            Query query = new Query(criteria);
            Update update = new Update();
            update.set("memoryId", id);
            update.set("content", ChatMessageSerializer.messagesToJson(messages));
            mongoTemplate.upsert(query, update, ChatMessages.class);
        } catch (Exception e) {
            // 流式响应可能已提交，此处不能再抛异常，否则触发 ErrorMvc "response already committed"
            log.error("保存聊天记忆失败 memoryId={}，本轮对话内容可能无法用于下一轮", id, e);
        }
    }

    @Override
    public void deleteMessages(Object memoryId) {
        Long id = normalizeMemoryId(memoryId);
        Criteria criteria = Criteria.where("memoryId").is(id);
        mongoTemplate.remove(new Query(criteria), ChatMessages.class);
    }
}
