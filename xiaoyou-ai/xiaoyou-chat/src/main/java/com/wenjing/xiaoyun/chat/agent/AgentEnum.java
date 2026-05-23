package com.wenjing.xiaoyun.chat.agent;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @author jiangshizhang
 * @version 1.0
 * @description: 智能体枚举
 * @date 2025/7/22 11:35
 */
@Getter
@AllArgsConstructor
public enum AgentEnum {
    XIAO_YUN_AGENT("小云智能体", "xiaoYunChatAssistant"),
    ;
    private final String name;
    private final String vale;


}
