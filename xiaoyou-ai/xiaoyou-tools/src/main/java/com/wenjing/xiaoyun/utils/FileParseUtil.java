package com.wenjing.xiaoyun.utils;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDFormContentStream;
import org.apache.pdfbox.text.PDFTextStripper;
import org.apache.poi.xwpf.extractor.XWPFWordExtractor;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFParagraph;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;

public class FileParseUtil {

    public static String parseFile(MultipartFile file) {
        String filename = file.getOriginalFilename();
        if (filename == null) return "";
        String suffix = filename.substring(filename.lastIndexOf("."));

        try(InputStream inputStream = file.getInputStream()) {
            if(".pdf".equalsIgnoreCase(suffix)){
                return parsePdf(inputStream);
            }else if(".word".equalsIgnoreCase(suffix)){
                return parseWord(inputStream);
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        return "暂不支持该文件格式";
    }

    private static String parseWord(InputStream inputStream) {
       StringBuilder sb = new StringBuilder();
       try(XWPFDocument document = new XWPFDocument(inputStream)){
           for(XWPFParagraph extractor : document.getParagraphs()){
               sb.append(extractor.getText()).append("\n");
           }
       } catch (IOException e) {
           throw new RuntimeException(e);
       }
       return sb.toString();
    }

    private static String parsePdf(InputStream inputStream) {
       try(PDDocument document = PDDocument.load(inputStream)){
           PDFTextStripper stripper = new PDFTextStripper();
           return stripper.getText(document);

       } catch (IOException e) {
           throw new RuntimeException(e);
       }
    }
}
