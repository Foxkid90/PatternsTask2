package ru.netology.patterns.task2.data;

import com.github.javafaker.Faker;
import lombok.Value;

import java.util.List;
import java.util.Random;


public class DataGenerator {

    private DataGenerator() {
    }

    private static final List<String> STATUSES = List.of("active", "blocked");

    public static String generatorLogin(Faker faker) {
        String login = faker.regexify("[a-zA-Z0-9]{6-10}");
        return login;
    }

    public static  String generatorPassword(Faker faker) {
        String password = faker.internet().password();
        return password;
    }

    public static String generatorStatus() {
        String status = STATUSES.get(new Random().nextInt(STATUSES.size()));
        return status;
    }

    public static class RegistrationDto {
        private static final Faker faker = new Faker();

        private RegistrationDto () {
        }

        public static UserInfo generateUser() {
             return new UserInfo(
                    generatorLogin(faker),
                    generatorPassword(faker),
                    generatorStatus());
        }
    }

    @Value
    public static class UserInfo {
        String login;
        String password;
        String status;
    }
}
