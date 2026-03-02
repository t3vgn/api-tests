package org.example;

import com.github.tomakehurst.wiremock.client.WireMock;
import io.qameta.allure.Description;
import io.qameta.allure.Step;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

public class LoginTest extends BaseTest {

    private final ApiClient apiClient = new ApiClient();
    private final String validToken = "11111111111111111111111111111111";

    @Test
    @DisplayName("Успешный LOGIN")
    @Description("Проверяет, что при успешном ответе от /auth (200) приложение возвращает OK и вызывает внешний сервис с правильным токеном")
    void testLoginSuccess() throws Exception {
        //Настраиваем WireMock, чтобы /auth отвечал 200 для нашего токена
        mockAuthSuccess(validToken);

        //Отправляем запрос LOGIN
        String response = sendLoginRequest(validToken);

        //Проверяем, что ответ содержит result=OK
        verifyResponseOk(response);

        //Проверка, что внешний сервис получил ровно один запрос /auth с правильным токеном
        verifyAuthCalled(validToken, 1);
    }

    @Step("Отправить запрос LOGIN с токеном {token}")
    private String sendLoginRequest(String token) throws Exception {
        return apiClient.sendRequest(token, "LOGIN");
    }

    @Step("Проверить, что ответ содержит result=OK")
    private void verifyResponseOk(String response) throws Exception {
        assertEquals("OK", ResponseParser.getResult(response), "Result должен быть OK");
    }

    @Step("Проверить, что внешний сервис получил {times} вызов(ов) /auth с токеном {token}")
    private void verifyAuthCalled(String token, int times) {
        // Используем WireMock.verify для проверки количества запросов
        WireMock.verify(times, WireMock.postRequestedFor(WireMock.urlEqualTo("/auth"))
                .withRequestBody(WireMock.containing("token=" + token)));
    }
}