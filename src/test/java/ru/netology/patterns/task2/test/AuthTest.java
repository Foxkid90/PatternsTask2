package ru.netology.patterns.task2.test;

import com.codeborne.selenide.CollectionCondition;
import com.codeborne.selenide.SelenideElement;
import org.junit.jupiter.api.Test;
import ru.netology.patterns.task2.data.DataGenerator;

import java.time.Duration;

import static com.codeborne.selenide.Condition.text;
import static com.codeborne.selenide.Condition.visible;
import static com.codeborne.selenide.Selenide.$;
import static com.codeborne.selenide.Selenide.open;
import static ru.netology.patterns.task2.data.DataGenerator.user;

public class AuthTest {

    // 1 - Успешный сценарий - вход в Личный кабинет
    @Test
    void test_1_happyPath() {
        DataGenerator.createUser(DataGenerator.UserStatus.active);
        open("http://localhost:9999");
        SelenideElement form = $("form");

        form.$("[data-test-id=login] .input__control").setValue(user.getLogin());
        form.$("[data-test-id=password] .input__control").setValue(user.getPassword());
        form.$("[data-test-id=action-login]").click();


        $("[id=root] .App_appContainer__3jRx1")
                .shouldBe(visible, Duration.ofSeconds(10));
        $("[id=root] .App_appContainer__3jRx1").shouldHave(text(" Личный кабинет"));
    }

    // 2 - Пустые поля
    @Test
    void test_2_emptyRequest() {
        DataGenerator.createUser(DataGenerator.UserStatus.active);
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
        DataGenerator.createUser(DataGenerator.UserStatus.active);
        open("http://localhost:9999");
        SelenideElement form = $("form");

        form.$("[data-test-id=login] .input__control")
                .setValue(DataGenerator.RegistrationDto.generateUser(DataGenerator.UserStatus.active).getLogin());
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
        DataGenerator.createUser(DataGenerator.UserStatus.active);
        open("http://localhost:9999");
        SelenideElement form = $("form");

        form.$("[data-test-id=login] .input__control").setValue(user.getLogin());
        form.$("[data-test-id=password] .input__control")
                .setValue(DataGenerator.RegistrationDto.generateUser(DataGenerator.UserStatus.active).getPassword());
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
        DataGenerator.createUser(DataGenerator.UserStatus.active);
        open("http://localhost:9999");
        SelenideElement form = $("form");

        form.$("[data-test-id=login] .input__control")
                .setValue(DataGenerator.RegistrationDto.generateUser(DataGenerator.UserStatus.active).getLogin());
        form.$("[data-test-id=password] .input__control")
                .setValue(DataGenerator.RegistrationDto.generateUser(DataGenerator.UserStatus.active).getPassword());
        form.$("[data-test-id=action-login]").click();

        $("[data-test-id=error-notification] .notification__content")
                .shouldBe(visible, Duration.ofSeconds(15));
        $("[data-test-id=error-notification] .notification__content")
                .shouldHave(text("Ошибка! " + "Неверно указан логин или пароль"));
    }

    // 6 - Пользователь заблокирован
    @Test
    void test_6_blockedUser() {
        DataGenerator.createUser(DataGenerator.UserStatus.blocked);
        open("http://localhost:9999");
        SelenideElement form = $("form");

        form.$("[data-test-id=login] .input__control").setValue(user.getLogin());
        form.$("[data-test-id=password] .input__control").setValue(user.getPassword());
        form.$("[data-test-id=action-login]").click();

        $("[data-test-id=error-notification] .notification__content")
                .shouldBe(visible, Duration.ofSeconds(15));
        $("[data-test-id=error-notification] .notification__content")
                .shouldHave(text("Ошибка! " + "Пользователь заблокирован"));
    }
}