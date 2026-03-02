package org.example;

import org.apache.hc.client5.http.classic.methods.HttpPost;
import org.apache.hc.client5.http.config.RequestConfig;
import org.apache.hc.client5.http.impl.classic.CloseableHttpClient;
import org.apache.hc.client5.http.impl.classic.HttpClients;
import org.apache.hc.core5.http.ContentType;
import org.apache.hc.core5.http.io.entity.StringEntity;
import org.apache.hc.core5.http.io.HttpClientResponseHandler;
import org.apache.hc.core5.util.Timeout;

import java.io.IOException;

public class ApiClient {
    private static final String BASE_URL = "http://localhost:8080/endpoint";
    private final String apiKey;

    public ApiClient() {
        this("qazWSXedc");
    }

    public ApiClient(String apiKey) {
        this.apiKey = apiKey;
    }

    public String sendRequest(String token, String action) throws IOException {
        // Настройка таймаутов 5 секунд на соединение и 5 секунд на ожидание ответа
        RequestConfig config = RequestConfig.custom()
                .setConnectTimeout(Timeout.ofSeconds(5))
                .setResponseTimeout(Timeout.ofSeconds(5))
                .build();

        try (CloseableHttpClient client = HttpClients.custom()
                .setDefaultRequestConfig(config)
                .build()) {

            HttpPost post = new HttpPost(BASE_URL);
            post.setHeader("X-Api-Key", apiKey);
            post.setHeader("Content-Type", "application/x-www-form-urlencoded");
            post.setHeader("Accept", "application/json");

            String body = "token=" + token + "&action=" + action;
            post.setEntity(new StringEntity(body, ContentType.APPLICATION_FORM_URLENCODED));

            HttpClientResponseHandler<String> handler = response -> {
                String responseBody = new String(response.getEntity().getContent().readAllBytes());
                int status = response.getCode();
                if (status >= 200 && status < 300) {
                    return responseBody;
                } else {
                    System.out.println("Info: received status " + status + " with body: " + responseBody);
                    return responseBody;
                }
            };
            return client.execute(post, handler);
        }
    }
}