package org.example;

import io.qameta.allure.Description;
import io.qameta.allure.Step;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

public class ValidationTest extends BaseTest {

    private final ApiClient apiClient = new ApiClient();
    private final String validToken = "44444444444444444444444444444444";

    @Test
    @DisplayName("Неверный API-ключ возвращает ERROR")
    @Description("Проверка, что при отправке запроса с неправильным ключом возвращается ошибка")
    void testInvalidApiKey() throws Exception {
        ApiClient invalidClient = new ApiClient("wrong-key");
        String response = invalidClient.sendRequest(validToken, "LOGIN");
        assertEquals("ERROR", ResponseParser.getResult(response), "Должен быть ERROR при неверном ключе");
        assertNotNull(ResponseParser.getMessage(response), "Message не должен быть null");
    }

    @Test
    @DisplayName("Токен слишком короткий (31 символ) возвращает ERROR")
    @Description("Проверка валидации длины токена: 31 символ недопустим")
    void testTokenTooShort() throws Exception {
        String shortToken = "1234567890123456789012345678901"; // 31 символ
        String response = apiClient.sendRequest(shortToken, "LOGIN");
        assertEquals("ERROR", ResponseParser.getResult(response));
        assertNotNull(ResponseParser.getMessage(response));
    }

    @Test
    @DisplayName("Токен слишком длинный (33 символа) возвращает ERROR")
    @Description("Проверка валидации длины токена: 33 символа недопустимы")
    void testTokenTooLong() throws Exception {
        String longToken = "123456789012345678901234567890123"; // 33 символа
        String response = apiClient.sendRequest(longToken, "LOGIN");
        assertEquals("ERROR", ResponseParser.getResult(response));
        assertNotNull(ResponseParser.getMessage(response));
    }

    @Test
    @DisplayName("Токен содержит строчные буквы (не hex) возвращает ERROR")
    @Description("Токен должен состоять только из 0-9 и A-F, строчные недопустимы")
    void testTokenLowercase() throws Exception {
        String lowerToken = "abcdefabcdefabcdefabcdefabcdef12"; // содержит строчные
        String response = apiClient.sendRequest(lowerToken, "LOGIN");
        assertEquals("ERROR", ResponseParser.getResult(response));
        assertNotNull(ResponseParser.getMessage(response));
    }

    @Test
    @DisplayName("Токен содержит недопустимые символы (G-Z) возвращает ERROR")
    @Description("Токен должен содержать только hex-символы")
    void testTokenInvalidChars() throws Exception {
        String invalidToken = "GGGGGGGGGGGGGGGGGGGGGGGGGGGGGGGG"; // G не hex
        String response = apiClient.sendRequest(invalidToken, "LOGIN");
        assertEquals("ERROR", ResponseParser.getResult(response));
        assertNotNull(ResponseParser.getMessage(response));
    }

    @Test
    @DisplayName("Отсутствует параметр token возвращает ERROR")
    @Description("Запрос с пустым token должен вызывать ошибку валидации")
    void testMissingToken() throws Exception {
        String response = apiClient.sendRequest("", "LOGIN");
        assertEquals("ERROR", ResponseParser.getResult(response));
        assertNotNull(ResponseParser.getMessage(response));
    }

    @Test
    @DisplayName("Отсутствует параметр action возвращает ERROR")
    @Description("Запрос с пустым action должен вызывать ошибку валидации")
    void testMissingAction() throws Exception {
        String response = apiClient.sendRequest(validToken, "");
        assertEquals("ERROR", ResponseParser.getResult(response));
        assertNotNull(ResponseParser.getMessage(response));
    }

    @Test
    @DisplayName("Неизвестное действие возвращает ERROR")
    @Description("Действие, не равное LOGIN/ACTION/LOGOUT, должно возвращать ошибку")
    void testUnknownAction() throws Exception {
        String response = apiClient.sendRequest(validToken, "UNKNOWN");
        assertEquals("ERROR", ResponseParser.getResult(response));
        assertNotNull(ResponseParser.getMessage(response));
    }
}