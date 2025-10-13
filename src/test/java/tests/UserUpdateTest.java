package tests;

import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.junit5.AllureJunit5;
import io.restassured.response.Response;
import models.User;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import steps.UserSteps;
import utils.BaseTest;
import utils.UserGenerator;

@ExtendWith(AllureJunit5.class)
@Epic("Stellar Burgers API")
@Feature("Обновление данных пользователя")
@DisplayName("Тесты для ручки обновления данных пользователя")
public class UserUpdateTest extends BaseTest {

    private User originalUser;
    private String accessToken;
    private User secondUser;
    private String secondUserToken;

    @BeforeEach
    public void setUp() {
        super.setUp();

        // Создаем основного пользователя для тестов
        originalUser = UserGenerator.getRandomUser();
        Response createResponse = UserSteps.createUser(originalUser);
        accessToken = UserSteps.getAccessToken(createResponse);

        // Создаем второго пользователя для теста с конфликтом email
        secondUser = UserGenerator.getRandomUser();
        Response secondUserResponse = UserSteps.createUser(secondUser);
        secondUserToken = UserSteps.getAccessToken(secondUserResponse);
    }

    @AfterEach
    public void cleanUp() {
        // Удаляем обоих пользователей
        if (accessToken != null) {
            Response deleteResponse = UserSteps.deleteUser(accessToken);
            UserSteps.checkUserDeletedSuccessfully(deleteResponse);
        }
        if (secondUserToken != null) {
            Response deleteResponse = UserSteps.deleteUser(secondUserToken);
            UserSteps.checkUserDeletedSuccessfully(deleteResponse);
        }
    }

    @Test
    @DisplayName("Обновление email пользователя с авторизацией")
    public void updateUserEmailWithAuthSuccess() {
        User updatedUser = UserGenerator.getUpdatedEmail(originalUser);

        Response updateResponse = UserSteps.updateUserWithAuth(updatedUser, accessToken);

        UserSteps.checkUserUpdateSuccess(updateResponse, updatedUser);
    }

    @Test
    @DisplayName("Обновление имени пользователя с авторизацией")
    public void updateUserNameWithAuthSuccess() {
        User updatedUser = UserGenerator.getUpdatedName(originalUser);

        Response updateResponse = UserSteps.updateUserWithAuth(updatedUser, accessToken);

        UserSteps.checkUserUpdateSuccess(updateResponse, updatedUser);
    }

    @Test
    @DisplayName("Обновление пароля пользователя с авторизацией")
    public void updateUserPasswordWithAuthSuccess() {
        User updatedUser = UserGenerator.getUpdatedPassword(originalUser);

        Response updateResponse = UserSteps.updateUserWithAuth(updatedUser, accessToken);

        UserSteps.checkUserUpdateSuccess(updateResponse, updatedUser);
    }

    @Test
    @DisplayName("Обновление всех полей пользователя с авторизацией")
    public void updateAllUserFieldsWithAuthSuccess() {
        User updatedUser = UserGenerator.getUpdatedAllFields();

        Response updateResponse = UserSteps.updateUserWithAuth(updatedUser, accessToken);

        UserSteps.checkUserUpdateSuccess(updateResponse, updatedUser);

        accessToken = UserSteps.getAccessToken(updateResponse);
    }

    @Test
    @DisplayName("Обновление email без авторизации")
    public void updateUserEmailWithoutAuthError() {
        User updatedUser = UserGenerator.getUpdatedEmail(originalUser);

        Response updateResponse = UserSteps.updateUserWithoutAuth(updatedUser);

        UserSteps.checkUpdateUnauthorizedError(updateResponse);
    }

    @Test
    @DisplayName("Обновление имени без авторизации")
    public void updateUserNameWithoutAuthError() {
        User updatedUser = UserGenerator.getUpdatedName(originalUser);

        Response updateResponse = UserSteps.updateUserWithoutAuth(updatedUser);

        UserSteps.checkUpdateUnauthorizedError(updateResponse);
    }

    @Test
    @DisplayName("Обновление пароля без авторизации")
    public void updateUserPasswordWithoutAuthError() {
        User updatedUser = UserGenerator.getUpdatedPassword(originalUser);

        Response updateResponse = UserSteps.updateUserWithoutAuth(updatedUser);

        UserSteps.checkUpdateUnauthorizedError(updateResponse);
    }

    @Test
    @DisplayName("Обновление на существующий email")
    public void updateUserWithExistingEmailError() {
        // Пытаемся обновить email первого пользователя на email второго пользователя
        User userWithExistingEmail = UserGenerator.getUserWithExistingEmail(secondUser.getEmail());

        Response updateResponse = UserSteps.updateUserWithAuth(userWithExistingEmail, accessToken);

        UserSteps.checkUpdateEmailConflictError(updateResponse);
    }
}