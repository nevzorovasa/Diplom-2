package utils;

import io.restassured.response.Response;
import models.Order;
import steps.OrderSteps;

import java.util.Arrays;
import java.util.List;

public class OrderGenerator {

    public static List<String> getValidIngredientIds() {
        // Получаем реальные ID ингредиентов из API
        Response ingredientsResponse = OrderSteps.getIngredients();
        ingredientsResponse.then().statusCode(200); // Проверяем что запрос успешен

        List<String> ingredientIds = ingredientsResponse.jsonPath().getList("data._id");

        if (ingredientIds == null || ingredientIds.isEmpty()) {
            throw new RuntimeException("Не удалось получить список ингредиентов из API");
        }

        // Берем первые 2 ингредиента для теста
        return Arrays.asList(
                ingredientIds.get(0),
                ingredientIds.get(1)
        );
    }

    public static Order getOrderWithValidIngredients() {
        return new Order(getValidIngredientIds());
    }

    public static Order getOrderWithEmptyIngredients() {
        return new Order(Arrays.asList());
    }

    public static Order getOrderWithoutIngredients() {
        return new Order(null);
    }

    public static Order getOrderWithInvalidIngredientHash() {
        return new Order(Arrays.asList("invalid_hash_123", "another_invalid_hash"));
    }
}