package ru.netology.patterns.task2.test;

import com.codeborne.selenide.SelenideElement;
import org.junit.jupiter.api.Test;
import ru.netology.patterns.task2.data.DataGenerator;

import java.time.Duration;

import static com.codeborne.selenide.Condition.text;
import static com.codeborne.selenide.Condition.visible;
import static com.codeborne.selenide.Selenide.$;
import static com.codeborne.selenide.Selenide.open;

public class AuthTest {

    DataGenerator.UserInfo user;

    // 1 - Успешный сценарий - вход в Личный кабинет
    @Test
    void happyPathCase() {
        user = DataGenerator.createUser(DataGenerator.UserStatus.active);
        open("http://localhost:9999");
        SelenideElement form = $("form");

        form.$("[data-test-id=login] .input__control").setValue(user.getLogin());
        form.$("[data-test-id=password] .input__control").setValue(user.getPassword());
        form.$("[data-test-id=action-login]").click();


        $("h2").shouldBe(visible, Duration.ofSeconds(10));
        $("h2").shouldHave(text(" Личный кабинет"));
    }

    // 2 - Пустые поля
    @Test
    void emptyRequestCase() {
        DataGenerator.createUser(DataGenerator.UserStatus.active);
        open("http://localhost:9999");
        SelenideElement form = $("form");

        form.$("[data-test-id=action-login]").click();

        form.$("[data-test-id=login] .input__sub")
                .shouldBe(visible, Duration.ofSeconds(10));
        form.$("[data-test-id=login] .input__sub")
                .shouldBe(text("Поле обязательно для заполнения"));

        form.$("[data-test-id=password] .input__sub")
                .shouldBe(visible, Duration.ofSeconds(10));
        form.$("[data-test-id=password] .input__sub")
                .shouldBe(text("Поле обязательно для заполнения"));
    }

    // 3 - Невалидный Логин
    @Test
    void invalidLoginCase() {
        user = DataGenerator.createUser(DataGenerator.UserStatus.active);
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
    void invalidPasswordCase() {
        user = DataGenerator.createUser(DataGenerator.UserStatus.active);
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
    void unregisteredUserCase() {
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
    void blockedUserCase() {
        user = DataGenerator.createUser(DataGenerator.UserStatus.blocked);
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