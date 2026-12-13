package ru.netology.patterns.task2.data;

import com.github.javafaker.Faker;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.filter.log.LogDetail;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;
import lombok.Value;

import static io.restassured.RestAssured.given;


public class DataGenerator {

    private DataGenerator() {
    }

    public enum UserStatus {
        active,
        blocked
    }

    public static String generateLogin(Faker faker) {
        String login = faker.regexify("[a-zA-Z0-9]{6,10}");
        return login;
    }

    public static String generatePassword(Faker faker) {
        String password = faker.internet().password();
        return password;
    }

    public static class RegistrationDto {
        private static final Faker faker = new Faker();

        private RegistrationDto() {
        }

        public static UserInfo generateUser(UserStatus status) {
            return new UserInfo(
                    generateLogin(faker),
                    generatePassword(faker),
                    status);
        }
    }

    @Value
    public static class UserInfo {
        String login;
        String password;
        UserStatus status;
    }

    public static UserInfo user;

    private static final RequestSpecification requestSpec = new RequestSpecBuilder()
            .setBaseUri("http://localhost")
            .setPort(9999)
            .setAccept(ContentType.JSON)
            .setContentType(ContentType.JSON)
            .log(LogDetail.ALL)
            .build();

    public static void createUser(UserStatus status) {
        user = RegistrationDto.generateUser(status);
        given()
                .spec(requestSpec)
                .body(user)
                .when()
                .post("api/system/users")
                .then()
                .statusCode(200);
    }
}
