package com.gym.util;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import org.springframework.http.client.JdkClientHttpRequestFactory;
import javax.net.ssl.SSLContext;
import javax.net.ssl.TrustManager;
import javax.net.ssl.X509TrustManager;
import java.net.ConnectException;
import java.net.SocketTimeoutException;
import java.net.http.HttpClient;
import java.security.cert.X509Certificate;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Component
public class DeepSeekClient {

    private final RestClient restClient;
    private final ObjectMapper objectMapper;

    @Value("${deepseek.api-key}")
    private String apiKey;

    @Value("${deepseek.model}")
    private String model;

    public DeepSeekClient(@Value("${deepseek.base-url}") String baseUrl, ObjectMapper objectMapper) {
        SSLContext sslContext = createTrustAllSslContext();
        HttpClient httpClient = HttpClient.newBuilder()
                .sslContext(sslContext)
                .build();
        this.restClient = RestClient.builder()
                .baseUrl(baseUrl)
                .requestFactory(new JdkClientHttpRequestFactory(httpClient))
                .build();
        this.objectMapper = objectMapper;
    }

    private static SSLContext createTrustAllSslContext() {
        try {
            TrustManager[] trustAll = new TrustManager[]{
                new X509TrustManager() {
                    public X509Certificate[] getAcceptedIssuers() { return new X509Certificate[0]; }
                    public void checkClientTrusted(X509Certificate[] certs, String authType) {}
                    public void checkServerTrusted(X509Certificate[] certs, String authType) {}
                }
            };
            SSLContext ctx = SSLContext.getInstance("TLS");
            ctx.init(null, trustAll, new java.security.SecureRandom());
            return ctx;
        } catch (Exception e) {
            throw new RuntimeException("Failed to create SSL context", e);
        }
    }

    public String chat(List<ChatMessage> messages) {
        return doChat(messages, true);
    }

    private String doChat(List<ChatMessage> messages, boolean retry) {
        String maskedKey = apiKey.length() > 8 ? apiKey.substring(0, 4) + "****" + apiKey.substring(apiKey.length() - 4) : "****";
        log.info("DeepSeek request: model={}, messagesCount={}, apiKey={}", model, messages.size(), maskedKey);

        ChatRequest request = new ChatRequest();
        request.setModel(model);
        request.setMessages(messages);
        request.setStream(false);

        try {
            String response = restClient.post()
                    .uri("/chat/completions")
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + apiKey)
                    .header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                    .body(request)
                    .retrieve()
                    .body(String.class);

            log.info("DeepSeek response: {}", response);
            return extractContent(response);

        } catch (Exception e) {
            log.error("DeepSeek API call failed: {}", e.getMessage(), e);
            if (retry && isRetryable(e)) {
                log.info("Retrying DeepSeek API call...");
                return doChat(messages, false);
            }
            if (isRetryable(e)) {
                return "AI 服务暂时不可用，请稍后重试。（网络连接异常）";
            }
            return "AI 服务异常，请联系管理员。";
        }
    }

    private boolean isRetryable(Exception e) {
        Throwable cause = e.getCause();
        if (cause == null) {
            cause = e;
        }
        return cause instanceof SocketTimeoutException
                || cause instanceof ConnectException
                || cause instanceof java.net.http.HttpTimeoutException
                || cause instanceof java.util.concurrent.TimeoutException;
    }

    private String extractContent(String responseBody) {
        try {
            JsonNode root = objectMapper.readTree(responseBody);
            JsonNode choices = root.get("choices");
            if (choices != null && choices.isArray() && choices.size() > 0) {
                JsonNode message = choices.get(0).get("message");
                if (message != null) {
                    String content = message.get("content").asText();
                    return content != null ? content : "AI 返回了空内容。";
                }
            }
            JsonNode error = root.get("error");
            if (error != null) {
                return "AI 返回错误: " + error.get("message").asText();
            }
            return "AI 响应格式异常。";
        } catch (Exception e) {
            log.error("Failed to parse DeepSeek response: {}", e.getMessage());
            return "AI 响应解析失败。";
        }
    }

    @Data
    public static class ChatRequest {
        private String model;
        private List<ChatMessage> messages;
        private boolean stream;
    }

    @Data
    public static class ChatMessage {
        private String role;
        private String content;

        public ChatMessage() {}

        public ChatMessage(String role, String content) {
            this.role = role;
            this.content = content;
        }
    }
}
