package com.wenjing.xiaoyun.tools;

import dev.langchain4j.agent.tool.Tool;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;

@Component
public class TranslateTool {
    private static final String API_URL = "https://fanyi-api.baidu.com/api/trans/vip/translate";
    private final RestTemplate restTemplate = new RestTemplate();

    @Tool("将用户输入的文本翻译成指定语言，默认翻译成中文")
    public String translate(String text, String targetLang) {
        // 实际项目中替换为真实API调用
        Map<String, String> params = new HashMap<>();
        params.put("q", text);
        params.put("target", targetLang == null ? "zh" : targetLang);
        return restTemplate.postForObject(API_URL, params, String.class);
    }
}
