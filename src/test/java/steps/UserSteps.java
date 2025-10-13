package steps;

import io.qameta.allure.Step;
import io.restassured.response.Response;
import models.User;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

public class UserSteps {

    @Step("Создание пользователя")
    public static Response createUser(User user) {
        return given()
                .header("Content-type", "application/json")
                .body(user)
                .when()
                .post("/auth/register");
    }

    @Step("Удаление пользователя")
    public static Response deleteUser(String accessToken) {
        return given()
                .header("Authorization", accessToken)
                .when()
                .delete("/auth/user");
    }

    @Step("Получение accessToken из ответа")
    public static String getAccessToken(Response response) {
        return response.then().extract().path("accessToken");
    }

    @Step("Проверка успешного удаления пользователя")
    public static void checkUserDeletedSuccessfully(Response response) {
        response.then()
                .statusCode(202)
                .body("success", equalTo(true))
                .body("message", equalTo("User successfully removed"));
    }

    // НОВЫЕ МЕТОДЫ ДЛЯ ЛОГИНА

    @Step("Логин пользователя")
    public static Response loginUser(User user) {
        return given()
                .header("Content-type", "application/json")
                .body(user)
                .when()
                .post("/auth/login");
    }

    @Step("Проверка успешного логина")
    public static void checkLoginSuccess(Response response, User user) {
        response.then()
                .statusCode(200)
                .body("success", equalTo(true))
                .body("accessToken", startsWith("Bearer "))
                .body("refreshToken", notNullValue())
                .body("user.email", equalTo(user.getEmail().toLowerCase()))
                .body("user.name", equalTo(user.getName()));
    }

    @Step("Проверка ошибки логина")
    public static void checkLoginError(Response response) {
        response.then()
                .statusCode(401)
                .body("success", equalTo(false))
                .body("message", equalTo("email or password are incorrect"));
    }

    @Step("Обновление данных пользователя с авторизацией")
    public static Response updateUserWithAuth(User user, String accessToken) {
        return given()
                .header("Content-type", "application/json")
                .header("Authorization", accessToken)
                .body(user)
                .when()
                .patch("/auth/user");
    }

    @Step("Обновление данных пользователя без авторизации")
    public static Response updateUserWithoutAuth(User user) {
        return given()
                .header("Content-type", "application/json")
                .body(user)
                .when()
                .patch("/auth/user");
    }

    @Step("Проверка успешного обновления пользователя")
    public static void checkUserUpdateSuccess(Response response, User expectedUser) {
        response.then()
                .statusCode(200)
                .body("success", equalTo(true))
                .body("user.email", equalTo(expectedUser.getEmail().toLowerCase()))
                .body("user.name", equalTo(expectedUser.getName()));
    }

    @Step("Проверка ошибки обновления без авторизации")
    public static void checkUpdateUnauthorizedError(Response response) {
        response.then()
                .statusCode(401)
                .body("success", equalTo(false))
                .body("message", equalTo("You should be authorised"));
    }

    @Step("Проверка ошибки обновления с существующим email")
    public static void checkUpdateEmailConflictError(Response response) {
        response.then()
                .statusCode(403)
                .body("success", equalTo(false))
                .body("message", equalTo("User with such email already exists"));
    }
}