import io.qameta.allure.restassured.AllureRestAssured;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.filter.log.LogDetail;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static Config.ConfigProvider.CONFIG;
import static io.qameta.allure.Allure.step;
import static io.restassured.RestAssured.given;

@Tag("APItestdz")
public class dz4Task2TestClass {

    private RequestSpecification basicRQ = new RequestSpecBuilder()
            .setBaseUri(CONFIG.apiUrl())
            .log(LogDetail.ALL)
            .addFilter(new AllureRestAssured())
            .build();

    @Test
    @DisplayName("Успешное добавление продукта")
    void Testaddproductsuccess() {
        String name = "kekus7";
        double price = 7000;
        Map<String, Object> body = Map.of(
                "name", name,
                "price", price
        );

        Response response = step("Добавление продукта " + name + " по цене " + price, () ->
                given()
                        .spec(basicRQ)
                        .contentType(ContentType.JSON)
                        .body(body)
                        .auth()
                        .basic(CONFIG.adminLogin(), CONFIG.adminPassword())
                        .post("/goods/add")
        );

        step("Проверка что пришел код 200", () -> {
            Assertions.assertThat(response.statusCode())
                    .as("Код ответа должен быть 200")
                    .isEqualTo(200);
        });
    }

    @Test
    @DisplayName("Код 401 при добавлении продукта без авторизации")
    void testaddproduct401() {
        String name = "kekus7";
        double price = 7000;
        Map<String, Object> body = Map.of(
                "name", name,
                "price", price
        );

        Response response = step("Отправка запроса на добавление продукта без авторизации", () ->
                given()
                        .spec(basicRQ)
                        .contentType(ContentType.JSON)
                        .body(body)
                        .post("/goods/add")
        );

        step("Проверка, что пришел код 401", () -> {
            Assertions.assertThat(response.statusCode())
                    .as("Код ответа должен быть 401")
                    .isEqualTo(401);
        });
    }

    @Test
    @DisplayName("Код 403 при добавлении продукта, используя неверный пароль")
    void Testaddproduct403() {
        String name = "kekus7";
        double price = 7000;
        Map<String, Object> body = Map.of(
                "name", name,
                "price", price
        );

        Response response = step("Отправка запроса с неверным паролем", () ->
                given()
                        .spec(basicRQ)
                        .contentType(ContentType.JSON)
                        .body(body)
                        .auth()
                        .basic("admin", "secret12")
                        .post("/goods/add")
        );

        step("Проверка что пришел код 403", () -> {
            Assertions.assertThat(response.statusCode())
                    .as("Код ответа должен быть 403")
                    .isEqualTo(403);
        });
    }

    @Test
    @DisplayName("Код 400 при обращении к некорректному path")
    void Testaddproduct400() {
        String name = "kekus7";
        double price = 7000;
        Map<String, Object> body = Map.of(
                "name", name,
                "price", price
        );

        Response response = step("Отправка запроса на некорректный путь /goods/ad", () ->
                given()
                        .spec(basicRQ)
                        .contentType(ContentType.JSON)
                        .body(body)
                        .auth()
                        .basic(CONFIG.adminLogin(), CONFIG.adminPassword())
                        .post("/goods/ad")
        );

        step("Проверка что пришел код 400", () -> {
            Assertions.assertThat(response.statusCode())
                    .as("Код ответа должен быть 400")
                    .isEqualTo(400);
        });
    }

    @Test
    @DisplayName("Код 400 при добавлении продукта с пустым именем")
    void Testaddproductemptyname() {
        double price = 7000;
        Map<String, Object> body = Map.of(
                "price", price
        );

        Response response = step("Отправка запроса без поля name", () ->
                given()
                        .spec(basicRQ)
                        .contentType(ContentType.JSON)
                        .body(body)
                        .auth()
                        .basic(CONFIG.adminLogin(), CONFIG.adminPassword())
                        .post("/goods/add")
        );
        response.then().log().all();

        step("Проверка что пришел код 400", () -> {
            Assertions.assertThat(response.statusCode())
                    .as("Код ответа должен быть 400")
                    .isEqualTo(400);
        });

        step("Проверка что пришел текст ошибки", () -> {
            Assertions.assertThat(response.jsonPath().getString("name"))
                    .as("Отсутсвует сообщение о пустом имени")
                    .isEqualTo("Name cannot be empty");
        });
    }

    @Test
    @DisplayName("Добавление дубликата")
    void Testaddproductdublicate() {
        String name = "kekus10";
        double price = 7000;
        Map<String, Object> body = Map.of(
                "name", name,
                "price", price
        );

        Response response = step("Первое добавление продукта " + name, () ->
                given()
                        .spec(basicRQ)
                        .contentType(ContentType.JSON)
                        .body(body)
                        .auth()
                        .basic(CONFIG.adminLogin(), CONFIG.adminPassword())
                        .post("/goods/add")
        );
        response.then().log().all();

        step("Проверка что пришел код 200", () -> {
            Assertions.assertThat(response.statusCode())
                    .as("Товар не добавился")
                    .isEqualTo(200);
        });

        Response response2 = step("Повторное добавление продукта " + name, () ->
                given()
                        .spec(basicRQ)
                        .contentType(ContentType.JSON)
                        .body(body)
                        .auth()
                        .basic(CONFIG.adminLogin(), CONFIG.adminPassword())
                        .post("/goods/add")
        );
        response2.then().log().all();

        step("Проверка что пришло сообщение о дубликате", () -> {
            Assertions.assertThat(response2.jsonPath().getString("message"))
                    .as("Отсутсвует сообщение о дубликате")
                    .isEqualTo("Good with name '" + name + "' already exists!");
        });
    }

    @Test
    @DisplayName("Получение продукта по id")
    void testGetProductSuccess200() {
        int id = 1;
        Response response = step("Получение продукта с id " + id, () ->
                given()
                        .spec(basicRQ)
                        .pathParam("id", id)
                        .get("/goods/{id}")
        );

        step("Проверка что пришел код 200", () -> {
            Assertions.assertThat(response.statusCode())
                    .as("Код ответа должен быть 200")
                    .isEqualTo(200);
        });
    }

    @Test
    @DisplayName("Код 404 для продукта с несуществующим id")
    void testGetProductNotFound404() {
        int id = 99999;
        Response response = step("Запрос продукта с несуществующим id " + id, () ->
                given()
                        .spec(basicRQ)
                        .pathParam("id", id)
                        .get("/goods/{id}")
        );

        step("Проверка что пришел код 404", () -> {
            Assertions.assertThat(response.statusCode())
                    .as("Код ответа должен быть 404")
                    .isEqualTo(404);
        });
    }

    @Test
    @DisplayName("Код 404 при удалении продукта с несуществующим id")
    void testDeleteProductNotFound404() {
        int id = 99999;
        Response response = step("Удаление продукта с несуществующим id " + id, () ->
                given()
                        .spec(basicRQ)
                        .auth().basic(CONFIG.adminLogin(), CONFIG.adminPassword())
                        .pathParam("id", id)
                        .delete("/goods/{id}")
        );

        step("Проверка что пришел код 404", () -> {
            Assertions.assertThat(response.statusCode())
                    .as("Код ответа должен быть 404")
                    .isEqualTo(404);
        });
    }

    @Test
    @DisplayName("Код 401 при удалении продукта без авторизации")
    void testDeleteProductUnauthorized401() {
        int id = 1;
        Response response = step("Удаление продукта с id " + id + " без авторизации", () ->
                given()
                        .spec(basicRQ)
                        .pathParam("id", id)
                        .delete("/goods/{id}")
        );

        step("Проверка что пришел код 401", () -> {
            Assertions.assertThat(response.statusCode())
                    .as("Код ответа должен быть 401")
                    .isEqualTo(401);
        });
    }
}
