package ru.netology.patterns.task2.test;

import com.codeborne.selenide.CollectionCondition;
import com.codeborne.selenide.SelenideElement;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.filter.log.LogDetail;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import ru.netology.patterns.task2.data.DataGenerator;

import java.time.Duration;

import static com.codeborne.selenide.Condition.text;
import static com.codeborne.selenide.Condition.visible;
import static com.codeborne.selenide.Selenide.$;
import static com.codeborne.selenide.Selenide.open;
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

    // 1 - Успешный сценарий с проверкой статуса пользователя (активен/заблокирован)
    @Test
    void test_1_happyPath() {
        open("http://localhost:9999");
        SelenideElement form = $("form");

        form.$("[data-test-id=login] .input__control").setValue(user.getLogin());
        form.$("[data-test-id=password] .input__control").setValue(user.getPassword());
        form.$("[data-test-id=action-login]").click();

        if (user.getStatus().equals("active")) {
            $("[id=root] .App_appContainer__3jRx1")
                    .shouldBe(visible, Duration.ofSeconds(10));
            $("[id=root] .App_appContainer__3jRx1").shouldHave(text(" Личный кабинет"));
        }
        else if (user.getStatus().equals("blocked")) {
            $("[data-test-id=error-notification] .notification__content")
                    .shouldBe(visible, Duration.ofSeconds(15));
            $("[data-test-id=error-notification] .notification__content")
                    .shouldHave(text("Ошибка! " + "Пользователь заблокирован"));
        }
    }

    // 2 - Пустые поля
    @Test
    void test_2_emptyRequest() {
        open("http://localhost:9999");
        SelenideElement form = $("form");

        form.$("[data-test-id=action-login]").click();
        form.$$("[data-test-id=login] .input__sub, [data-test-id=password] .input__sub")
                .filter(visible)
                .shouldHave(CollectionCondition.size(2), Duration.ofSeconds(5));
        form.$$("[data-test-id=login] .input__sub, [data-test-id=password] .input__sub")
                .shouldHave(CollectionCondition.texts("Поле обязательно для заполнения", "Поле обязательно для заполнения"));
    }

    // 3 - Невалидный Логин
    @Test
    void test_3_invalidLogin() {
        open("http://localhost:9999");
        SelenideElement form = $("form");

        form.$("[data-test-id=login] .input__control")
                .setValue(DataGenerator.RegistrationDto.generateUser().getLogin());
        form.$("[data-test-id=password] .input__control").setValue(user.getPassword());
        form.$("[data-test-id=action-login]").click();

        $("[data-test-id=error-notification] .notification__content")
                .shouldBe(visible, Duration.ofSeconds(15));
        $("[data-test-id=error-notification] .notification__content")
                .shouldHave(text("Ошибка! " + "Неверно указан логин или пароль"));
    }

    // 4 - Невалидный Пароль
    @Test
    void test_4_invalidPassword() {
        open("http://localhost:9999");
        SelenideElement form = $("form");

        form.$("[data-test-id=login] .input__control").setValue(user.getLogin());
        form.$("[data-test-id=password] .input__control")
                .setValue(DataGenerator.RegistrationDto.generateUser().getPassword());
        form.$("[data-test-id=action-login]").click();

        $("[data-test-id=error-notification] .notification__content")
                .shouldBe(visible, Duration.ofSeconds(15));
        $("[data-test-id=error-notification] .notification__content")
                .shouldHave(text("Ошибка! " + "Неверно указан логин или пароль"));
    }

    // 5 - Пользователь не зарегистрирован - для данного сценария не заложен отдельный текст сообщения,
    // поэтому ожидаемый результат будет аналогичен результатам для сценариев 3 и 4.
    @Test
    void test_5_unregisteredUser() {
        open("http://localhost:9999");
        SelenideElement form = $("form");

        form.$("[data-test-id=login] .input__control")
                .setValue(DataGenerator.RegistrationDto.generateUser().getLogin());
        form.$("[data-test-id=password] .input__control")
                .setValue(DataGenerator.RegistrationDto.generateUser().getPassword());
        form.$("[data-test-id=action-login]").click();

        $("[data-test-id=error-notification] .notification__content")
                .shouldBe(visible, Duration.ofSeconds(15));
        $("[data-test-id=error-notification] .notification__content")
                .shouldHave(text("Ошибка! " + "Неверно указан логин или пароль"));
    }

}
