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
import steps.OrderSteps;
import steps.UserSteps;
import utils.BaseTest;
import utils.UserGenerator;

import static org.hamcrest.Matchers.*;

@ExtendWith(AllureJunit5.class)
@Epic("Stellar Burgers API")
@Feature("Получение заказов пользователя")
@DisplayName("Тесты для ручки получения заказов пользователя")
public class GetUserOrdersTest extends BaseTest {

    private User testUser;
    private String accessToken;

    @BeforeEach
    public void setUp() {
        super.setUp();

        // Создаем пользователя для тестов
        testUser = UserGenerator.getRandomUser();
        Response createResponse = UserSteps.createUser(testUser);
        accessToken = UserSteps.getAccessToken(createResponse);

    }

    @AfterEach
    public void cleanUp() {
        if (accessToken != null) {
            Response deleteResponse = UserSteps.deleteUser(accessToken);
            UserSteps.checkUserDeletedSuccessfully(deleteResponse);
        }
    }

    @Test
    @DisplayName("Получение заказов авторизованного пользователя")
    public void getUserOrdersWithAuthSuccess() {
        String authHeader = accessToken;
        Response response = OrderSteps.getUserOrdersWithAuth(authHeader);

        // Базовые проверки успешного ответа
        response.then()
                .statusCode(200)
                .body("success", equalTo(true))
                .body("orders", notNullValue())
                .body("total", greaterThanOrEqualTo(0))
                .body("totalToday", greaterThanOrEqualTo(0));
    }

    @Test
    @DisplayName("Получение заказов неавторизованного пользователя")
    public void getUserOrdersWithoutAuthError() {
        Response response = OrderSteps.getUserOrdersWithoutAuth();

        OrderSteps.checkGetUserOrdersUnauthorizedError(response);
    }

    @Test
    @DisplayName("Проверка структуры ответа при наличии заказов")
    public void checkOrdersResponseStructure() {
        String authHeader = accessToken;
        Response response = OrderSteps.getUserOrdersWithAuth(authHeader);

        response.then()
                .statusCode(200)
                .body("success", equalTo(true))
                .body("orders", notNullValue());


        int ordersCount = response.jsonPath().getInt("orders.size()");
        if (ordersCount > 0) {
            response.then()
                    .body("orders[0]._id", notNullValue())
                    .body("orders[0].status", notNullValue())
                    .body("orders[0].number", greaterThan(0))
                    .body("orders[0].createdAt", notNullValue())
                    .body("orders[0].updatedAt", notNullValue())
                    .body("orders[0].ingredients", notNullValue());
        }
    }
}