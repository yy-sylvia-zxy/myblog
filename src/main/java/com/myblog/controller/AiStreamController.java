package com.myblog.controller;

import com.myblog.service.AiService;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

@RestController
@RequestMapping("/ai")
public class AiStreamController {
    private final AiService aiService;

    public AiStreamController(AiService aiService) {
        this.aiService = aiService;
    }

    /**
     * GET /ai/articles/summarize/stream?articleId=3
     * 事件：多条 {"text":"..."}，最后一条 {"done":true}。
     */
    @GetMapping(value = "/articles/summarize/stream",
            produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter stream(@RequestParam Long articleId) {
        SseEmitter emitter = new SseEmitter(120_000L);

        Thread worker = new Thread(() -> {
            try {
                aiService.streamSummarize(articleId, emitter);
                emitter.complete();
            } catch (Exception e) {
                emitter.completeWithError(e);
            }
        }, "ai-sse-" + articleId);
        worker.setDaemon(true);
        worker.start();

        return emitter;
    }
}
