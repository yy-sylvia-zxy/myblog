package com.myblog.controller;

import com.myblog.dto.Result;
import com.myblog.service.AiService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/ai")
public class AiController {
    private final AiService aiService;

    public AiController(AiService aiService) {
        this.aiService = aiService;
    }

    @PostMapping("/articles/summarize")
    public Result<Map<String, String>> summarize(@RequestBody Map<String, Long> body) {
        Long articleId = body.get("articleId");
        String summary = aiService.summarize(articleId);
        return Result.ok(Map.of("summary", summary));
    }
}
