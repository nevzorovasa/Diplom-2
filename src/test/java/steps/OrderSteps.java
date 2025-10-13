package steps;

import io.qameta.allure.Step;
import io.restassured.response.Response;
import models.Order;

import java.util.Arrays;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;


public class OrderSteps {

    @Step("Создание заказа с авторизацией")
    public static Response createOrderWithAuth(Order order, String accessToken) {
        return given()
                .header("Content-type", "application/json")
                .header("Authorization", accessToken) // УБИРАЕМ "Bearer " отсюда
                .body(order)
                .when()
                .post("/orders");
    }

    @Step("Получение заказов пользователя с авторизацией")
    public static Response getUserOrdersWithAuth(String accessToken) {
        return given()
                .header("Authorization", accessToken) // УБИРАЕМ "Bearer " отсюда
                .when()
                .get("/orders");
    }

    @Step("Создание заказа без авторизации")
    public static Response createOrderWithoutAuth(Order order) {
        return given()
                .header("Content-type", "application/json")
                .body(order)
                .when()
                .post("/orders");
    }

    @Step("Получение списка ингредиентов")
    public static Response getIngredients() {
        return given()
                .when()
                .get("/ingredients");
    }

    @Step("Проверка успешного создания заказа с авторизацией")
    public static void checkOrderCreationWithAuthSuccess(Response response) {
        response.then()
                .statusCode(200)
                .body("success", equalTo(true))
                .body("name", notNullValue())
                .body("order.ingredients", notNullValue())
                .body("order._id", notNullValue())
                .body("order.owner", notNullValue())
                .body("order.status", notNullValue())
                .body("order.createdAt", notNullValue())
                .body("order.updatedAt", notNullValue())
                .body("order.number", notNullValue())
                .body("order.price", notNullValue());
    }

    @Step("Проверка успешного создания заказа без авторизации")
    public static void checkOrderCreationWithoutAuthSuccess(Response response) {
        response.then()
                .statusCode(200)
                .body("success", equalTo(true))
                .body("name", notNullValue())
                .body("order.number", notNullValue())
                .body("order.ingredients", nullValue()) // Не должно быть полной информации
                .body("order._id", nullValue())
                .body("order.owner", nullValue());
    }

    @Step("Проверка ошибки создания заказа без ингредиентов")
    public static void checkOrderCreationNoIngredientsError(Response response) {
        response.then()
                .statusCode(400)
                .body("success", equalTo(false))
                .body("message", equalTo("Ingredient ids must be provided"));
    }


    @Step("Получение заказов пользователя без авторизации")
    public static Response getUserOrdersWithoutAuth() {
        return given()
                .when()
                .get("/orders");
    }

    @Step("Проверка успешного получения заказов пользователя")
    public static void checkGetUserOrdersSuccess(Response response) {
        response.then()
                .statusCode(200)
                .body("success", equalTo(true))
                .body("orders", notNullValue())
                .body("total", greaterThanOrEqualTo(0))
                .body("totalToday", greaterThanOrEqualTo(0));
    }

    @Step("Проверка структуры заказа в списке")
    public static void checkOrderStructure(Response response) {
        response.then()
                .body("orders[0]._id", notNullValue())
                .body("orders[0].status", equalTo("done")) // Только "done" как в примере
                .body("orders[0].name", notNullValue()) // Добавляем проверку name
                .body("orders[0].number", greaterThan(0))
                .body("orders[0].createdAt", notNullValue())
                .body("orders[0].updatedAt", notNullValue())
                .body("orders[0].ingredients", notNullValue());
    }

    @Step("Проверка ошибки получения заказов без авторизации")
    public static void checkGetUserOrdersUnauthorizedError(Response response) {
        response.then()
                .statusCode(401)
                .body("success", equalTo(false))
                .body("message", equalTo("You should be authorised"));
    }

    @Step("Создание тестового заказа")
    public static void createTestOrder(String accessToken) {
        Order order = new Order(Arrays.asList("61c0c5a71d1f82001bdaaa71")); // Используем конкретный ID из примера
        Response response = createOrderWithAuth(order, accessToken);
        checkOrderCreationWithAuthSuccess(response);
    }
}