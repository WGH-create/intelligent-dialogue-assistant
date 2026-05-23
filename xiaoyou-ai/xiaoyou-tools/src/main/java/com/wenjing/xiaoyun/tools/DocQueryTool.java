package com.wenjing.xiaoyun.tools;


import com.wenjing.xiaoyun.utils.DocKnowledgeBase;
import dev.langchain4j.agent.tool.Tool;
import dev.langchain4j.service.MemoryId;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class DocQueryTool {

    @Autowired
    private DocKnowledgeBase docKnowledgeBase;

    @Tool("从文档中查找答案，只返回精简的关键信息，不要返回长篇大论")
    public String queryDocContent(@MemoryId Long memoryId, String question) {
        try {
            String context = docKnowledgeBase.searchRelevantContent(memoryId,question, 3);
            if (context == null || context.isBlank()) {
                return "抱歉，上传的文档中未查询到与该问题相关的内容。";
            }
            // 限制工具返回长度，避免写入 Mongo 记忆后超出模型上下文或序列化失败
            if (context.length() > 2000) {
                context = context.substring(0, 2000) + "\n...(内容已截断)";
            }
            return "根据文档内容，相关信息如下：\n" + context;
        } catch (Exception e) {
            e.printStackTrace(); // 打印异常日志，方便排查
            log.error("Tool error", e);  // 打印完整堆栈
            return "查询文档时发生错误：" + e.getMessage() + "。请检查后端日志获取详细信息。";
        }
    }
}
