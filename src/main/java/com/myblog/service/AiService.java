package com.myblog.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.myblog.config.LlmProperties;
import com.myblog.model.Article;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;

@Service
public class AiService {
    private final LlmProperties llm;
    private final ArticleService articleService;
    private final RestTemplate rest = new RestTemplate();
    private final ObjectMapper mapper = new ObjectMapper();

    public AiService(LlmProperties llm, ArticleService articleService) {
        this.llm = llm;
        this.articleService = articleService;
    }

    /** W12/W13 共用同一套 prompt：大脑不变，只改变答案到达方式。 */
    private List<Map<String, String>> buildMessages(Article article) {
        String system = "You are MyBlog's writing helper. "
                + "Summarize the article clearly in a few sentences. "
                + "Use only the given content; do not invent facts.";

        String user = "Title: " + article.getTitle()
                + "\nContent: " + article.getContent();

        return List.of(
                Map.of("role", "system", "content", system),
                Map.of("role", "user", "content", user)
        );
    }

    /** W12：一次性返回完整摘要。 */
    public String summarize(Long articleId) {
        Article article = loadSummarizableArticle(articleId);

        Map<String, Object> request = Map.of(
                "model", llm.getModel(),
                "messages", buildMessages(article)
        );

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(llm.getApiKey());

        try {
            ResponseEntity<String> resp = rest.postForEntity(
                    llm.getBaseUrl() + "/chat/completions",
                    new HttpEntity<>(request, headers),
                    String.class
            );

            JsonNode root = mapper.readTree(resp.getBody());
            String summary = root.path("choices").path(0)
                    .path("message").path("content").asText("");

            if (summary.isBlank()) {
                throw new IllegalStateException("AI returned an empty summary");
            }
            return summary;
        } catch (HttpClientErrorException.Unauthorized e) {
            throw new IllegalStateException("AI key invalid or missing");
        } catch (HttpClientErrorException | HttpServerErrorException e) {
            throw new IllegalStateException("AI provider error: " + e.getStatusCode());
        } catch (IllegalStateException e) {
            throw e;
        } catch (Exception e) {
            throw new IllegalStateException("AI request failed: " + e.getMessage());
        }
    }

    /** W13：边从大模型读流式分片，边通过 SSE 立刻推给浏览器。 */
    public void streamSummarize(Long articleId, SseEmitter emitter) throws Exception {
        Article article = loadSummarizableArticle(articleId);

        Map<String, Object> request = Map.of(
                "model", llm.getModel(),
                "messages", buildMessages(article),
                "stream", true
        );

        HttpURLConnection conn = (HttpURLConnection)
                new URL(llm.getBaseUrl() + "/chat/completions").openConnection();

        try {
            conn.setRequestMethod("POST");
            conn.setRequestProperty("Content-Type", "application/json");
            conn.setRequestProperty("Authorization", "Bearer " + llm.getApiKey());
            conn.setDoOutput(true);

            try (OutputStream os = conn.getOutputStream()) {
                mapper.writeValue(os, request);
            }

            int code = conn.getResponseCode();
            if (code != 200) {
                throw new IllegalStateException("AI provider error: " + code);
            }

            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    if (!line.startsWith("data:")) {
                        continue;
                    }

                    String payload = line.substring(5).trim();
                    if ("[DONE]".equals(payload)) {
                        break;
                    }

                    JsonNode chunk = mapper.readTree(payload);
                    String piece = chunk.path("choices").path(0)
                            .path("delta").path("content").asText("");

                    if (!piece.isEmpty()) {
                        emitter.send(Map.of("text", piece));
                    }
                }
            }

            emitter.send(Map.of("done", true));
        } finally {
            conn.disconnect();
        }
    }

    /** 取真实文章并执行 W12/W13 共用护栏。 */
    Article loadSummarizableArticle(Long articleId) {
        Article article = articleService.getById(articleId);
        if (article == null) {
            throw new NoSuchElementException("article not found: " + articleId);
        }
        if (article.getContent() == null || article.getContent().isBlank()) {
            throw new IllegalStateException("没有可摘要的内容");
        }
        return article;
    }
}
