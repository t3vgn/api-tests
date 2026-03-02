package org.example;

import io.qameta.allure.Description;
import io.qameta.allure.Step;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import com.github.tomakehurst.wiremock.client.WireMock;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class ActionTest extends BaseTest {

    private final ApiClient apiClient = new ApiClient();
    private final String validToken = "22222222222222222222222222222222";

    @Test
    @DisplayName("Успешный ACTION после LOGIN")
    @Description("После успешного LOGIN можно выполнить ACTION, внешний сервис /doAction вызывается и возвращает 200")
    void testActionAfterLogin() throws Exception {
        mockAuthSuccess(validToken);
        apiClient.sendRequest(validToken, "LOGIN");

        mockDoActionSuccess(validToken);
        String response = apiClient.sendRequest(validToken, "ACTION");

        verifyResponseOk(response);
        verifyDoActionCalled(validToken, 1);
    }

    @Test
    @DisplayName("ACTION без предварительного LOGIN")
    @Description("Если ACTION выполняется без LOGIN, приложение должно вернуть ERROR и не вызывать /doAction")
    void testActionWithoutLogin() throws Exception {
        mockDoActionSuccess(validToken);
        String response = apiClient.sendRequest(validToken, "ACTION");

        verifyResponseError(response);
        verifyDoActionCalled(validToken, 0);
    }

    @Step("Проверить, что ответ содержит result=OK")
    private void verifyResponseOk(String response) throws Exception {
        assertEquals("OK", ResponseParser.getResult(response), "Result должен быть OK");
    }

    @Step("Проверить, что ответ содержит result=ERROR и сообщение")
    private void verifyResponseError(String response) throws Exception {
        assertEquals("ERROR", ResponseParser.getResult(response), "Result должен быть ERROR");
        String message = ResponseParser.getMessage(response);
        assert message != null && !message.isEmpty() : "Message не должно быть пустым";
    }

    @Step("Проверить, что внешний сервис получил {times} вызов(ов) /doAction с токеном {token}")
    private void verifyDoActionCalled(String token, int times) {
        WireMock.verify(times, WireMock.postRequestedFor(WireMock.urlEqualTo("/doAction"))
                .withRequestBody(WireMock.containing("token=" + token)));
    }
}