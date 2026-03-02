package org.example;

import io.qameta.allure.Description;
import io.qameta.allure.Step;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import com.github.tomakehurst.wiremock.client.WireMock;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

public class NegativeLoginTest extends BaseTest {

    private final ApiClient apiClient = new ApiClient();
    private final String validToken = "11111111111111111111111111111111";

    @Test
    @DisplayName("Негативный LOGIN: внешний сервис отвечает ошибкой 500")
    @Description("При ответе внешнего сервиса /auth с кодом 500, приложение должно вернуть ERROR с сообщением")
    void testLoginAuthFailure() throws Exception {
        mockAuthFailure(validToken, 500);

        String response = sendLoginRequest(validToken);

        verifyResponseError(response);
        verifyAuthCalled(validToken, 1);
    }

    @Step("Отправить запрос LOGIN с токеном {token}")
    private String sendLoginRequest(String token) throws Exception {
        return apiClient.sendRequest(token, "LOGIN");
    }

    @Step("Проверить, что ответ содержит result=ERROR и сообщение об ошибке")
    private void verifyResponseError(String response) throws Exception {
        assertEquals("ERROR", ResponseParser.getResult(response), "Result должен быть ERROR");
        String message = ResponseParser.getMessage(response);
        assertNotNull(message, "Message не должно быть null");
        assert !message.isEmpty() : "Message не должно быть пустым";
    }

    @Step("Проверить, что внешний сервис получил {times} вызов(ов) /auth с токеном {token}")
    private void verifyAuthCalled(String token, int times) {
        WireMock.verify(times, WireMock.postRequestedFor(WireMock.urlEqualTo("/auth"))
                .withRequestBody(WireMock.containing("token=" + token)));
    }
}