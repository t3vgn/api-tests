package org.example;

import io.qameta.allure.Description;
import io.qameta.allure.Step;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import com.github.tomakehurst.wiremock.client.WireMock;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class LogoutTest extends BaseTest {

    private final ApiClient apiClient = new ApiClient();
    private final String validToken = "33333333333333333333333333333333";

    @Test
    @DisplayName("LOGOUT и последующий ACTION")
    @Description("После успешного LOGIN и LOGOUT, ACTION с тем же токеном должен вернуть ERROR и не вызывать /doAction")
    void testLogoutThenAction() throws Exception {
        mockAuthSuccess(validToken);
        apiClient.sendRequest(validToken, "LOGIN");

        String logoutResponse = apiClient.sendRequest(validToken, "LOGOUT");
        verifyResponseOk(logoutResponse); // LOGOUT должен вернуть OK

        mockDoActionSuccess(validToken);
        String actionResponse = apiClient.sendRequest(validToken, "ACTION");

        verifyResponseError(actionResponse);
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