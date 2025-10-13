package utils;

import io.restassured.RestAssured;
import org.junit.jupiter.api.BeforeEach;

public class BaseTest {
    protected static final String BASE_URL = "https://stellarburgers.education-services.ru/api";

    @BeforeEach
    public void setUp() {
        RestAssured.baseURI = BASE_URL;
    }
}