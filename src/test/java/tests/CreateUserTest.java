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
import utils.BaseTest;
import utils.UserGenerator;
import steps.UserSteps;

import static org.hamcrest.Matchers.*;

@ExtendWith(AllureJunit5.class)
@Epic("Stellar Burgers API")
@Feature("Создание пользователя")
@DisplayName("Тесты для ручки создания пользователя")
public class CreateUserTest extends BaseTest {

    private User testUser;
    private String accessToken;

    @BeforeEach
    public void generateTestData() {
        testUser = UserGenerator.getRandomUser();
    }

    @AfterEach
    public void cleanUp() {
        if (accessToken != null) {
            Response deleteResponse = UserSteps.deleteUser(accessToken);
            UserSteps.checkUserDeletedSuccessfully(deleteResponse);
        }
    }

    @Test
    @DisplayName("Создание уникального пользователя")
    public void createUniqueUserSuccess() {
        Response response = UserSteps.createUser(testUser);

        response.then()
                .statusCode(200)
                .body("success", equalTo(true))
                .body("user.email", equalTo(testUser.getEmail().toLowerCase()))
                .body("user.name", equalTo(testUser.getName()))
                .body("accessToken", startsWith("Bearer "))
                .body("refreshToken", notNullValue());

        accessToken = UserSteps.getAccessToken(response);
    }

    @Test
    @DisplayName("Создание пользователя, который уже зарегистрирован")
    public void createDuplicateUserError() {
        // Сначала создаем пользователя
        Response firstResponse = UserSteps.createUser(testUser);
        accessToken = UserSteps.getAccessToken(firstResponse);

        Response duplicateResponse = UserSteps.createUser(testUser);

        duplicateResponse.then()
                .statusCode(403)
                .body("success", equalTo(false))
                .body("message", equalTo("User already exists"));
    }

    @Test
    @DisplayName("Создание пользователя без email")
    public void createUserWithoutEmailError() {
        User userWithoutEmail = UserGenerator.getUserWithoutEmail();

        Response response = UserSteps.createUser(userWithoutEmail);

        response.then()
                .statusCode(403)
                .body("success", equalTo(false))
                .body("message", equalTo("Email, password and name are required fields"));
    }

    @Test
    @DisplayName("Создание пользователя без password")
    public void createUserWithoutPasswordError() {
        User userWithoutPassword = UserGenerator.getUserWithoutPassword();

        Response response = UserSteps.createUser(userWithoutPassword);

        response.then()
                .statusCode(403)
                .body("success", equalTo(false))
                .body("message", equalTo("Email, password and name are required fields"));
    }

    @Test
    @DisplayName("Создание пользователя без name")
    public void createUserWithoutNameError() {
        User userWithoutName = UserGenerator.getUserWithoutName();

        Response response = UserSteps.createUser(userWithoutName);

        response.then()
                .statusCode(403)
                .body("success", equalTo(false))
                .body("message", equalTo("Email, password and name are required fields"));
    }
}