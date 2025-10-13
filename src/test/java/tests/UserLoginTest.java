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

import static org.hamcrest.Matchers.*;

@ExtendWith(AllureJunit5.class)
@Epic("Stellar Burgers API")
@Feature("Логин пользователя")
@DisplayName("Тесты для ручки логина пользователя")
public class UserLoginTest extends BaseTest {

    private User existingUser;
    private String accessToken;

    @BeforeEach
    public void setUp() {
        super.setUp();

        // Создаем пользователя для тестов
        existingUser = UserGenerator.getRandomUser();
        Response createResponse = UserSteps.createUser(existingUser);
        accessToken = UserSteps.getAccessToken(createResponse);
    }

    @AfterEach
    public void cleanUp() {
        // Удаляем пользователя
        if (accessToken != null) {
            Response deleteResponse = UserSteps.deleteUser(accessToken);
            UserSteps.checkUserDeletedSuccessfully(deleteResponse);
        }
    }

    @Test
    @DisplayName("Успешный логин с валидными credentials")
    public void loginWithValidCredentialsSuccess() {

        User loginUser = new User(existingUser.getEmail(), existingUser.getPassword(), null);

        Response loginResponse = UserSteps.loginUser(loginUser);

        UserSteps.checkLoginSuccess(loginResponse, existingUser);
    }

    @Test
    @DisplayName("Логин с неверным паролем")
    public void loginWithWrongPasswordError() {
        User userWithWrongPassword = UserGenerator.getUserWithWrongPassword(existingUser);

        Response loginResponse = UserSteps.loginUser(userWithWrongPassword);

        UserSteps.checkLoginError(loginResponse);
    }

    @Test
    @DisplayName("Логин с неверным email")
    public void loginWithWrongEmailError() {
        User nonExistentUser = UserGenerator.getRandomUserForLogin();

        Response loginResponse = UserSteps.loginUser(nonExistentUser);

        UserSteps.checkLoginError(loginResponse);
    }

    @Test
    @DisplayName("Логин без email")
    public void loginWithoutEmailError() {
        User userWithoutEmail = UserGenerator.getUserWithoutEmailForLogin();

        Response loginResponse = UserSteps.loginUser(userWithoutEmail);

        UserSteps.checkLoginError(loginResponse);
    }

    @Test
    @DisplayName("Логин без пароля")
    public void loginWithoutPasswordError() {
        User userWithoutPassword = UserGenerator.getUserWithoutPasswordForLogin();

        Response loginResponse = UserSteps.loginUser(userWithoutPassword);

        UserSteps.checkLoginError(loginResponse);
    }

    @Test
    @DisplayName("Логин с несуществующими credentials")
    public void loginWithNonExistentUserError() {
        User nonExistentUser = UserGenerator.getRandomUserForLogin();

        Response loginResponse = UserSteps.loginUser(nonExistentUser);

        UserSteps.checkLoginError(loginResponse);
    }
}