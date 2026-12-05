package ru.netology.patterns.task2.test;

import io.restassured.builder.RequestSpecBuilder;
import io.restassured.filter.log.LogDetail;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import ru.netology.patterns.task2.data.DataGenerator;

import static io.restassured.RestAssured.given;

public class AuthTest {
    private static DataGenerator.UserInfo user;
    private static final RequestSpecification requestSpec = new RequestSpecBuilder()
            .setBaseUri("http://localhost")
            .setPort(9999)
            .setAccept(ContentType.JSON)
            .setContentType(ContentType.JSON)
            .log(LogDetail.ALL)
            .build();

    @BeforeAll
    static void setUpAll() {
        user = DataGenerator.RegistrationDto.generateUser();
        given()
                .spec(requestSpec)
                .body(user)
                .when()
                .post("api/system/users")
                .then()
                .statusCode(200);
    }

    // 1 - Успешный сценарий
    // 2 - Пустые поля
    // 3 - Пользователь не зарегистрирован
    // 4 - Пользователь заблокирован
    // 5 - Неверный логин
    // 6 - Неверный пароль

    @Test
    void testV1() {

    }


}
