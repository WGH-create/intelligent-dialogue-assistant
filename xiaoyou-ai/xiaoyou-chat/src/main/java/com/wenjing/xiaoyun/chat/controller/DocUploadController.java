package com.wenjing.xiaoyun.chat.controller;

import com.wenjing.xiaoyun.utils.DocKnowledgeBase;
import com.wenjing.xiaoyun.utils.FileParseUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/doc")
public class DocUploadController {

    @Autowired
    private DocKnowledgeBase docKnowledgeBase;

    @PostMapping("/upload")
    public String uploadDoc(@RequestParam("file") MultipartFile file,
                            @RequestParam Long memoryId) {
        try {
            String parsedFile = FileParseUtil.parseFile(file);
            if(parsedFile.startsWith("暂不支持不支持该文件上传")){
                return parsedFile;
            }
            docKnowledgeBase.addDocument(memoryId,parsedFile);
            return "文件解析完成，已载入知识库，可以开始提问";
        } catch (Exception e) {
            return "文件上传解析失败：" + e.getMessage();
        }
    }

    @PostMapping("/clear")
    public String clearDoc(@RequestParam Long memoryId) {
        docKnowledgeBase.clear(memoryId);
        return "知识库已清空";
    }
}
