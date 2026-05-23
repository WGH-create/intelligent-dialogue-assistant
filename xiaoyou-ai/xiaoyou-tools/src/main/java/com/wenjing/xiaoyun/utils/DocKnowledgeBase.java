package com.wenjing.xiaoyun.utils;

import dev.langchain4j.data.document.Document;
import dev.langchain4j.data.document.DocumentSplitter;
import dev.langchain4j.data.document.splitter.DocumentSplitters;
import dev.langchain4j.data.embedding.Embedding;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.model.embedding.onnx.allminilml6v2q.AllMiniLmL6V2QuantizedEmbeddingModel;
import dev.langchain4j.store.embedding.EmbeddingMatch;
import dev.langchain4j.store.embedding.EmbeddingSearchRequest;
import dev.langchain4j.store.embedding.EmbeddingSearchResult;
import dev.langchain4j.store.embedding.EmbeddingStore;
import dev.langchain4j.store.embedding.inmemory.InMemoryEmbeddingStore;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

@Component
public class DocKnowledgeBase {
    // 关键：每个用户（memoryId）独立知识库
   // private final Map<Long, InMemoryEmbeddingStore<TextSegment>> userStores = new ConcurrentHashMap<>();
   // private final AllMiniLmL6V2QuantizedEmbeddingModel embeddingModel = new AllMiniLmL6V2QuantizedEmbeddingModel();

    // 改为存储每个用户的独立模型
    private final Map<Long, AllMiniLmL6V2QuantizedEmbeddingModel> userModels = new ConcurrentHashMap<>();
    private final Map<Long, InMemoryEmbeddingStore<TextSegment>> userStores = new ConcurrentHashMap<>();

    private AllMiniLmL6V2QuantizedEmbeddingModel getModel(Long memoryId) {
        return userModels.computeIfAbsent(memoryId, id -> new AllMiniLmL6V2QuantizedEmbeddingModel());
    }

    // 获取当前用户的知识库
    private InMemoryEmbeddingStore<TextSegment> getStore(Long memoryId) {
        if (memoryId == null) {
            throw new IllegalArgumentException("memoryId cannot be null");
        }
        return userStores.computeIfAbsent(memoryId, id -> new InMemoryEmbeddingStore<>());
    }

    // 上传文档 → 绑定用户
    public synchronized void addDocument(Long memoryId, String content) {
        var model = getModel(memoryId);
        var store = getStore(memoryId);
        Document doc = Document.from(content);
        var segments = DocumentSplitters.recursive(300, 50).split(doc);
        //var embeddings = embeddingModel.embedAll(segments).content();
        var embeddings = model.embedAll(segments).content();
        store.addAll(embeddings, segments);
    }

    // 查询文档 → 绑定用户
    public String searchRelevantContent(Long memoryId, String question, int topN) {
        var model = getModel(memoryId);
        try {
            var store = getStore(memoryId);
//            Embedding embedding = embeddingModel.embed(question).content();
            Embedding embedding = model.embed(question).content();

            var request = EmbeddingSearchRequest.builder()
                    .queryEmbedding(embedding)
                    .maxResults(topN)
                    .build();

            var matches = store.search(request).matches();

            return matches.stream()
                    .map(EmbeddingMatch::embedded)
                    .map(TextSegment::text)
                    .limit(2)       // 只返回2条，防止过长
                    .collect(Collectors.joining("\n\n"));

        } catch (Exception e) {
            return "";
        }
    }

    // 清空当前用户文档
    public void clear(Long memoryId) {
        userStores.remove(memoryId);
    }
}
