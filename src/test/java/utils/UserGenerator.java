package utils;

import org.apache.commons.lang3.RandomStringUtils;
import models.User;

public class UserGenerator {

    public static User getRandomUser() {
        String email = RandomStringUtils.randomAlphanumeric(10) + "@yandex.ru";
        String password = RandomStringUtils.randomAlphanumeric(10);
        String name = RandomStringUtils.randomAlphanumeric(10);

        return new User(email, password, name);
    }

    public static User getUserWithoutEmail() {
        return new User(null, "password", "Username");
    }

    public static User getUserWithoutPassword() {
        return new User("test@yandex.ru", null, "Username");
    }

    public static User getUserWithoutName() {
        return new User("test@yandex.ru", "password", null);
    }

    // НОВЫЕ МЕТОДЫ ДЛЯ ТЕСТОВ ЛОГИНА

    public static User getRandomUserForLogin() {
        String email = RandomStringUtils.randomAlphanumeric(10) + "@yandex.ru";
        String password = RandomStringUtils.randomAlphanumeric(10);
        // Для логина имя не обязательно, но создаем для полноты данных
        return new User(email, password, "LoginUser");
    }

    public static User getUserWithWrongPassword(User existingUser) {
        return new User(existingUser.getEmail(), "wrong_password", null);
    }

    public static User getUserWithoutEmailForLogin() {
        return new User(null, "password", null);
    }

    public static User getUserWithoutPasswordForLogin() {
        return new User("test@yandex.ru", null, null);
    }

    public static User getUpdatedEmail(User originalUser) {
        String newEmail = "updated." + RandomStringUtils.randomAlphanumeric(8) + "@yandex.ru";
        return new User(newEmail, originalUser.getPassword(), originalUser.getName());
    }

    public static User getUpdatedName(User originalUser) {
        String newName = "Updated" + RandomStringUtils.randomAlphanumeric(8);
        return new User(originalUser.getEmail(), originalUser.getPassword(), newName);
    }

    public static User getUpdatedPassword(User originalUser) {
        String newPassword = "new" + RandomStringUtils.randomAlphanumeric(8);
        return new User(originalUser.getEmail(), newPassword, originalUser.getName());
    }

    public static User getUpdatedAllFields() {
        String newEmail = "completely.updated." + RandomStringUtils.randomAlphanumeric(8) + "@yandex.ru";
        String newPassword = "completelyNew" + RandomStringUtils.randomAlphanumeric(8);
        String newName = "CompletelyUpdated" + RandomStringUtils.randomAlphanumeric(8);
        return new User(newEmail, newPassword, newName);
    }

    public static User getUserWithExistingEmail(String existingEmail) {
        return new User(existingEmail, "anypassword", "AnyName");
    }
}