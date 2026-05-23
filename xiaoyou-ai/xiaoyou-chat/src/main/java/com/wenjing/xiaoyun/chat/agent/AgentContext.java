package com.wenjing.xiaoyun.chat.agent;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

/**
 * 智能体上下文
 */
@Service
@Slf4j
public class AgentContext {
    private final XiaoYunChatAssistant xiaoYunChatAssistant;

    public AgentContext(XiaoYunChatAssistant xiaoYunChatAssistant) {
        this.xiaoYunChatAssistant = xiaoYunChatAssistant;
    }

    public Flux<String> chat(String name, Long memoryId, String userMessage) {
        Flux<String> flux;
        switch (name) {
            case "xiaoYunChatAssistant":
                flux = xiaoYunChatAssistant.chat(memoryId, userMessage);
                break;
            default:
                flux = Flux.error(new RuntimeException("无对应智能体"));
        }
        return flux.onErrorResume(e -> {
            log.error("对话流异常 memoryId={} message={}", memoryId, userMessage, e);
            String msg = e.getMessage() != null ? e.getMessage() : "系统繁忙，请稍后再试";
            return Flux.just("\n\n[对话异常] " + msg);
        });
    }
}
