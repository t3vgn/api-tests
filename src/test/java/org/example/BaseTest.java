package org.example;

import com.github.tomakehurst.wiremock.WireMockServer;
import com.github.tomakehurst.wiremock.client.WireMock;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;

import static com.github.tomakehurst.wiremock.core.WireMockConfiguration.options;

public abstract class BaseTest {

    protected static WireMockServer wireMockServer;
    @BeforeAll
    static void startWireMock() {
        // Создаём сервер на порту 8888
        wireMockServer = new WireMockServer(options().port(8888));
        wireMockServer.start();               // Запускаем
        WireMock.configureFor("localhost", 8888); // Настраиваем клиент WireMock для работы с этим сервером
    }

    @AfterEach
    void resetWireMock() {
        wireMockServer.resetAll();
    }

    @AfterAll
    static void stopWireMock() {
        wireMockServer.stop();
    }

    /**
     * Настройка успешного ответа от /auth для конкретного токена.
     */
    protected void mockAuthSuccess(String token) {
        WireMock.stubFor(WireMock.post("/auth")
                .withRequestBody(WireMock.containing("token=" + token))
                .willReturn(WireMock.aResponse()
                        .withStatus(200)));
    }

    /**
     * Настройка неуспешного ответа от /auth для конкретного токена.
     */
    protected void mockAuthFailure(String token, int statusCode) {
        WireMock.stubFor(WireMock.post("/auth")
                .withRequestBody(WireMock.containing("token=" + token))
                .willReturn(WireMock.aResponse()
                        .withStatus(statusCode)));
    }

    /**
     * Успешный ответ от /doAction.
     */
    protected void mockDoActionSuccess(String token) {
        WireMock.stubFor(WireMock.post("/doAction")
                .withRequestBody(WireMock.containing("token=" + token))
                .willReturn(WireMock.aResponse()
                        .withStatus(200)));
    }

    /**
     * Неуспешный ответ от /doAction.
     */
    protected void mockDoActionFailure(String token, int statusCode) {
        WireMock.stubFor(WireMock.post("/doAction")
                .withRequestBody(WireMock.containing("token=" + token))
                .willReturn(WireMock.aResponse()
                        .withStatus(statusCode)));
    }
}