package com.eliyat.rag_app_pdf.controller;

import com.eliyat.rag_app_pdf.service.RagService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;


import java.io.IOException;
import java.util.Map;

@RestController
@RequestMapping("/api/rag")
public class RagController {

    private final RagService ragService;

    public RagController(RagService ragService){
        this.ragService = ragService;
    }

    // Upload PDF
    @PostMapping("/upload")
    public ResponseEntity<String> uploadPdf(@RequestParam("file")MultipartFile file) throws IOException {

        if(file.isEmpty()){
            return ResponseEntity.badRequest()
                    .body("Please upload a PDF file");
        }

        if(!file.getOriginalFilename()
                .toLowerCase()
                .endsWith(".pdf")){
            return ResponseEntity.badRequest()
                    .body("Only PDF files are allowed");
        }

        String result = ragService.uploadPdf(file);

        return ResponseEntity.ok(result);

    }

    // Chat with uploaded PDF
    @PostMapping("/chat")
    public ResponseEntity<Map<String, String>> chat(@RequestBody Map<String, String> request){

        String question = request.get("question");

        if(question ==  null || question.isBlank()){
            return ResponseEntity.badRequest().build();
        }

        Map<String, String> response = ragService.chat(question);

        return ResponseEntity.ok(response);
    }
}
